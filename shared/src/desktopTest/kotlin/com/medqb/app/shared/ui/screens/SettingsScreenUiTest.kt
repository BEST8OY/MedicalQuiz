package com.medqb.app.shared.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.FontScalePresets
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SettingsScreenUiTest {

    @Test
    fun displaysAllSettingsSectionsByDefault() = runComposeUiTest {
        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = null,
                onShowMetadataToggle = {},
                onFontScaleChange = {},
                onBack = {},
            )
        }

        onNodeWithText("Settings").assertIsDisplayed()
        onNodeWithContentDescription("Back").assertIsDisplayed()

        // Section 1
        onNodeWithText("Quiz Experience").assertIsDisplayed()
        onNodeWithText("Show metadata").assertIsDisplayed()
        onNodeWithText("Display subjects and systems after answering").assertIsDisplayed()

        // Section 2
        onNodeWithText("Appearance & Accessibility").assertIsDisplayed()
        onNodeWithText("Use system font size").assertIsDisplayed()
        onNodeWithText("Match the font size to your device system settings").assertIsDisplayed()

        // When system size is enabled, custom presets and preview should not exist in semantics tree
        onNodeWithText("Reading text size").assertDoesNotExist()
        onNodeWithText("LIVE PREVIEW").assertDoesNotExist()

        // Scope notice
        onNodeWithText("Custom typography sizes apply exclusively to medical questions, answers, and media rich text descriptions.").assertIsDisplayed()
    }

    @Test
    fun togglesShowMetadata() = runComposeUiTest {
        var toggledValue: Boolean? = null

        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = null,
                onShowMetadataToggle = { toggledValue = it },
                onFontScaleChange = {},
                onBack = {},
            )
        }

        onNodeWithText("Show metadata").performClick()
        assertEquals(false, toggledValue)
    }

    @Test
    fun customFontSizeRevealsPresetButtonsAndLivePreview() = runComposeUiTest {
        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = FontScalePresets.DEFAULT,
                onShowMetadataToggle = {},
                onFontScaleChange = {},
                onBack = {},
            )
        }

        onNodeWithText("Reading text size").assertIsDisplayed()
        onNodeWithText("Default · 1.0×").assertIsDisplayed()
        onNodeWithText("0.9×").assertIsDisplayed()
        onNodeWithText("1.0×").assertIsDisplayed()
        onNodeWithText("1.15×").assertIsDisplayed()
        onNodeWithText("1.3×").assertIsDisplayed()
        onNodeWithText("LIVE PREVIEW").assertIsDisplayed()
        onNodeWithText("A 62-year-old female presents with progressive shortness of breath, bilateral ankle swelling, and orthopnea.").assertIsDisplayed()
        onNodeWithText("Congestive Heart Failure").assertIsDisplayed()
        onNodeWithText("Acute Pulmonary Embolism").assertIsDisplayed()
    }

    @Test
    fun selectingFontScalePresetInvokesCallbackOnlyWhenChanged() = runComposeUiTest {
        val emitted = mutableListOf<Float?>()

        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = FontScalePresets.DEFAULT,
                onShowMetadataToggle = {},
                onFontScaleChange = { emitted.add(it) },
                onBack = {},
            )
        }

        onNodeWithText("1.0×").performClick()
        assertTrue(emitted.isEmpty(), "Expected clicking already-selected preset not to write again")

        onNodeWithText("1.3×").performClick()
        assertEquals(listOf<Float?>(FontScalePresets.EXTRA_LARGE), emitted)
    }

    @Test
    fun togglingUseSystemFontSizeSwitchesToCustomScale() = runComposeUiTest {
        var newScale: Float? = Float.MIN_VALUE

        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = null, // currently system font size (checked = true)
                onShowMetadataToggle = {},
                onFontScaleChange = { newScale = it },
                onBack = {},
            )
        }

        // Tapping the row unchecks system font size, requesting DEFAULT custom scale
        onNodeWithText("Use system font size").performClick()
        assertEquals(FontScalePresets.DEFAULT, newScale)
    }

    @Test
    fun togglingUseSystemFontSizeWhenDisabledRestoresNull() = runComposeUiTest {
        var restoredScale: Float? = Float.MIN_VALUE

        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = FontScalePresets.LARGE, // custom size is active (checked = false)
                onShowMetadataToggle = {},
                onFontScaleChange = { restoredScale = it },
                onBack = {},
            )
        }

        // Tapping the row checks system font size, requesting null
        onNodeWithText("Use system font size").performClick()
        assertNull(restoredScale)
    }

    @Test
    fun backButtonTriggersOnBack() = runComposeUiTest {
        var backTriggered = false

        setContent {
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = null,
                onShowMetadataToggle = {},
                onFontScaleChange = {},
                onBack = { backTriggered = true },
            )
        }

        onNodeWithContentDescription("Back").performClick()
        assertTrue(backTriggered)
    }

    @Test
    fun enablingUseSystemFontSizeCollapsesWithoutEndJump() = runComposeUiTest {
        mainClock.autoAdvance = false
        val infoNoticeText =
            "Custom typography sizes apply exclusively to medical questions, answers, and media rich text descriptions."

        setContent {
            var fontScale by remember { mutableStateOf<Float?>(FontScalePresets.DEFAULT) }
            SettingsScreen(
                showMetadata = true,
                fontScalePreference = fontScale,
                onShowMetadataToggle = {},
                onFontScaleChange = { fontScale = it },
                onBack = {},
            )
        }

        mainClock.advanceTimeByFrame()
        val initialNoticeTop = onNodeWithText(infoNoticeText).getUnclippedBoundsInRoot().top

        onNodeWithText("Use system font size").performClick()
        mainClock.advanceTimeByFrame()

        var previousTop = onNodeWithText(infoNoticeText).getUnclippedBoundsInRoot().top
        var unmountJump = 0.dp
        var sawUnmount = false

        repeat(45) {
            val existedBefore = onAllNodesWithText("Reading text size").fetchSemanticsNodes().isNotEmpty()
            mainClock.advanceTimeBy(16L)
            val currentTop = onNodeWithText(infoNoticeText).getUnclippedBoundsInRoot().top
            val existsAfter = onAllNodesWithText("Reading text size").fetchSemanticsNodes().isNotEmpty()

            assertTrue(
                currentTop <= previousTop + 0.5.dp,
                "Expected Info Notice to move monotonically up, but moved from $previousTop to $currentTop",
            )
            if (existedBefore && !existsAfter) {
                sawUnmount = true
                unmountJump = previousTop - currentTop
            }
            previousTop = currentTop
        }

        assertTrue(sawUnmount, "Expected custom font card to finish exiting within 720ms")
        assertTrue(previousTop < initialNoticeTop, "Expected Info Notice to move up after collapse")
        assertTrue(
            unmountJump <= 2.dp,
            "Expected smooth collapse on unmount, but Info Notice jumped by $unmountJump",
        )
    }
}
