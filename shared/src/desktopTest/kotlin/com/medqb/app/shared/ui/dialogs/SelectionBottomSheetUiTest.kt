package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import kotlin.math.abs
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

        // Header & summary subtitle
        val header = onNodeWithText("Select subjects").assertIsDisplayed()
        val subtitle = onNodeWithText("All items (none excluded)").assertIsDisplayed()
        // Search bar
        val search = onNodeWithText("Search subjects...").assertIsDisplayed()
        // Utility strip
        val selectAll = onNodeWithText("Select all").assertIsDisplayed()
        // Help legend
        val help = onNodeWithText("Tap to cycle: Include \u2192 Exclude \u2192 Reset").assertIsDisplayed()
        // List items + count metadata
        val aging = onNodeWithText("Aging").assertIsDisplayed()
        onNodeWithText("12 questions").assertIsDisplayed()
        // Sheet actions
        onNodeWithText("Reset").assertIsDisplayed().assertIsNotEnabled()
        val apply = onNodeWithText("Apply").assertIsDisplayed()
        onNodeWithText("Cancel").assertIsDisplayed()

        // Verify vertical ordering to ensure NO overlapping
        val headerBounds = header.getUnclippedBoundsInRoot()
        val subtitleBounds = subtitle.getUnclippedBoundsInRoot()
        val searchBounds = search.getUnclippedBoundsInRoot()
        val selectAllBounds = selectAll.getUnclippedBoundsInRoot()
        val helpBounds = help.getUnclippedBoundsInRoot()
        val agingBounds = aging.getUnclippedBoundsInRoot()
        val applyBounds = apply.getUnclippedBoundsInRoot()

        assertTrue(subtitleBounds.top >= headerBounds.bottom, "Summary subtitle should be below title")
        assertTrue(searchBounds.top >= subtitleBounds.bottom, "Search should be below header summary")
        assertTrue(selectAllBounds.top >= searchBounds.bottom, "Utility strip should be below search")
        assertTrue(helpBounds.top >= selectAllBounds.bottom, "Help legend should be below utility strip")
        assertTrue(agingBounds.top >= helpBounds.bottom, "List item should be below help legend")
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
        onNodeWithText("1/3").assertIsDisplayed()
        onNodeWithText("Neurology").assertDoesNotExist()
        onNodeWithText("Select visible (1)").assertIsDisplayed()
        onNodeWithText("Clear visible").assertIsDisplayed()

        // Selecting visible affects only filtered item; pre-existing exclusion on Neurology remains
        onNodeWithText("Select visible (1)").performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()

        // Query with no matches shows empty state and Clear search button
        onNode(hasSetTextAction()).performTextReplacement("ZZZZ")
        onNodeWithText("No matches found").assertIsDisplayed()
        onNodeWithText("0/3").assertIsDisplayed()

        // Clear search restores full list and Apply preserves Cardiology included + Neurology excluded
        onNodeWithContentDescription("Clear search").performClick()
        onNodeWithText("Neurology").assertIsDisplayed()
        onNodeWithText("Apply").performClick()

        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(setOf(2L), appliedExcluded)
    }

    @Test
    fun searchMaintainsStableSheetHeightWhenFilteringDownToOneOrZeroItems() = runComposeUiTest {
        val testSubjects = (1..12).map { index ->
            Subject(id = index.toLong(), name = "Subject $index", count = index * 5)
        }

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(412.dp, 800.dp)) {
                SubjectFilterBottomSheet(
                    resource = Resource.Success(testSubjects),
                    selectedIds = emptySet(),
                    excludedIds = emptySet(),
                    onApply = { _, _ -> },
                    onRetry = {},
                    onDismiss = {},
                )
            }
        }

        val initialSearchTop = onNodeWithTag("selection_search_field").getUnclippedBoundsInRoot().top
        val initialApplyBottom = onNodeWithText("Apply").getUnclippedBoundsInRoot().bottom

        // Narrow to 1 match — search bar and bottom actions must stay vertically anchored
        onNode(hasSetTextAction()).performTextReplacement("Subject 12")
        onNode(hasText("Subject 12") and hasStateDescription("Not selected")).assertIsDisplayed()
        val oneMatchSearchTop = onNodeWithTag("selection_search_field").getUnclippedBoundsInRoot().top
        val oneMatchApplyBottom = onNodeWithText("Apply").getUnclippedBoundsInRoot().bottom
        assertTrue(abs(oneMatchSearchTop.value - initialSearchTop.value) <= 1f, "Search bar should not jump on 1 match")
        assertTrue(abs(oneMatchApplyBottom.value - initialApplyBottom.value) <= 1f, "Sheet bottom should stay stable on 1 match")

        // Narrow to 0 matches and clear from empty state button
        onNode(hasSetTextAction()).performTextReplacement("NoSuchSubject")
        onNodeWithText("No matches found").assertIsDisplayed()
        val emptySearchTop = onNodeWithTag("selection_search_field").getUnclippedBoundsInRoot().top
        assertTrue(abs(emptySearchTop.value - initialSearchTop.value) <= 1f, "Search bar should not jump on empty matches")

        onNodeWithText("Clear search").performClick()
        onNodeWithText("Subject 1").assertIsDisplayed()
    }

    @Test
    fun selectedFilterChipIsolatesActiveItemsAndResetClearsAllSelections() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Cardiology", count = 10),
            Subject(id = 2L, name = "Neurology", count = 8),
            Subject(id = 3L, name = "Psychiatry", count = 5),
        )

        setContent {
            SubjectFilterBottomSheet(
                resource = Resource.Success(testSubjects),
                selectedIds = setOf(1L),
                excludedIds = setOf(3L),
                onApply = { _, _ -> },
                onRetry = {},
                onDismiss = {},
            )
        }

        // Toggle "Selected (2)" chip -> hides neutral Neurology
        onNodeWithTag("selection_selected_filter_chip").assertIsDisplayed().performClick()
        onNodeWithText("Cardiology").assertIsDisplayed()
        onNodeWithText("Psychiatry").assertIsDisplayed()
        onNodeWithText("Neurology").assertDoesNotExist()

        // Reset restores all items and disables Reset
        onNodeWithTag("selection_reset_button").assertIsEnabled().performClick()
        onNodeWithText("All items (none excluded)").assertIsDisplayed()
        onNodeWithText("Neurology").assertIsDisplayed()
        onNodeWithTag("selection_reset_button").assertIsNotEnabled()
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
        onNodeWithText("Search systems...").assertIsDisplayed()
        onNodeWithText("Cardiovascular").performClick()
        onNodeWithText("Respiratory").performClick()
        onNodeWithText("Respiratory").performClick()

        onNodeWithText("Apply").performClick()
        assertEquals(setOf(10L), appliedIncluded)
        assertEquals(setOf(20L), appliedExcluded)
    }

    @Test
    fun utilityChipsSelectAllClearVisibleAndToggleSelectedOnlyInsideModalSheet() = runComposeUiTest {
        val testSubjects = listOf(
            Subject(id = 1L, name = "Cardiology", count = 10),
            Subject(id = 2L, name = "Neurology", count = 8),
            Subject(id = 3L, name = "Psychiatry", count = 5),
        )
        var appliedIncluded: Set<Long>? = null
        var appliedExcluded: Set<Long>? = null

        setContent {
            ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(412.dp, 800.dp)) {
                SubjectFilterBottomSheet(
                    resource = Resource.Success(testSubjects),
                    selectedIds = setOf(1L),
                    excludedIds = setOf(2L),
                    onApply = { inc, exc ->
                        appliedIncluded = inc
                        appliedExcluded = exc
                    },
                    onRetry = {},
                    onDismiss = {},
                )
            }
        }

        // Toggle "Selected (2)" chip ON -> hides Neurology? Wait: Neurology is excluded, Psychiatry is neutral!
        onNodeWithTag("selection_selected_filter_chip").assertIsDisplayed().performClick()
        onNodeWithText("Cardiology").assertIsDisplayed()
        onNodeWithText("Neurology").assertIsDisplayed()
        onNodeWithText("Psychiatry").assertDoesNotExist()
        onNodeWithTag("selection_clear_visible_chip").assertIsDisplayed().assertIsEnabled()

        // Toggle "Selected (2)" chip OFF -> restores Psychiatry
        onNodeWithTag("selection_selected_filter_chip").performClick()
        onNodeWithText("Psychiatry").assertIsDisplayed()

        // Tap "Select all" -> includes all 3 (clearing exclusion on Neurology) and disables Select all
        onNodeWithTag("selection_select_all_chip").assertIsEnabled().performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()
        onNode(hasText("Neurology") and hasStateDescription("Included")).assertIsDisplayed()
        onNode(hasText("Psychiatry") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithTag("selection_select_all_chip").assertIsNotEnabled()

        // Search to filter to Cardiology + Neurology? No, "ology" matches Cardiology and Neurology (not Psychiatry)
        onNode(hasSetTextAction()).performTextReplacement("ology")
        onNodeWithText("Select visible (2)").assertIsNotEnabled()
        onNodeWithTag("selection_clear_visible_chip").assertIsEnabled().performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Not selected")).assertIsDisplayed()
        onNode(hasText("Neurology") and hasStateDescription("Not selected")).assertIsDisplayed()
        onNodeWithTag("selection_clear_visible_chip").assertIsNotEnabled()
        onNodeWithText("Select visible (2)").assertIsEnabled()

        // Clear search and verify Psychiatry remained Included
        onNodeWithContentDescription("Clear search").performClick()
        onNodeWithText("Selected (1)").assertIsDisplayed()

        // Activate "Selected (1)" then clear visible -> auto-disables Selected chip and shows all items
        onNodeWithTag("selection_selected_filter_chip").performClick()
        onNodeWithTag("selection_clear_visible_chip").performClick()
        onNodeWithTag("selection_selected_filter_chip").assertDoesNotExist()
        onNodeWithText("Cardiology").assertIsDisplayed()
        onNodeWithText("Neurology").assertIsDisplayed()
        onNodeWithText("Psychiatry").assertIsDisplayed()

        onNodeWithText("Apply").performClick()
        assertEquals(emptySet(), appliedIncluded)
        assertEquals(emptySet(), appliedExcluded)
    }
}
