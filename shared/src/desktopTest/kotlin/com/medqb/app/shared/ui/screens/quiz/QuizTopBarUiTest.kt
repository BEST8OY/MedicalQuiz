package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class QuizTopBarUiTest {

    @Test
    fun displaysResetButtonWhenEnabledAndConfirmsReset() = runComposeUiTest {
        var resetClicks = 0

        setContent {
            TopBar(
                title = "Cardiology",
                canResetLog = true,
                onResetLogClick = { resetClicks++ },
                onNavigateBack = {},
                onSettingsClick = {},
            )
        }

        onNodeWithTag("quiz_reset_button").assertIsDisplayed().assertIsEnabled()
        onNodeWithContentDescription("Reset current question log").assertIsDisplayed().performClick()

        onNodeWithText("Reset Question Log?").assertIsDisplayed()
        onNodeWithText("Reset").performClick()
        assertEquals(1, resetClicks, "Confirming reset dialog should invoke onResetLogClick")
    }

    @Test
    fun resetButtonDisabledWhenCanResetLogIsFalse() = runComposeUiTest {
        setContent {
            TopBar(
                title = "Cardiology",
                canResetLog = false,
                onResetLogClick = {},
                onNavigateBack = {},
                onSettingsClick = {},
            )
        }

        onNodeWithTag("quiz_reset_button").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun limitsAppBarActionsToTwoByMovingMarkToToolbar() = runComposeUiTest {
        setContent {
            TopBar(
                title = "Cardiology and Electrophysiology Comprehensive Review Session",
                canResetLog = true,
                onResetLogClick = {},
                onNavigateBack = {},
                onSettingsClick = {},
            )
        }

        onNodeWithText("Cardiology and Electrophysiology Comprehensive Review Session").assertIsDisplayed()
        onNodeWithTag("quiz_reset_button").assertIsDisplayed()
        onNodeWithContentDescription("Settings").assertIsDisplayed()
        onNodeWithTag("quiz_mark_button").assertDoesNotExist()
        onNodeWithContentDescription("Mark question").assertDoesNotExist()
    }
}
