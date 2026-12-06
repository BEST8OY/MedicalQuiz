package com.medqb.app.shared.ui.dialogs.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.medqb.app.shared.ui.dialogs.SubjectFilterBottomSheet
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class, ExperimentalMaterial3Api::class)
class AdaptiveSheetComponentsUiTest {

    @Composable
    private fun SampleAdaptiveSheet() {
        MedQBModalBottomSheet(onDismissRequest = {}) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text("Adaptive Sheet Content")
            }
        }
    }

    @Test
    fun phoneLandscapeUsesModalBottomSheetWithDragHandleInsteadOfDialog() = runComposeUiTest {
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(900.dp, 410.dp)) {
                SampleAdaptiveSheet()
            }
        }

        onNodeWithText("Adaptive Sheet Content").assertIsDisplayed()
        onNodeWithTag("modal_sheet_drag_handle", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithTag("modal_sheet_dialog").assertDoesNotExist()
    }

    @Test
    fun expandedViewportWithNonCompactHeightPromotesSheetToDialog() = runComposeUiTest {
        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(900.dp, 600.dp)) {
                SampleAdaptiveSheet()
            }
        }

        onNodeWithText("Adaptive Sheet Content").assertIsDisplayed()
        onNodeWithTag("modal_sheet_dialog").assertIsDisplayed()
        onNodeWithTag("modal_sheet_drag_handle", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun cancellingDragHandleDismissOnFullHeightSheetKeepsItemsAndButtonsSelectable() = runComposeUiTest {
        val visibleSubjects = (1..6).map { index ->
            Subject(id = index.toLong(), name = "Subject $index", count = 10)
        }
        var appliedIncluded: Set<Long>? = null
        var dismissed = false

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(412.dp, 760.dp)) {
                SubjectFilterBottomSheet(
                    resource = Resource.Success(visibleSubjects),
                    selectedIds = emptySet(),
                    excludedIds = emptySet(),
                    onApply = { inc, _ -> appliedIncluded = inc },
                    onRetry = {},
                    onDismiss = { dismissed = true },
                )
            }
        }

        onNodeWithText("Subject 1").assertIsDisplayed()
        onNodeWithText("Subject 6").assertIsDisplayed()

        // Drag the drag handle down slightly and back up (cancelling dismissal)
        onNodeWithTag("modal_sheet_drag_handle", useUnmergedTree = true).performTouchInput {
            down(center)
            moveBy(Offset(0f, 36f))
            moveBy(Offset(0f, -36f))
            advanceEventTime(200L)
            up()
        }
        waitForIdle()

        // Drag down inside the visible list below positional threshold and release without velocity
        onNodeWithTag("selection_list").performTouchInput {
            down(center)
            moveBy(Offset(0f, 24f))
            advanceEventTime(200L)
            up()
        }
        waitForIdle()

        // Items and buttons must remain responsive and selectable
        onNodeWithText("Subject 1").performClick()
        onNode(hasText("Subject 1") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithText("Apply").performClick()

        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(false, dismissed)
    }
}
