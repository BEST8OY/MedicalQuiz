package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class QuizPlaceholderStateUiTest {

    @Test
    fun errorStateDisplaysMessageAndInvokesRetryCallback() = runComposeUiTest {
        var retried = false
        setContent {
            QuizPlaceholderState(
                isLoading = false,
                errorMessage = "Disk read timed out",
                onRetry = { retried = true },
                onNavigateHome = {},
            )
        }

        onNodeWithText("Unable to load question").assertIsDisplayed()
        onNodeWithText("Disk read timed out").assertIsDisplayed()
        onNodeWithText("Retry").assertIsDisplayed().performClick()
        assertTrue(retried)
    }

    @Test
    fun emptyStateDisplaysMessageAndInvokesReturnToBankCallback() = runComposeUiTest {
        var navigatedHome = false
        setContent {
            QuizPlaceholderState(
                isLoading = false,
                errorMessage = null,
                onRetry = {},
                onNavigateHome = { navigatedHome = true },
            )
        }

        onNodeWithText("No question selected").assertIsDisplayed()
        onNodeWithText("Select a question to begin or return to the question bank.").assertIsDisplayed()
        onNodeWithText("Return to Bank").assertIsDisplayed().performClick()
        assertTrue(navigatedHome)
    }
}
