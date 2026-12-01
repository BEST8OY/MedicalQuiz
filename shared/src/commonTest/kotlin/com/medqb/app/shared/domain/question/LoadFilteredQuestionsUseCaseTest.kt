package com.medqb.app.shared.domain.question

import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeMarkedQuestionsRepository
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest

class LoadFilteredQuestionsUseCaseTest {

    @Test
    fun invokeLoadsQuestionIdsAndMarkedIdsConcurrently() = runTest {
        val provider = FakeDatabaseProvider("bank").apply {
            questionIdsProvider = { _, _, _, _, _, _ -> listOf(10L, 20L, 30L) }
        }
        val markedRepo = FakeMarkedQuestionsRepository().apply {
            seedMarked("bank", 20L)
        }
        val useCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = FakeQuestionBankRepository("bank", provider),
            markedQuestionsRepository = markedRepo,
        )

        val result = useCase("bank", QuestionFilter.EMPTY)

        assertEquals(listOf(10L, 20L, 30L), result.questionIds)
        assertEquals(setOf(20L), result.markedQuestionIds)
    }

    @Test
    fun markedRepositoryFailureDegradesToEmptySetWithoutFailingQuery() = runTest {
        val markedRepo = FakeMarkedQuestionsRepository().apply { failReads = true }
        val useCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = FakeQuestionBankRepository("bank"),
            markedQuestionsRepository = markedRepo,
        )

        val result = useCase("bank", QuestionFilter.EMPTY)

        assertEquals(listOf(1L, 2L), result.questionIds)
        assertTrue(result.markedQuestionIds.isEmpty())
    }

    @Test
    fun questionBankFailurePropagates() = runTest {
        val bankRepo = FakeQuestionBankRepository("bank").apply { failGetQuestionIds = true }
        val useCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = bankRepo,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )

        assertFailsWith<RuntimeException> {
            useCase("bank", QuestionFilter.EMPTY)
        }
    }

    @Test
    fun cancellationExceptionFromMarksPropagates() = runTest {
        val cancellingMarkedRepo = object : MarkedQuestionsRepository {
            override suspend fun isMarked(dbName: String, questionId: Long) = false
            override suspend fun getMarkedQuestionIds(dbName: String): Set<Long> =
                throw CancellationException("cancelled")
            override fun observeMarkedQuestionIds(dbName: String) = emptyFlow<Set<Long>>()
            override suspend fun setMarked(dbName: String, questionId: Long, marked: Boolean) = false
            override suspend fun toggleMark(dbName: String, questionId: Long) = false
            override suspend fun clearForDatabase(dbName: String) = Unit
        }
        val useCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = FakeQuestionBankRepository("bank"),
            markedQuestionsRepository = cancellingMarkedRepo,
        )

        assertFailsWith<CancellationException> {
            useCase("bank", QuestionFilter.EMPTY)
        }
    }

    @Test
    fun resolveInitialIndexHandlesEmptyStartFromBeginningMatchedIdAndFallbackClamp() {
        val useCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = FakeQuestionBankRepository("bank"),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )

        assertEquals(-1, useCase.resolveInitialIndex(emptyList(), false, 1L, 0))
        assertEquals(0, useCase.resolveInitialIndex(listOf(10L, 20L), true, 20L, 1))
        assertEquals(1, useCase.resolveInitialIndex(listOf(10L, 20L), false, 20L, 0))
        assertEquals(1, useCase.resolveInitialIndex(listOf(10L, 20L), false, 999L, 5))
        assertEquals(0, useCase.resolveInitialIndex(listOf(10L, 20L), false, null, -3))
    }
}
