package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RenameDialogUiTest {

    @Test
    fun compactLandscapeKeepsSaveAndCancelActionsDisplayed() = runComposeUiTest {
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(640.dp, 320.dp)) {
                RenameDialog(
                    currentName = "Cardiology Session",
                    onNameChange = {},
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }

        onNodeWithText("Rename entry").assertIsDisplayed()
        onNodeWithText("Save").assertIsDisplayed()
        onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun clickingOutsideDialogDismissesIt() = runComposeUiTest {
        var dismissed = false
        setContent {
            Box(modifier = Modifier.fillMaxSize()) {
                ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(800.dp, 600.dp)) {
                    RenameDialog(
                        currentName = "Cardiology Session",
                        onNameChange = {},
                        onConfirm = {},
                        onDismiss = { dismissed = true },
                    )
                }
            }
        }

        onNodeWithText("Rename entry").assertIsDisplayed()
        onAllNodes(isRoot(), useUnmergedTree = true)[1].performTouchInput {
            click(Offset(5f, 5f))
        }
        waitForIdle()
        assertTrue(dismissed, "Clicking outside DialogShell should invoke onDismiss")
    }

    @Test
    fun editingBackToInitialNameSyncsLatestTextAndValidatesBlankAndMaxLength() = runComposeUiTest {
        var name by mutableStateOf("Cardiology Session")
        var confirmedName: String? = null

        setContent {
            RenameDialog(
                currentName = name,
                onNameChange = { name = it },
                onConfirm = { confirmedName = name },
                onDismiss = {},
                maxLength = 20,
            )
        }

        val input = onNodeWithTag("rename_name_input")
        input.performTextReplacement("Cardiology Review")
        waitForIdle()
        assertEquals("Cardiology Review", name)
        onNodeWithText("17 / 20").assertIsDisplayed()

        // Reverting back to the initial value must still propagate to caller state
        input.performTextReplacement("Cardiology Session")
        waitForIdle()
        assertEquals("Cardiology Session", name)

        // Blank input disables Save and displays error message
        input.performTextReplacement("   ")
        waitForIdle()
        onNodeWithText("Name cannot be empty").assertIsDisplayed()
        onNodeWithText("Save").assertIsNotEnabled()

        // Input exceeding maxLength is rejected
        input.performTextReplacement("Valid")
        waitForIdle()
        input.performTextInput("12345678901234567890")
        waitForIdle()
        assertEquals("Valid", name)
        onNodeWithText("Save").assertIsEnabled().performClick()
        assertEquals("Valid", confirmedName)
    }

    @Test
    fun imeDoneSubmitsValidEditedName() = runComposeUiTest {
        var name by mutableStateOf("Initial")
        var confirmedName: String? = null

        setContent {
            RenameDialog(
                currentName = name,
                onNameChange = { name = it },
                onConfirm = { confirmedName = name },
                onDismiss = {},
            )
        }

        val input = onNodeWithTag("rename_name_input")
        input.performTextReplacement("Renamed")
        input.performImeAction()
        waitForIdle()

        assertEquals("Renamed", confirmedName)
    }
}
