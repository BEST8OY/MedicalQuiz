package com.medqb.app.shared.ui.screens.filter

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.test.assertTrue
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.medqb.app.shared.viewmodel.state.FilterPane
import com.medqb.app.shared.viewmodel.state.FilterUiState
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FilterHubScreenUiTest {

    private val sampleSession = QuizSession(
        id = "session-1",
        databaseName = "USMLE Step 1",
        entryName = "Cardiology Review",
        selectedSubjectIds = listOf(1L),
        selectedSystemIds = listOf(2L),
        statusFilter = StatusFilter.ALL,
        currentQuestionIndex = 0,
        updatedAtEpochMillis = 1_700_000_000_000L,
    )

    private fun sampleState(
        activePane: FilterPane = FilterPane.Filters,
        selectedSubjectIds: Set<Long> = setOf(1L),
        previewCount: Int = 25,
    ): FilterUiState = FilterUiState(
        databaseName = "USMLE Step 1",
        selectedSubjectIds = selectedSubjectIds,
        previewQuestionCount = previewCount,
        isLoggingEnabled = true,
        sessionMode = SessionMode.MANUAL,
        activePane = activePane,
        historyEntries = listOf(sampleSession),
    )

    @Test
    fun filterActionsAndTogglesInvokeDecoupledCallbacks() = runComposeUiTest {
        var startClicks = 0
        var dismissSnackbarClicks = 0
        var clearClicks = 0
        var loggingToggled: Boolean? = null
        var sessionModeSelected: SessionMode? = null

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(),
                    onStartQuiz = { startClicks++ },
                    onClearFilters = { clearClicks++ },
                    onLoggingToggle = { loggingToggled = it },
                    onSessionModeChange = { sessionModeSelected = it },
                    onDismissSnackbar = { dismissSnackbarClicks++ },
                )
            }
        }

        onNodeWithText("Track Session Progress").performScrollTo().performClick()
        assertEquals(false, loggingToggled)

        onNodeWithText("Instant").performScrollTo().performClick()
        assertEquals(SessionMode.INSTANT, sessionModeSelected)

        onNodeWithText("Reset").performScrollTo().performClick()
        assertEquals(1, clearClicks)

        onNodeWithText("Start Quiz").performScrollTo().performClick()
        assertEquals(1, startClicks)
        assertEquals(1, dismissSnackbarClicks)
    }

    @Test
    fun compactWidthPaneToolbarSwitchesActivePaneViaCallback() = runComposeUiTest {
        var selectedPane: FilterPane? = null

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(activePane = FilterPane.Filters),
                    onPaneSelected = { selectedPane = it },
                )
            }
        }

        onNodeWithText("History").performClick()
        assertEquals(FilterPane.History, selectedPane)
    }

    @Test
    fun compactWidthShowsStartQuizFabAndResetInPreviewCardWithoutScrolling() = runComposeUiTest {
        var startClicks = 0
        var dismissSnackbarClicks = 0
        var clearClicks = 0

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(activePane = FilterPane.Filters, previewCount = 25),
                    onStartQuiz = { startClicks++ },
                    onClearFilters = { clearClicks++ },
                    onDismissSnackbar = { dismissSnackbarClicks++ },
                )
            }
        }

        // Scrollable in-page Start Quiz button is omitted on compact width in favor of the floating FAB.
        onNodeWithText("Start Quiz").assertDoesNotExist()

        onNodeWithText("Reset").assertIsDisplayed().performClick()
        assertEquals(1, clearClicks)

        onNodeWithContentDescription("Start Quiz").assertIsDisplayed().performClick()
        assertEquals(1, startClicks)
        assertEquals(1, dismissSnackbarClicks)
    }

    @Test
    fun compactWidthDisablesStartQuizFabWhenPreviewCountIsZero() = runComposeUiTest {
        var startClicks = 0

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(activePane = FilterPane.Filters, previewCount = 0),
                    onStartQuiz = { startClicks++ },
                )
            }
        }

        onNodeWithTag("filter_start_quiz_fab")
            .assertIsDisplayed()
            .assertIsNotEnabled()
            .performClick()
        assertEquals(0, startClicks)
    }

    @Test
    fun compactWidthHidesStartQuizFabOnHistoryPane() = runComposeUiTest {
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(activePane = FilterPane.History, previewCount = 25),
                )
            }
        }

        onNodeWithTag("filter_start_quiz_fab").assertDoesNotExist()
    }

    @Test
    fun statusFilterSheetOpensUpdatesScopeAndInvokesOnSelectStatusFilter() = runComposeUiTest {
        var appliedFilter: StatusFilter? = null

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(1000.dp, 800.dp)) {
                FilterHubScreen(
                    state = sampleState(),
                    onSelectStatusFilter = { appliedFilter = it },
                )
            }
        }

        onNodeWithText("Status").performScrollTo().performClick()
        onNodeWithText("Question Status").assertIsDisplayed()
        onNodeWithTag("status_scope_all_attempts").performClick()
        onNodeWithTag("status_apply_button").performClick()

        assertEquals(
            StatusFilter(statuses = StatusFilter.DEFAULT.statuses, scope = StatusScope.ALL_ATTEMPTS),
            appliedFilter,
        )
    }

    @Test
    fun switchingFromHistoryToFiltersRevealsStartQuizFabWithoutClippingItsAspectRatio() = runComposeUiTest {
        var currentState by mutableStateOf(
            sampleState(activePane = FilterPane.History, previewCount = 25),
        )

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 800.dp)) {
                FilterHubScreen(state = currentState)
            }
        }

        waitForIdle()
        onNodeWithTag("filter_start_quiz_fab").assertDoesNotExist()

        mainClock.autoAdvance = false
        runOnUiThread {
            currentState = currentState.copy(activePane = FilterPane.Filters)
        }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(48L)

        val midTransitionBounds = onNodeWithTag("filter_start_quiz_fab")
            .assertIsDisplayed()
            .fetchSemanticsNode()
            .boundsInRoot
        assertTrue(
            abs(midTransitionBounds.width - midTransitionBounds.height) <= 2f,
            "Expected unclipped square FAB during reveal, got width=${midTransitionBounds.width}, height=${midTransitionBounds.height}",
        )
    }
}
