package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class SubmitAnswerUseCaseTest {

    @Test
    fun skippedWhenLoggingDisabled() = runTest {
        val bankRepo = FakeQuestionBankRepository("bank")
        val useCase = SubmitAnswerUseCase(bankRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            selectedAnswerId = 101,
            correctAnswerId = 101,
            isLoggingEnabled = false,
            elapsedSeconds = 5L,
            sessionId = "s1",
        )

        assertIs<SubmitAnswerResult.SkippedNotLogging>(result)
        assertTrue(bankRepo.delegate.loggedAnswers.isEmpty())
    }

    @Test
    fun returnsMissingAnswerKeyWhenCorrectAnswerIsNull() = runTest {
        val bankRepo = FakeQuestionBankRepository("bank")
        val useCase = SubmitAnswerUseCase(bankRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            selectedAnswerId = 101,
            correctAnswerId = null,
            isLoggingEnabled = true,
            elapsedSeconds = 5L,
            sessionId = "s1",
        )

        assertIs<SubmitAnswerResult.MissingAnswerKey>(result)
        assertTrue(bankRepo.delegate.loggedAnswers.isEmpty())
    }

    @Test
    fun logsCorrectAndIncorrectAnswers() = runTest {
        val bankRepo = FakeQuestionBankRepository("bank")
        val useCase = SubmitAnswerUseCase(bankRepo)

        val correct = useCase("bank", 1L, 101, 101, true, 4L, "s1")
        assertEquals(SubmitAnswerResult.Logged(wasCorrect = true), correct)

        val incorrect = useCase("bank", 1L, 102, 101, true, 6L, "s1")
        assertEquals(SubmitAnswerResult.Logged(wasCorrect = false), incorrect)
        assertEquals(2, bankRepo.delegate.loggedAnswers.size)
    }

    @Test
    fun returnsDatabaseUnavailableWhenBankInactive() = runTest {
        val bankRepo = FakeQuestionBankRepository(activeDbName = null)
        val useCase = SubmitAnswerUseCase(bankRepo)

        val result = useCase("bank", 1L, 101, 101, true, 4L, "s1")

        assertIs<SubmitAnswerResult.DatabaseUnavailable>(result)
    }

    @Test
    fun returnsFailedOnExceptionAndRethrowsCancellation() = runTest {
        val failingProvider = FakeDatabaseProvider("bank").apply { failLogAnswer = true }
        val failingUseCase = SubmitAnswerUseCase(FakeQuestionBankRepository("bank", failingProvider))
        val failed = failingUseCase("bank", 1L, 101, 101, true, 4L, "s1")
        assertEquals(SubmitAnswerResult.Failed("disk boom"), failed)

        val cancellingRepo = object : QuestionBankRepository {
            override fun isDatabaseActive(dbName: String) = true
            override fun isDifficultyAvailable(): Boolean? = null
            override suspend fun getSubjects() = emptyList<Subject>()
            override suspend fun getSystems(subjectIds: List<Long>?) = emptyList<System>()
            override suspend fun countQuestionIds(filter: QuestionFilter) = 0
            override suspend fun getDifficultyCounts(filter: QuestionFilter) = emptyMap<DifficultyTier, Int>()
            override suspend fun getQuestionIds(dbName: String, filter: QuestionFilter) = emptyList<Long>()
            override suspend fun getQuestionWithDetails(dbName: String, questionId: Long, loadPerformance: Boolean): QuestionDetails? = null
            override suspend fun logAnswer(dbName: String, qid: Long, selectedAnswer: Int, corrAnswer: Int, time: Long, sessionId: String): Boolean =
                throw CancellationException("cancelled")
            override suspend fun clearLogForQuestion(dbName: String, questionId: Long) = false
        }
        assertFailsWith<CancellationException> {
            SubmitAnswerUseCase(cancellingRepo)("bank", 1L, 101, 101, true, 4L, "s1")
        }
    }

    @Test
    fun computeUpdatedPerformanceCreatesAndIncrementsStats() {
        val useCase = SubmitAnswerUseCase(FakeQuestionBankRepository("bank"))

        val first = useCase.computeUpdatedPerformance(
            previous = null,
            questionId = 1L,
            correctAnswerId = 101,
            selectedAnswerId = 101,
        )
        assertEquals(QuestionPerformance(1L, true, true, false, 1, 1, 0), first)

        val second = useCase.computeUpdatedPerformance(
            previous = first,
            questionId = 1L,
            correctAnswerId = 101,
            selectedAnswerId = 102,
        )
        assertFalse(second.lastCorrect)
        assertTrue(second.everCorrect)
        assertTrue(second.everIncorrect)
        assertEquals(2, second.attempts)
        assertEquals(1, second.correctCount)
        assertEquals(1, second.incorrectCount)
    }
}
