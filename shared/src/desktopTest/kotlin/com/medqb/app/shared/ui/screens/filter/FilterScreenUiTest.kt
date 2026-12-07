package com.medqb.app.shared.ui.screens.filter

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FilterScreenUiTest {

    @Test
    fun displaysFilterCategoriesAndTriggersCallbacks() = runComposeUiTest {
        var subjectsClicked = false
        var systemsClicked = false
        var statusClicked = false
        var difficultyClicked = false

        setContent {
            FilterScreen(
                databaseName = "USMLE Step 1",
                subjectCount = 0,
                excludedSubjectCount = 0,
                systemCount = 0,
                excludedSystemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                selectedDifficultyTiers = emptySet(),
                difficultyLabel = "All Difficulties",
                isDifficultyAvailable = true,
                previewCount = 150,
                isLoggingEnabled = true,
                onLoggingToggle = {},
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = {},
                onSelectSubjects = { subjectsClicked = true },
                onSelectSystems = { systemsClicked = true },
                onSelectStatus = { statusClicked = true },
                onSelectDifficulty = { difficultyClicked = true },
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("USMLE Step 1").assertIsDisplayed()
        onNodeWithText("150 questions available").assertIsDisplayed()

        onNodeWithText("Subjects").assertIsDisplayed()
        onNodeWithText("All subjects").assertIsDisplayed()
        onNodeWithText("Systems").assertIsDisplayed()
        onNodeWithText("All systems").assertIsDisplayed()
        onNodeWithText("Status").assertIsDisplayed()
        onNodeWithText("All Questions").assertIsDisplayed()
        onNodeWithText("Difficulty").assertIsDisplayed()
        onNodeWithText("All Difficulties").assertIsDisplayed()

        onNodeWithText("Subjects").performClick()
        assertTrue(subjectsClicked, "Subjects should trigger callback on click")

        onNodeWithText("Systems").performClick()
        assertTrue(systemsClicked, "Systems should trigger callback on click")

        onNodeWithText("Status").performClick()
        assertTrue(statusClicked, "Status should trigger callback on click")

        onNodeWithText("Difficulty").performClick()
        assertTrue(difficultyClicked, "Difficulty should trigger callback on click")
    }

    @Test
    fun togglesSessionProgressAndSessionMode() = runComposeUiTest {
        var toggledLogging: Boolean? = null
        var selectedMode: SessionMode? = null

        setContent {
            FilterScreen(
                databaseName = "Internal Medicine",
                subjectCount = 0,
                systemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                previewCount = 50,
                isLoggingEnabled = true,
                onLoggingToggle = { toggledLogging = it },
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = { selectedMode = it },
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("Track Session Progress").assertIsDisplayed().assertIsEnabled()
        onNodeWithText("Record answer logs for historical tracking").assertIsDisplayed()
        onNodeWithText("Session Mode").assertIsDisplayed()
        onNodeWithText("Reveal answer immediately on selection").assertIsDisplayed()

        onNodeWithText("Track Session Progress").performClick()
        assertEquals(false, toggledLogging, "Clicking logging toggle should pass negated boolean")

        onNodeWithText("Manual").performClick()
        assertEquals(SessionMode.MANUAL, selectedMode, "Clicking Manual should select SessionMode.MANUAL")

        onNodeWithText("Study").performClick()
        assertEquals(SessionMode.STUDY, selectedMode, "Clicking Study should select SessionMode.STUDY")
    }

    @Test
    fun disablesProgressTrackingInStudyMode() = runComposeUiTest {
        var toggledLogging: Boolean? = null

        setContent {
            FilterScreen(
                databaseName = "Internal Medicine",
                subjectCount = 0,
                systemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                previewCount = 50,
                isLoggingEnabled = true,
                onLoggingToggle = { toggledLogging = it },
                sessionMode = SessionMode.STUDY,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("Pre-answered with explanations shown; not logged").assertIsDisplayed()
        onNodeWithText("Track Session Progress").assertIsDisplayed().assertIsNotEnabled()
        onNodeWithText("Disabled in Study mode (answers are not submitted)").assertIsDisplayed()
        onNodeWithText("Track Session Progress").performClick()
        assertEquals(null, toggledLogging)
    }

    @Test
    fun displaysDisabledDifficultyWhenNotAvailable() = runComposeUiTest {
        var difficultyClicked = false

        setContent {
            FilterScreen(
                databaseName = "Basic Bank",
                subjectCount = 0,
                systemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                isDifficultyAvailable = false,
                previewCount = 10,
                isLoggingEnabled = true,
                onLoggingToggle = {},
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onSelectDifficulty = { difficultyClicked = true },
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("Difficulty").assertIsDisplayed()
        onNodeWithText("Not available for this bank").assertIsDisplayed()

        onNodeWithText("Difficulty").performClick()
        assertEquals(false, difficultyClicked, "Disabled difficulty row should not trigger click callback")
    }

    @Test
    fun displaysNeutralDifficultyWhileAvailabilityIsPending() = runComposeUiTest {
        var difficultyClicked = false

        setContent {
            FilterScreen(
                databaseName = "Loading Bank",
                subjectCount = 0,
                systemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                difficultyLabel = "All Difficulties",
                isDifficultyAvailable = null,
                previewCount = 10,
                isLoggingEnabled = true,
                onLoggingToggle = {},
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onSelectDifficulty = { difficultyClicked = true },
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("Difficulty").assertIsDisplayed()
        onNodeWithText("All Difficulties").assertIsDisplayed()
        onNodeWithText("Not available for this bank").assertDoesNotExist()

        onNodeWithText("Difficulty").performClick()
        assertFalse(difficultyClicked, "Pending difficulty row should not trigger click callback")
    }

    @Test
    fun displaysActiveFilterStateAndSubtitles() = runComposeUiTest {
        setContent {
            FilterScreen(
                databaseName = "Surgery Bank",
                subjectCount = 3,
                excludedSubjectCount = 1,
                systemCount = 2,
                excludedSystemCount = 0,
                statusFilter = StatusFilter(
                    statuses = setOf(QuestionStatus.ANSWERED_INCORRECTLY),
                    scope = StatusScope.LATEST_ATTEMPT
                ),
                statusLabel = "Incorrect",
                selectedDifficultyTiers = setOf(DifficultyTier.EASY, DifficultyTier.INTERMEDIATE),
                difficultyLabel = "Easy, Intermediate",
                isDifficultyAvailable = true,
                previewCount = 25,
                isLoggingEnabled = false,
                onLoggingToggle = {},
                sessionMode = SessionMode.MANUAL,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onStart = {},
                onClearFilters = {},
            )
        }

        onNodeWithText("3 selected • 1 excluded").assertIsDisplayed()
        onNodeWithText("2 selected").assertIsDisplayed()
        onNodeWithText("Incorrect").assertIsDisplayed()
        onNodeWithText("Easy, Intermediate").assertIsDisplayed()
        onNodeWithText("25 questions available").assertIsDisplayed()
    }

    @Test
    fun displaysResetButtonWhenOnlyExclusionsAreActive() = runComposeUiTest {
        var resetClicked = false

        setContent {
            FilterScreen(
                databaseName = "Surgery Bank",
                subjectCount = 0,
                excludedSubjectCount = 2,
                systemCount = 0,
                excludedSystemCount = 0,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                previewCount = 25,
                isLoggingEnabled = true,
                onLoggingToggle = {},
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onStart = {},
                onClearFilters = { resetClicked = true },
            )
        }

        onNodeWithText("Reset")
            .assertIsDisplayed()
            .performClick()
        assertTrue(resetClicked, "Reset button should be clickable and trigger callback when only exclusions are active")
    }

    @Test
    fun disablesStartQuizWhenPreviewCountIsZero() = runComposeUiTest {
        var startClicked = false

        setContent {
            FilterScreen(
                databaseName = "Empty Match Bank",
                subjectCount = 1,
                systemCount = 1,
                statusFilter = StatusFilter.DEFAULT,
                statusLabel = "All Questions",
                previewCount = 0,
                isLoggingEnabled = true,
                onLoggingToggle = {},
                sessionMode = SessionMode.INSTANT,
                onSessionModeChange = {},
                onSelectSubjects = {},
                onSelectSystems = {},
                onSelectStatus = {},
                onStart = { startClicked = true },
                onClearFilters = {},
            )
        }

        onNodeWithText("No matching questions").assertIsDisplayed()
        onNodeWithText("Reset")
            .assertIsDisplayed()
            .assertIsEnabled()
        onNodeWithText("Start Quiz")
            .performScrollTo()
            .assertIsDisplayed()
            .assertIsNotEnabled()
        onNodeWithText("Start Quiz").performClick()
        assertFalse(startClicked, "onStart should not be invoked when previewCount is zero")
    }

    @Test
    fun rendersWideScreenLayoutProperly() = runComposeUiTest {
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(800.dp, 600.dp)) {
                FilterScreen(
                    databaseName = "USMLE Step 1",
                    subjectCount = 2,
                    systemCount = 3,
                    statusFilter = StatusFilter.DEFAULT,
                    statusLabel = "All Questions",
                    previewCount = 120,
                    isLoggingEnabled = true,
                    onLoggingToggle = {},
                    sessionMode = SessionMode.INSTANT,
                    onSessionModeChange = {},
                    onSelectSubjects = {},
                    onSelectSystems = {},
                    onSelectStatus = {},
                    onStart = {},
                    onClearFilters = {},
                )
            }
        }

        onNodeWithText("USMLE Step 1").assertIsDisplayed()
        onNodeWithText("120 questions available").assertIsDisplayed()
        onNodeWithText("Subjects").assertIsDisplayed()
        onNodeWithText("Systems").assertIsDisplayed()
        onNodeWithText("Status").assertIsDisplayed()
    }
}
