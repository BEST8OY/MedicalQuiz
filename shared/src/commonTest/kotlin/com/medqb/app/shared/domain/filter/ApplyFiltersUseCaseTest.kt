package com.medqb.app.shared.domain.filter

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class ApplyFiltersUseCaseTest {

    @Test
    fun previewQuestionCountDelegatesToQuestionBankRepository() = runTest {
        var receivedStatusFilter: StatusFilter? = null
        val provider = FakeDatabaseProvider().apply {
            countQuestionIdsProvider = { subjects, _, _, _, status, _ ->
                receivedStatusFilter = status
                if (subjects?.contains(1L) == true) 42 else 0
            }
        }
        val useCase = ApplyFiltersUseCase(FakeQuestionBankRepository(delegate = provider))

        val expectedFilter = StatusFilter(setOf(QuestionStatus.ANSWERED_INCORRECTLY), StatusScope.LATEST_ATTEMPT)
        val count = useCase.previewQuestionCount(
            selectedSubjectIds = setOf(1L),
            selectedSystemIds = setOf(10L),
            statusFilter = expectedFilter,
            difficultyFilters = setOf(DifficultyTier.DIFFICULT),
        )

        assertEquals(42, count)
        assertEquals(expectedFilter, receivedStatusFilter)
    }

    @Test
    fun previewQuestionCountReturnsZeroWhenNoActiveDb() = runTest {
        val useCase = ApplyFiltersUseCase(FakeQuestionBankRepository(activeDbName = null))
        val count = useCase.previewQuestionCount(
            selectedSubjectIds = setOf(1L),
            selectedSystemIds = emptySet(),
            statusFilter = StatusFilter.ALL,
        )
        assertEquals(0, count)
    }

    @Test
    fun getDifficultyCountsDelegatesToQuestionBankRepository() = runTest {
        val expected: Map<DifficultyTier, Int> = mapOf(DifficultyTier.EASY to 5, DifficultyTier.DIFFICULT to 8)
        val provider = FakeDatabaseProvider().apply {
            difficultyCountsProvider = { _, _, _, _, _ -> expected }
        }
        val useCase = ApplyFiltersUseCase(FakeQuestionBankRepository(delegate = provider))

        val result = useCase.getDifficultyCounts(
            selectedSubjectIds = setOf(1L),
            selectedSystemIds = emptySet(),
            statusFilter = StatusFilter.ALL,
        )

        assertEquals(expected, result)
    }

    @Test
    fun getDifficultyCountsReturnsEmptyMapWhenNoActiveDb() = runTest {
        val useCase = ApplyFiltersUseCase(FakeQuestionBankRepository(activeDbName = null))
        val result = useCase.getDifficultyCounts(
            selectedSubjectIds = setOf(1L),
            selectedSystemIds = emptySet(),
            statusFilter = StatusFilter.ALL,
        )
        assertTrue(result.isEmpty())
    }

    @Test
    fun isDifficultyAvailablePreservesNullWhenNoActiveDb() {
        val inactiveUseCase = ApplyFiltersUseCase(FakeQuestionBankRepository(activeDbName = null))
        assertNull(inactiveUseCase.isDifficultyAvailable())

        val activeProvider = FakeDatabaseProvider().apply { difficultyAvailable = true }
        val activeUseCase = ApplyFiltersUseCase(FakeQuestionBankRepository(delegate = activeProvider))
        assertEquals(true, activeUseCase.isDifficultyAvailable())
    }

    @Test
    fun getSubjectsAndSystemsDelegateToQuestionBankRepository() = runTest {
        val provider = FakeDatabaseProvider().apply {
            seededSubjects = listOf(Subject(1L, "Pathology", 10))
            seededSystems = listOf(System(2L, "Cardio", 4))
        }
        val useCase = ApplyFiltersUseCase(FakeQuestionBankRepository(delegate = provider))

        assertEquals(listOf(Subject(1L, "Pathology", 10)), useCase.getSubjects())
        assertEquals(listOf(System(2L, "Cardio", 4)), useCase.getSystems(setOf(1L)))
    }
}
