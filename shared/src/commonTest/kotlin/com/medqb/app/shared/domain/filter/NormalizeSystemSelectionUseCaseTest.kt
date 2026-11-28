package com.medqb.app.shared.domain.filter

import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class NormalizeSystemSelectionUseCaseTest {

    @Test
    fun pruneSystemsForSubjectsPreservesSelectionWhenSubjectsAreEmpty() = runTest {
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository())
        val pruned = useCase.pruneSystemsForSubjects(
            newSubjectIds = emptySet(),
            previouslySelectedSystems = setOf(10L, 20L),
        )
        assertEquals(setOf(10L, 20L), pruned)
    }

    @Test
    fun pruneSystemsForSubjectsRetainsOnlyValidSystemsForSubject() = runTest {
        val provider = FakeDatabaseProvider().apply {
            seededSystems = listOf(
                System(id = 10, name = "Cardio", count = 5),
                System(id = 30, name = "Renal", count = 3),
            )
        }
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(delegate = provider))
        val pruned = useCase.pruneSystemsForSubjects(
            newSubjectIds = setOf(1L),
            previouslySelectedSystems = setOf(10L, 20L, 30L),
        )
        assertEquals(setOf(10L, 30L), pruned)
    }

    @Test
    fun pruneSystemsForSubjectsPrunesBothIncludedAndExcludedSimultaneously() = runTest {
        val provider = FakeDatabaseProvider().apply {
            seededSystems = listOf(
                System(id = 10, name = "Cardio", count = 5),
                System(id = 30, name = "Renal", count = 3),
            )
        }
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(delegate = provider))
        val (selected, excluded) = useCase.pruneSystemsForSubjects(
            newSubjectIds = setOf(1L),
            selectedSystems = setOf(10L, 20L),
            excludedSystems = setOf(30L, 40L),
        )
        assertEquals(setOf(10L), selected)
        assertEquals(setOf(30L), excluded)
    }

    @Test
    fun pruneSystemsWithInactiveDbReturnsEmptySetWhenSubjectsSelected() = runTest {
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(activeDbName = null))
        val pruned = useCase.pruneSystemsForSubjects(
            newSubjectIds = setOf(1L),
            previouslySelectedSystems = setOf(10L),
        )
        assertTrue(pruned.isEmpty())
    }

    @Test
    fun normalizeSelectedSystemsFiltersOutUnavailableSystems() = runTest {
        val provider = FakeDatabaseProvider().apply {
            seededSystems = listOf(System(id = 101, name = "GI", count = 12))
        }
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(delegate = provider))
        val normalized = useCase.normalizeSelectedSystems(
            selectedSubjectIds = setOf(2L),
            newSystemIds = setOf(101L, 102L),
        )
        assertEquals(setOf(101L), normalized)
    }

    @Test
    fun normalizeSelectedSystemsPairOverloadNormalizesBothSelectedAndExcluded() = runTest {
        val provider = FakeDatabaseProvider().apply {
            seededSystems = listOf(
                System(id = 101, name = "GI", count = 12),
                System(id = 103, name = "Renal", count = 8),
            )
        }
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(delegate = provider))
        val (selected, excluded) = useCase.normalizeSelectedSystems(
            selectedSubjectIds = setOf(2L),
            selectedSystems = setOf(101L, 102L),
            excludedSystems = setOf(103L, 104L),
        )
        assertEquals(setOf(101L), selected)
        assertEquals(setOf(103L), excluded)
    }

    @Test
    fun normalizeSelectedSystemsWithInactiveDbReturnsEmptySet() = runTest {
        val useCase = NormalizeSystemSelectionUseCase(FakeQuestionBankRepository(activeDbName = null))
        val normalized = useCase.normalizeSelectedSystems(
            selectedSubjectIds = setOf(2L),
            newSystemIds = setOf(101L),
        )
        assertTrue(normalized.isEmpty())
    }
}
