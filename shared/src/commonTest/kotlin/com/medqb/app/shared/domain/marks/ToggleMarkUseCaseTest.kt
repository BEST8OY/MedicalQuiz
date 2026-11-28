package com.medqb.app.shared.domain.marks

import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.viewmodel.FakeMarkedQuestionsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest

class ToggleMarkUseCaseTest {

    @Test
    fun blankDbNameFailsWithPreviousMarked() = runTest {
        val repo = FakeMarkedQuestionsRepository()
        val result = ToggleMarkUseCase(repo)("", 1L, targetMarked = true, previousMarked = false)
        assertEquals(MarkUpdateResult.Failed(fallbackMarked = false), result)
    }

    @Test
    fun persistsTargetMarkedState() = runTest {
        val repo = FakeMarkedQuestionsRepository()
        val useCase = ToggleMarkUseCase(repo)

        assertEquals(
            MarkUpdateResult.Persisted(true),
            useCase("bank", 1L, targetMarked = true, previousMarked = false),
        )
        assertEquals(
            MarkUpdateResult.Persisted(false),
            useCase("bank", 1L, targetMarked = false, previousMarked = true),
        )
    }

    @Test
    fun writeFailureFallsBackToLatestStoredStateOrPreviousMarked() = runTest {
        val repoWithReadableState = FakeMarkedQuestionsRepository().apply {
            seedMarked("bank", 1L)
            failWrites = true
        }
        val resultFromRead = ToggleMarkUseCase(repoWithReadableState)(
            dbName = "bank",
            questionId = 1L,
            targetMarked = false,
            previousMarked = false,
        )
        assertEquals(MarkUpdateResult.Failed(fallbackMarked = true), resultFromRead)

        val completelyFailingRepo = FakeMarkedQuestionsRepository().apply {
            failWrites = true
            failReads = true
        }
        val resultFromPrevious = ToggleMarkUseCase(completelyFailingRepo)(
            dbName = "bank",
            questionId = 1L,
            targetMarked = true,
            previousMarked = false,
        )
        assertEquals(MarkUpdateResult.Failed(fallbackMarked = false), resultFromPrevious)
    }

    @Test
    fun cancellationExceptionPropagates() = runTest {
        val cancellingRepo = object : MarkedQuestionsRepository {
            override suspend fun isMarked(dbName: String, questionId: Long) = false
            override suspend fun getMarkedQuestionIds(dbName: String) = emptySet<Long>()
            override fun observeMarkedQuestionIds(dbName: String) = emptyFlow<Set<Long>>()
            override suspend fun setMarked(dbName: String, questionId: Long, marked: Boolean): Boolean =
                throw CancellationException("cancelled")
            override suspend fun toggleMark(dbName: String, questionId: Long) = false
            override suspend fun clearForDatabase(dbName: String) = Unit
        }
        assertFailsWith<CancellationException> {
            ToggleMarkUseCase(cancellingRepo)("bank", 1L, targetMarked = true, previousMarked = false)
        }
    }
}
