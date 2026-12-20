package com.medqb.app.shared.ui.screens.quiz.labs

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LabsBottomSheetUiTest {

    @Test
    fun displaysAllFourTabsAndPopulatedReferenceTables() = runComposeUiTest {
        var dismissed = false

        setContent {
            LabsBottomSheet(
                onDismiss = { dismissed = true }
            )
        }

        // Verify bottom sheet title and all 4 tabs
        onNodeWithText("Normal Laboratory Values").assertIsDisplayed()
        onNodeWithTag("labs_tab_serum").assertIsDisplayed()
        onNodeWithTag("labs_tab_cerebrospinal").assertIsDisplayed()
        onNodeWithTag("labs_tab_blood").assertIsDisplayed()
        onNodeWithTag("labs_tab_urine_and_bmi").assertIsDisplayed()

        // Initial tab is Serum (verify top and scrollable bottom rows)
        onNodeWithTag("labs_table_serum").assertIsDisplayed()
        onNodeWithText("Alanine aminotransferase (ALT)").assertIsDisplayed()
        onAllNodesWithText("10–40 U/L").assertCountEquals(2)
        onNodeWithText("Tables will be populated here with reference values.").assertDoesNotExist()
        onNodeWithTag("labs_table_serum").performScrollToNode(hasText("Po₂"))
        onNodeWithText("10.0–14.0 kPa").assertIsDisplayed()

        // Switch to Cerebrospinal
        onNodeWithTag("labs_tab_cerebrospinal").performClick()
        onNodeWithTag("labs_table_cerebrospinal").assertIsDisplayed()
        onNodeWithText("Cerebrospinal Fluid").assertIsDisplayed()
        onNodeWithText("Cell count").assertIsDisplayed()
        onNodeWithText("0–5/mm³").assertIsDisplayed()
        onNodeWithText("40–70 mg/dL").assertIsDisplayed()

        // Switch to Blood (verify top and scrollable bottom rows)
        onNodeWithTag("labs_tab_blood").performClick()
        onNodeWithTag("labs_table_blood").assertIsDisplayed()
        onNodeWithText("Hematologic").assertIsDisplayed()
        onNodeWithText("Erythrocyte count").assertIsDisplayed()
        onNodeWithText("Male: 4.3–5.9 million/mm³").assertIsDisplayed()
        onNodeWithTag("labs_table_blood").performScrollToNode(hasText("Red cell"))
        onNodeWithText("0.019–0.031 L/kg").assertIsDisplayed()

        // Switch to Urine and BMI (shows both Urine and BMI tables)
        onNodeWithTag("labs_tab_urine_and_bmi").performClick()
        onNodeWithTag("labs_table_urine_and_bmi").assertIsDisplayed()
        onNodeWithText("Urine").assertIsDisplayed()
        onNodeWithText("100–300 mg/24 h").assertIsDisplayed()
        onNodeWithTag("labs_table_urine_and_bmi").performScrollToNode(hasText("SI Reference Intervals"))
        onAllNodesWithText("Body Mass Index (BMI)").assertCountEquals(2)
        onNodeWithText("SI Reference Intervals").assertIsDisplayed()
        onNodeWithText("Adult: 19–25 kg/m²").assertIsDisplayed()

        // Click close
        onNodeWithTag("labs_close_button").assertIsDisplayed().performClick()
        assertTrue(dismissed, "Clicking close button should invoke onDismiss")
    }
}
