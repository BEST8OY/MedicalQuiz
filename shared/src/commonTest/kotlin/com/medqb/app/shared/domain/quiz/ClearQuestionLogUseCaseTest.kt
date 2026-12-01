package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class ClearQuestionLogUseCaseTest {

    @Test
    fun clearsLogWhenBankIsActive() = runTest {
        val bankRepo = FakeQuestionBankRepository("bank")
        val result = ClearQuestionLogUseCase(bankRepo)("bank", 42L)

        assertIs<ClearQuestionLogResult.Cleared>(result)
        assertEquals(listOf(42L), bankRepo.delegate.clearedLogQids)
    }

    @Test
    fun returnsDatabaseUnavailableWhenBankIsInactiveOrMismatched() = runTest {
        val inactiveRepo = FakeQuestionBankRepository(activeDbName = null)
        assertIs<ClearQuestionLogResult.DatabaseUnavailable>(
            ClearQuestionLogUseCase(inactiveRepo)("bank", 42L),
        )

        val mismatchedRepo = FakeQuestionBankRepository(activeDbName = "other")
        assertIs<ClearQuestionLogResult.DatabaseUnavailable>(
            ClearQuestionLogUseCase(mismatchedRepo)("bank", 42L),
        )
    }

    @Test
    fun returnsFailedOnExceptionAndRethrowsCancellation() = runTest {
        val failingRepo = FakeQuestionBankRepository("bank").apply { failClearLog = true }
        assertEquals(
            ClearQuestionLogResult.Failed("clear log boom"),
            ClearQuestionLogUseCase(failingRepo)("bank", 42L),
        )

        val cancellingRepo = object : QuestionBankRepository {
            override fun isDatabaseActive(dbName: String) = true
            override fun isDifficultyAvailable(): Boolean? = null
            override suspend fun getSubjects() = emptyList<Subject>()
            override suspend fun getSystems(subjectIds: List<Long>?) = emptyList<System>()
            override suspend fun countQuestionIds(filter: QuestionFilter) = 0
            override suspend fun getDifficultyCounts(filter: QuestionFilter) = emptyMap<DifficultyTier, Int>()
            override suspend fun getQuestionIds(dbName: String, filter: QuestionFilter) = emptyList<Long>()
            override suspend fun getQuestionWithDetails(dbName: String, questionId: Long, loadPerformance: Boolean): QuestionDetails? = null
            override suspend fun logAnswer(dbName: String, qid: Long, selectedAnswer: Int, corrAnswer: Int, time: Long, sessionId: String) = false
            override suspend fun clearLogForQuestion(dbName: String, questionId: Long): Boolean =
                throw CancellationException("cancelled")
        }
        assertFailsWith<CancellationException> {
            ClearQuestionLogUseCase(cancellingRepo)("bank", 42L)
        }
    }
}
