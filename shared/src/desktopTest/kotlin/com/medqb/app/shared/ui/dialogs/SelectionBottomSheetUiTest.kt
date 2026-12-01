package com.medqb.app.shared.ui.dialogs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SelectionBottomSheetUiTest {

    @Test
    fun displaysSubjectDialogWithProperVerticalLayoutWithoutOverlap() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Aging", count = 12),
            Subject(id = 2L, name = "Allergy and immunology", count = 25),
            Subject(id = 3L, name = "Anatomy", count = 50),
        )

        setContent {
            SubjectFilterBottomSheet(
                resource = Resource.Success(testSubjects),
                selectedIds = emptySet(),
                excludedIds = emptySet(),
                onApply = { _, _ -> },
                onRetry = {},
                onDismiss = {},
            )
        }

        // Header
        val header = onNodeWithText("Select subjects").assertIsDisplayed()
        // Search bar
        val search = onNodeWithText("Search...").assertIsDisplayed()
        // Help banner
        val help = onNodeWithText("Tap to cycle: Include \u2192 Exclude \u2192 Reset").assertIsDisplayed()
        // Subtitle & actions
        val subtitle = onNodeWithText("All items (none excluded)").assertIsDisplayed()
        onNodeWithText("Select all").assertIsDisplayed()
        // List items
        val aging = onNodeWithText("Aging").assertIsDisplayed()
        // Dialog actions
        val apply = onNodeWithText("Apply").assertIsDisplayed()
        onNodeWithText("Cancel").assertIsDisplayed()

        // Verify vertical ordering to ensure NO overlapping
        val headerBounds = header.getUnclippedBoundsInRoot()
        val searchBounds = search.getUnclippedBoundsInRoot()
        val helpBounds = help.getUnclippedBoundsInRoot()
        val subtitleBounds = subtitle.getUnclippedBoundsInRoot()
        val agingBounds = aging.getUnclippedBoundsInRoot()
        val applyBounds = apply.getUnclippedBoundsInRoot()

        assertTrue(searchBounds.top >= headerBounds.bottom, "Search should be below header")
        assertTrue(helpBounds.top >= searchBounds.bottom, "Help banner should be below search")
        assertTrue(subtitleBounds.top >= helpBounds.bottom, "Subtitle row should be below help banner")
        assertTrue(agingBounds.top >= subtitleBounds.bottom, "List item should be below subtitle row")
        assertTrue(applyBounds.top >= agingBounds.bottom, "Apply button should be below list items")
    }

    @Test
    fun cyclesSelectionStateAndApplies() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Aging", count = 12),
        )
        var appliedIncluded: Set<Long>? = null
        var appliedExcluded: Set<Long>? = null

        setContent {
            SubjectFilterBottomSheet(
                resource = Resource.Success(testSubjects),
                selectedIds = emptySet(),
                excludedIds = emptySet(),
                onApply = { inc, exc ->
                    appliedIncluded = inc
                    appliedExcluded = exc
                },
                onRetry = {},
                onDismiss = {},
            )
        }

        // Click row once -> INCLUDED
        onNodeWithText("Aging").performClick()
        onNode(hasText("Aging") and hasStateDescription("Included")).assertIsDisplayed()

        // Click Apply
        onNodeWithText("Apply").performClick()
        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(emptySet(), appliedExcluded)
    }

    @Test
    fun cyclesFullThreeStatesAndAppliesIncludedAndExcludedSets() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Cardiology", count = 10),
            Subject(id = 2L, name = "Neurology", count = 8),
            Subject(id = 3L, name = "Renal", count = 6),
        )
        var appliedIncluded: Set<Long>? = null
        var appliedExcluded: Set<Long>? = null

        setContent {
            SubjectFilterBottomSheet(
                resource = Resource.Success(testSubjects),
                selectedIds = emptySet(),
                excludedIds = emptySet(),
                onApply = { inc, exc ->
                    appliedIncluded = inc
                    appliedExcluded = exc
                },
                onRetry = {},
                onDismiss = {},
            )
        }

        // Row 1: NEUTRAL -> INCLUDED
        onNodeWithText("Cardiology").performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()

        // Row 2: NEUTRAL -> INCLUDED -> EXCLUDED
        onNodeWithText("Neurology").performClick()
        onNodeWithText("Neurology").performClick()
        onNode(hasText("Neurology") and hasStateDescription("Excluded")).assertIsDisplayed()

        // Row 3: NEUTRAL -> INCLUDED -> EXCLUDED -> NEUTRAL
        onNodeWithText("Renal").performClick()
        onNode(hasText("Renal") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithText("Renal").performClick()
        onNode(hasText("Renal") and hasStateDescription("Excluded")).assertIsDisplayed()
        onNodeWithText("Renal").performClick()
        onNode(hasText("Renal") and hasStateDescription("Not selected")).assertIsDisplayed()

        onNodeWithText("Apply").performClick()
        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(setOf(2L), appliedExcluded)
    }

    @Test
    fun searchFiltersItemsSelectsOnlyVisibleAndShowsEmptyMatches() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Cardiology", count = 10),
            Subject(id = 2L, name = "Neurology", count = 8),
            Subject(id = 3L, name = "Psychiatry", count = 5),
        )
        var appliedIncluded: Set<Long>? = null
        var appliedExcluded: Set<Long>? = null

        setContent {
            SubjectFilterBottomSheet(
                resource = Resource.Success(testSubjects),
                selectedIds = emptySet(),
                excludedIds = setOf(2L),
                onApply = { inc, exc ->
                    appliedIncluded = inc
                    appliedExcluded = exc
                },
                onRetry = {},
                onDismiss = {},
            )
        }

        // Filter to a single matching item
        onNode(hasSetTextAction()).performTextReplacement("Cardio")
        onNodeWithText("Cardiology").assertIsDisplayed()
        onNodeWithText("Neurology").assertDoesNotExist()
        onNodeWithText("Select visible (1)").assertIsDisplayed()
        onNodeWithText("Clear visible").assertIsDisplayed()

        // Selecting visible affects only filtered item; pre-existing exclusion on Neurology remains
        onNodeWithText("Select visible (1)").performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()

        // Query with no matches shows empty state
        onNode(hasSetTextAction()).performTextReplacement("ZZZZ")
        onNodeWithText("No matches found").assertIsDisplayed()

        // Clear search restores full list and Apply preserves Cardiology included + Neurology excluded
        onNodeWithContentDescription("Clear search").performClick()
        onNodeWithText("Neurology").assertIsDisplayed()
        onNodeWithText("Apply").performClick()

        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(setOf(2L), appliedExcluded)
    }

    @Test
    fun errorAndEmptyResourcesDisplayStateAndInvokeCallbacks() = runComposeUiTest {
        var resource by mutableStateOf<Resource<List<Subject>>>(Resource.Error("Failed to load subjects"))
        var retryClicks = 0
        var dismissClicks = 0

        setContent {
            SubjectFilterBottomSheet(
                resource = resource,
                selectedIds = emptySet(),
                excludedIds = emptySet(),
                onApply = { _, _ -> },
                onRetry = { retryClicks++ },
                onDismiss = { dismissClicks++ },
            )
        }

        onNodeWithText("Failed to load subjects").assertIsDisplayed()
        onNodeWithText("Retry").performClick()
        assertEquals(1, retryClicks)
        onNodeWithText("Close").performClick()
        assertEquals(1, dismissClicks)

        resource = Resource.Success(emptyList())
        waitForIdle()

        onNodeWithText("No subjects found").assertIsDisplayed()
        onNodeWithText("Close").performClick()
        assertEquals(2, dismissClicks)
    }

    @Test
    fun systemFilterBottomSheetAppliesSelectedAndExcludedSystems() = runComposeUiTest {
        val testSystems = listOf(
            System(id = 10L, name = "Cardiovascular", count = 40),
            System(id = 20L, name = "Respiratory", count = 35),
        )
        var appliedIncluded: Set<Long>? = null
        var appliedExcluded: Set<Long>? = null

        setContent {
            SystemFilterBottomSheet(
                resource = Resource.Success(testSystems),
                selectedIds = emptySet(),
                excludedIds = emptySet(),
                onApply = { inc, exc ->
                    appliedIncluded = inc
                    appliedExcluded = exc
                },
                onRetry = {},
                onDismiss = {},
            )
        }

        onNodeWithText("Select systems").assertIsDisplayed()
        onNodeWithText("Cardiovascular").performClick()
        onNodeWithText("Respiratory").performClick()
        onNodeWithText("Respiratory").performClick()

        onNodeWithText("Apply").performClick()
        assertEquals(setOf(10L), appliedIncluded)
        assertEquals(setOf(20L), appliedExcluded)
    }
}
