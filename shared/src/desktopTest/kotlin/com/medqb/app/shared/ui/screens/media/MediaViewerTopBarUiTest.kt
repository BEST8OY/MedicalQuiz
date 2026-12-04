package com.medqb.app.shared.ui.screens.media

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MediaViewerTopBarUiTest {

    @Test
    fun emptyMediaStateDisplaysBackButtonAndInvokesOnBack() = runComposeUiTest {
        var backClicked = false

        setContent {
            MediaViewerScreen(
                mediaFiles = emptyList(),
                resolveMediaFilePath = { it },
                mediaFileExists = { false },
                resolveOverlayPaths = { emptyMap() },
                onBack = { backClicked = true },
            )
        }

        onNodeWithText("Media").assertIsDisplayed()
        onNodeWithContentDescription("Back").assertIsDisplayed().performClick()
        assertTrue(backClicked, "Expected Back button to invoke onBack on empty media state")
    }

    @Test
    fun bottomFloatingToolbarFitsContentWhenOnlyInfoIsShown() = runComposeUiTest {
        var infoClicked = false
        var stretchedWidthPx = 0f

        setContent {
            stretchedWidthPx = with(LocalDensity.current) { 240.dp.toPx() }
            Box(modifier = Modifier.requiredSize(400.dp, 200.dp)) {
                MediaViewerBottomBar(
                    showUI = true,
                    controlsLayout = MediaControlsLayout.InfoOnly,
                    showOverlay = false,
                    onShowOverlayChange = {},
                    onShowInfo = { infoClicked = true },
                    animatedVisibilityScope = null,
                    modifier = Modifier.testTag("media_bottom_toolbar"),
                )
            }
        }

        val toolbarBounds = onNodeWithTag("media_bottom_toolbar").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(
            toolbarBounds.width < stretchedWidthPx,
            "Expected single-action floating toolbar to fit content (<240dp), got ${toolbarBounds.width}px"
        )
        onNodeWithText("Info").assertIsDisplayed().performClick()
        assertTrue(infoClicked, "Expected Info button to invoke onShowInfo")
    }
}
