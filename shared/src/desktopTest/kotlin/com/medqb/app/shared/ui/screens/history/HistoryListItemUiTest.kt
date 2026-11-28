package com.medqb.app.shared.ui.screens.history

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.StatusFilter
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class HistoryListItemUiTest {

    private fun sampleSession(
        id: String = "session-1",
        databaseName: String = "USMLE Step 1",
        entryName: String = "Cardiology Review",
        currentQuestionIndex: Int = 4,
    ) = QuizSession(
        id = id,
        databaseName = databaseName,
        entryName = entryName,
        selectedSubjectIds = listOf(1L),
        selectedSystemIds = listOf(2L),
        statusFilter = StatusFilter.ALL,
        currentQuestionIndex = currentQuestionIndex,
        updatedAtEpochMillis = 1000000000L,
        selectedDifficultyTiers = setOf(DifficultyTier.INTERMEDIATE),
    )

    @Test
    fun displaysEntryTitleAndDatabaseName() = runComposeUiTest {
        val session = sampleSession()

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = false,
                selectionModeEnabled = false,
                onClick = {},
                onLongPress = {},
                onSwipeDelete = {},
                onRename = {},
            )
        }

        onNodeWithText("Cardiology Review").assertIsDisplayed()
        onNodeWithText("USMLE Step 1").assertIsDisplayed()
    }

    @Test
    fun clickInvokesCallback() = runComposeUiTest {
        val session = sampleSession()
        var clicked = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = false,
                selectionModeEnabled = false,
                onClick = { clicked = true },
                onLongPress = {},
                onSwipeDelete = {},
                onRename = {},
            )
        }

        onNodeWithText("Cardiology Review").performClick()
        assertTrue(clicked)
    }

    @Test
    fun selectionModeInvokesClick() = runComposeUiTest {
        val session = sampleSession()
        var clicked = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = true,
                selectionModeEnabled = true,
                onClick = { clicked = true },
                onLongPress = {},
                onSwipeDelete = {},
                onRename = {},
            )
        }

        onNodeWithText("Cardiology Review").performClick()
        assertTrue(clicked)
    }

    @Test
    fun exposesAccessibilityCustomActionsForDeleteAndRename() = runComposeUiTest {
        val session = sampleSession()
        var deleted = false
        var renamed = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = false,
                selectionModeEnabled = false,
                onClick = {},
                onLongPress = {},
                onSwipeDelete = { deleted = true },
                onRename = { renamed = true },
            )
        }

        val cardNode = onNodeWithText("Cardiology Review")
        cardNode.assertIsDisplayed()

        val semanticsNode = cardNode.fetchSemanticsNode()
        val actions = semanticsNode.config.getOrElse(SemanticsActions.CustomActions) { emptyList() }
        val deleteAction = actions.firstOrNull { it.label == "Delete" }
        val renameAction = actions.firstOrNull { it.label == "Rename" }

        assertTrue(deleteAction != null, "Delete action must be present in semantics")
        assertTrue(renameAction != null, "Rename action must be present in semantics")

        deleteAction.action()
        renameAction.action()

        assertTrue(deleted)
        assertTrue(renamed)
    }

    @Test
    fun swipeLeftInvokesDelete() = runComposeUiTest {
        val session = sampleSession()
        var deleted = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = false,
                selectionModeEnabled = false,
                onClick = {},
                onLongPress = {},
                onSwipeDelete = { deleted = true },
                onRename = {},
            )
        }

        onNodeWithText("Cardiology Review").performTouchInput { swipeLeft() }
        waitForIdle()
        assertTrue(deleted)
    }

    @Test
    fun swipeRightInvokesRenameAndResetsCard() = runComposeUiTest {
        val session = sampleSession()
        var renamed = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = false,
                selectionModeEnabled = false,
                onClick = {},
                onLongPress = {},
                onSwipeDelete = {},
                onRename = { renamed = true },
            )
        }

        onNodeWithText("Cardiology Review").performTouchInput { swipeRight() }
        waitForIdle()
        assertTrue(renamed)
        onNodeWithText("Cardiology Review").assertIsDisplayed()
    }

    @Test
    fun selectionModeDisablesSwipeGestures() = runComposeUiTest {
        val session = sampleSession()
        var deleted = false
        var renamed = false

        setContent {
            HistoryListItem(
                entry = session,
                isSelected = true,
                selectionModeEnabled = true,
                onClick = {},
                onLongPress = {},
                onSwipeDelete = { deleted = true },
                onRename = { renamed = true },
            )
        }

        onNodeWithText("Cardiology Review").performTouchInput { swipeLeft() }
        waitForIdle()
        onNodeWithText("Cardiology Review").performTouchInput { swipeRight() }
        waitForIdle()

        assertFalse(deleted)
        assertFalse(renamed)
    }
}
