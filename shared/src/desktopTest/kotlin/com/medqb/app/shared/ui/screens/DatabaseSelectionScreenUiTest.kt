package com.medqb.app.shared.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import com.medqb.app.shared.ui.theme.AppTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DatabaseSelectionScreenUiTest {

    @Test
    fun displaysDatabasesAndTriggersSelection() = runComposeUiTest {
        val testDatabases = listOf("USMLE Step 1", "Internal Medicine", "Surgery")
        var selectedDb: String? = null

        setContent {
            DatabaseSelectionScreen(
                databases = testDatabases,
                isLoading = false,
                errorMessage = null,
                onRefreshDatabases = {},
                onDatabaseSelected = { selectedDb = it },
                onOpenSettings = {},
            )
        }

        onNodeWithText("Select QBank").assertIsDisplayed()
        onNodeWithText("USMLE Step 1").assertIsDisplayed()
        onNodeWithText("Internal Medicine").assertIsDisplayed()
        onNodeWithText("Surgery").assertIsDisplayed()

        onNodeWithText("Internal Medicine").performClick()
        assertEquals("Internal Medicine", selectedDb)
    }

    @Test
    fun displaysEmptyStateWhenNoDatabases() = runComposeUiTest {
        setContent {
            DatabaseSelectionScreen(
                databases = emptyList(),
                isLoading = false,
                errorMessage = null,
                onRefreshDatabases = {},
                onDatabaseSelected = {},
                onOpenSettings = {},
            )
        }

        onNodeWithText("No QBanks found").assertIsDisplayed()
        onNodeWithText("Add .db files to /MedQB/QBanks and pull to refresh.").assertIsDisplayed()
    }

    @Test
    fun settingsButtonTriggersCallback() = runComposeUiTest {
        var settingsOpened = false

        setContent {
            DatabaseSelectionScreen(
                databases = listOf("Test.db"),
                isLoading = false,
                errorMessage = null,
                onRefreshDatabases = {},
                onDatabaseSelected = {},
                onOpenSettings = { settingsOpened = true },
            )
        }

        onNodeWithText("Select QBank").assertIsDisplayed()
        onNodeWithContentDescription("Open settings")
            .assertIsDisplayed()
            .performClick()
        assertTrue(settingsOpened)
    }

    @Test
    fun displaysLoadingIndicatorDuringInitialEmptyLoad() = runComposeUiTest {
        setContent {
            DatabaseSelectionScreen(
                databases = emptyList(),
                isLoading = true,
                errorMessage = null,
                onRefreshDatabases = {},
                onDatabaseSelected = {},
                onOpenSettings = {},
            )
        }

        onNodeWithTag("database_loading_indicator").assertIsDisplayed()
        onNodeWithText("Loading QBanks...").assertIsDisplayed()
        onNodeWithText("No QBanks found").assertDoesNotExist()
    }

    @Test
    fun keepsDatabaseListVisibleWhileRefreshing() = runComposeUiTest {
        setContent {
            DatabaseSelectionScreen(
                databases = listOf("USMLE Step 1"),
                isLoading = true,
                errorMessage = null,
                onRefreshDatabases = {},
                onDatabaseSelected = {},
                onOpenSettings = {},
            )
        }

        onNodeWithText("USMLE Step 1").assertIsDisplayed()
        onNodeWithTag("database_loading_indicator").assertDoesNotExist()
    }

    @Test
    fun topBarColorStaysSurfaceDuringPullToRefresh() = runComposeUiTest {
        val databases = (1..20).map { "QBank $it.db" }
        var isLoading by mutableStateOf(false)
        var refreshCount by mutableIntStateOf(0)
        var surfaceColor = Color.Unspecified
        var scrolledColor = Color.Unspecified

        setContent {
            AppTheme(useDarkTheme = false) {
                surfaceColor = MaterialTheme.colorScheme.surface
                scrolledColor = MaterialTheme.colorScheme.surfaceContainer
                DatabaseSelectionScreen(
                    databases = databases,
                    isLoading = isLoading,
                    errorMessage = null,
                    onRefreshDatabases = {
                        refreshCount++
                        isLoading = true
                    },
                    onDatabaseSelected = {},
                    onOpenSettings = {},
                )
            }
        }

        waitForIdle()
        assertNotEquals(surfaceColor, scrolledColor)
        assertColorClose(surfaceColor, onRoot().captureToImage().toPixelMap()[10, 10])

        onNodeWithText("QBank 1.db").performTouchInput {
            down(center)
            moveBy(Offset(0f, 300f))
        }
        waitForIdle()
        assertColorClose(surfaceColor, onRoot().captureToImage().toPixelMap()[10, 10])

        onNodeWithText("QBank 1.db").performTouchInput {
            up()
        }
        mainClock.advanceTimeBy(500L)
        waitForIdle()
        assertEquals(1, refreshCount)
        assertColorClose(surfaceColor, onRoot().captureToImage().toPixelMap()[10, 10])
    }

    @Test
    fun topBarColorTransitionsWhenScrollingList() = runComposeUiTest {
        val databases = (1..30).map { "QBank $it.db" }
        var surfaceColor = Color.Unspecified
        var scrolledColor = Color.Unspecified

        setContent {
            AppTheme(useDarkTheme = false) {
                surfaceColor = MaterialTheme.colorScheme.surface
                scrolledColor = MaterialTheme.colorScheme.surfaceContainer
                DatabaseSelectionScreen(
                    databases = databases,
                    isLoading = false,
                    errorMessage = null,
                    onRefreshDatabases = {},
                    onDatabaseSelected = {},
                    onOpenSettings = {},
                )
            }
        }

        waitForIdle()
        assertNotEquals(surfaceColor, scrolledColor)
        assertColorClose(surfaceColor, onRoot().captureToImage().toPixelMap()[10, 10])

        onNodeWithText("QBank 1.db").performTouchInput {
            swipeUp(startY = bottom, endY = top)
        }
        mainClock.advanceTimeBy(500L)
        waitForIdle()

        assertColorClose(scrolledColor, onRoot().captureToImage().toPixelMap()[10, 10])
    }

    private fun assertColorClose(expected: Color, actual: Color, tolerance: Float = 0.02f) {
        assertTrue(
            abs(expected.red - actual.red) <= tolerance &&
                abs(expected.green - actual.green) <= tolerance &&
                abs(expected.blue - actual.blue) <= tolerance &&
                abs(expected.alpha - actual.alpha) <= tolerance,
            "Expected color $expected within tolerance $tolerance, but was $actual",
        )
    }
}
