package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.QuestionPerformance
import kotlinx.coroutines.CancellationException

sealed interface SubmitAnswerResult {
    data object SkippedNotLogging : SubmitAnswerResult
    data object MissingAnswerKey : SubmitAnswerResult
    data class Logged(val wasCorrect: Boolean) : SubmitAnswerResult
    data object DatabaseUnavailable : SubmitAnswerResult
    data class Failed(val message: String?) : SubmitAnswerResult
}

class SubmitAnswerUseCase(
    private val questionBankRepository: QuestionBankRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        selectedAnswerId: Int,
        correctAnswerId: Int?,
        isLoggingEnabled: Boolean,
        elapsedSeconds: Long,
        sessionId: String,
    ): SubmitAnswerResult {
        if (!isLoggingEnabled) return SubmitAnswerResult.SkippedNotLogging

        // A question whose answer key can't be derived (malformed bank row)
        // must not reach the log: a sentinel would grade the attempt permanently
        // incorrect in every stat query.
        if (correctAnswerId == null) return SubmitAnswerResult.MissingAnswerKey

        return try {
            val logged = questionBankRepository.logAnswer(
                dbName = dbName,
                qid = questionId,
                selectedAnswer = selectedAnswerId,
                corrAnswer = correctAnswerId,
                time = elapsedSeconds,
                sessionId = sessionId,
            )
            if (logged) {
                SubmitAnswerResult.Logged(wasCorrect = correctAnswerId == selectedAnswerId)
            } else {
                SubmitAnswerResult.DatabaseUnavailable
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SubmitAnswerResult.Failed(e.message)
        }
    }

    fun computeUpdatedPerformance(
        previous: QuestionPerformance?,
        questionId: Long,
        correctAnswerId: Int,
        selectedAnswerId: Int,
    ): QuestionPerformance {
        val wasCorrect = correctAnswerId == selectedAnswerId
        return if (previous != null) {
            previous.copy(
                lastCorrect = wasCorrect,
                everCorrect = previous.everCorrect || wasCorrect,
                everIncorrect = previous.everIncorrect || !wasCorrect,
                attempts = previous.attempts + 1,
                correctCount = previous.correctCount + (if (wasCorrect) 1 else 0),
                incorrectCount = previous.incorrectCount + (if (!wasCorrect) 1 else 0),
            )
        } else {
            QuestionPerformance(
                qid = questionId,
                lastCorrect = wasCorrect,
                everCorrect = wasCorrect,
                everIncorrect = !wasCorrect,
                attempts = 1,
                correctCount = if (wasCorrect) 1 else 0,
                incorrectCount = if (!wasCorrect) 1 else 0,
            )
        }
    }
}
