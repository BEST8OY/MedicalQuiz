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
import kotlin.test.assertNull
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

        // Header, summary subtitle & trailing Include all button
        val header = onNodeWithText("Select subjects").assertIsDisplayed()
        val subtitle = onNodeWithText("All items (none excluded)").assertIsDisplayed()
        val includeAll = onNodeWithText("Include all").assertIsDisplayed().assertIsEnabled()
        // Search bar
        val search = onNodeWithText("Search subjects").assertIsDisplayed()
        // Help legend
        val help = onNodeWithContentDescription("Tap to cycle: Include, Exclude, Reset").assertIsDisplayed()
        // List items + count metadata
        val aging = onNodeWithText("Aging").assertIsDisplayed()
        onNodeWithText("12 questions").assertIsDisplayed()
        // Sheet actions
        onNodeWithText("Reset").assertIsDisplayed().assertIsNotEnabled()
        val apply = onNodeWithText("Apply").assertIsDisplayed()
        onNodeWithText("Cancel").assertIsDisplayed()

        // Verify vertical ordering and no horizontal/vertical overlap
        val headerBounds = header.getUnclippedBoundsInRoot()
        val subtitleBounds = subtitle.getUnclippedBoundsInRoot()
        val includeAllBounds = includeAll.getUnclippedBoundsInRoot()
        val searchBounds = search.getUnclippedBoundsInRoot()
        val helpBounds = help.getUnclippedBoundsInRoot()
        val agingBounds = aging.getUnclippedBoundsInRoot()
        val applyBounds = apply.getUnclippedBoundsInRoot()

        assertTrue(subtitleBounds.top >= headerBounds.bottom, "Summary subtitle should be below title")
        assertTrue(includeAllBounds.left >= headerBounds.right, "Include all should sit trailing to title")
        assertTrue(searchBounds.top >= subtitleBounds.bottom, "Search should be below header summary")
        assertTrue(searchBounds.top >= includeAllBounds.bottom, "Search should be below Include all button")
        assertTrue(helpBounds.top >= searchBounds.bottom, "Help legend should be below search")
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
        onNodeWithText("1 of 3 matching").assertIsDisplayed()
        onNodeWithText("Neurology").assertDoesNotExist()
        onNodeWithText("Include visible (1)").assertIsDisplayed().assertIsEnabled()

        // Including visible affects only filtered item; pre-existing exclusion on Neurology remains
        onNodeWithText("Include visible (1)").performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithText("Include visible (1)").assertIsNotEnabled()

        // Query with no matches shows empty state and disables Include visible (0)
        onNode(hasSetTextAction()).performTextReplacement("ZZZZ")
        onNodeWithText("No matches found").assertIsDisplayed()
        onNodeWithTag("selection_match_count").assertDoesNotExist()
        onNodeWithText("Include visible (0)").assertIsNotEnabled()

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
    fun includeAllAndResetWorkInsideModalSheet() = runComposeUiTest {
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
                    excludedIds = setOf(3L),
                    onApply = { inc, exc ->
                        appliedIncluded = inc
                        appliedExcluded = exc
                    },
                    onRetry = {},
                    onDismiss = {},
                )
            }
        }

        // Tap "Include all" -> includes all 3 (clearing exclusion on Psychiatry) and disables Include all
        onNodeWithTag("selection_include_all_button").assertIsEnabled().performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()
        onNode(hasText("Neurology") and hasStateDescription("Included")).assertIsDisplayed()
        onNode(hasText("Psychiatry") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithTag("selection_include_all_button").assertIsNotEnabled()

        // Search narrows visible set -> button updates to "Include visible (2)" and stays disabled while both are included
        onNode(hasSetTextAction()).performTextReplacement("ology")
        onNodeWithText("Include visible (2)").assertIsNotEnabled()

        // Tap Cardiology twice (INCLUDED -> EXCLUDED) -> "Include visible (2)" re-enables and restores Cardiology to Included
        onNodeWithText("Cardiology").performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Excluded")).assertIsDisplayed()
        onNodeWithText("Include visible (2)").assertIsEnabled().performClick()
        onNode(hasText("Cardiology") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithText("Include visible (2)").assertIsNotEnabled()

        // Reset clears all selections and re-enables "Include all" after clearing search
        onNodeWithContentDescription("Clear search").performClick()
        onNodeWithTag("selection_reset_button").assertIsEnabled().performClick()
        onNodeWithText("All items (none excluded)").assertIsDisplayed()
        onNodeWithTag("selection_reset_button").assertIsNotEnabled()
        onNodeWithTag("selection_include_all_button").assertIsEnabled()

        onNodeWithText("Apply").performClick()
        assertEquals(emptySet(), appliedIncluded)
        assertEquals(emptySet(), appliedExcluded)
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
        onNodeWithText("Search systems").assertIsDisplayed()
        onNodeWithText("Cardiovascular").performClick()
        onNodeWithText("Respiratory").performClick()
        onNodeWithText("Respiratory").performClick()

        onNodeWithText("Apply").performClick()
        assertEquals(setOf(10L), appliedIncluded)
        assertEquals(setOf(20L), appliedExcluded)
    }

    @Test
    fun splitParentSubtopicParsesValidPairsAndRejectsNonGroupLabels() {
        assertEquals(
            "Endocrine, Diabetes & Metabolism" to "Adrenal disorders",
            splitParentSubtopic("Endocrine, Diabetes & Metabolism (Adrenal disorders)"),
        )
        assertEquals(
            "Cardiovascular" to "Heart Failure (HFrEF)",
            splitParentSubtopic("Cardiovascular (Heart Failure (HFrEF))"),
        )
        assertNull(splitParentSubtopic("Cardiovascular"))
        assertNull(splitParentSubtopic("Foo (a) and (b)"))
        assertNull(splitParentSubtopic("Empty ()"))
        assertNull(splitParentSubtopic("(Leading only)"))
    }

    @Test
    fun groupsSystemsUnderParentSubheadersAndPreservesGroupingDuringSearch() = runComposeUiTest {
        val testSystems = listOf(
            System(id = 1L, name = "Endocrine, Diabetes & Metabolism (Adrenal disorders)", count = 19),
            System(id = 2L, name = "Endocrine, Diabetes & Metabolism (Diabetes mellitus)", count = 42),
            System(id = 3L, name = "Ear, Nose, and Throat (ENT)", count = 11),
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

        // Repeating prefix becomes section subheader; rows display concise subtopics
        val header = onNodeWithText("Endocrine, Diabetes & Metabolism").assertIsDisplayed()
        val adrenal = onNodeWithText("Adrenal disorders").assertIsDisplayed()
        onNodeWithText("Diabetes mellitus").assertIsDisplayed()
        // Singleton acronym is not split into a 1-item section header
        onNodeWithText("Ear, Nose, and Throat (ENT)").assertIsDisplayed()

        assertTrue(
            adrenal.getUnclippedBoundsInRoot().top >= header.getUnclippedBoundsInRoot().bottom,
            "Subtopic row should appear beneath its parent section subheader",
        )

        // Filtering down to 1 match still preserves the parent section header & concise subtopic
        onNode(hasSetTextAction()).performTextReplacement("Adrenal")
        onNodeWithText("Endocrine, Diabetes & Metabolism").assertIsDisplayed()
        onNodeWithText("Adrenal disorders").assertIsDisplayed()
        onNodeWithText("Diabetes mellitus").assertDoesNotExist()
        onNodeWithText("1 of 3 matching").assertIsDisplayed()

        // Selecting grouped subtopic updates stateDescription without rendering redundant trailing badge text
        onNodeWithText("Adrenal disorders").performClick()
        onNode(hasText("Adrenal disorders") and hasStateDescription("Included")).assertIsDisplayed()
        onNodeWithText("Included").assertDoesNotExist()

        onNodeWithText("Apply").performClick()
        assertEquals(setOf(1L), appliedIncluded)
        assertEquals(emptySet(), appliedExcluded)
    }
}
