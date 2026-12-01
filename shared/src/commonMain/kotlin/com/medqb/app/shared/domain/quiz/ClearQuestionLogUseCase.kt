package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuestionBankRepository
import kotlinx.coroutines.CancellationException

sealed interface ClearQuestionLogResult {
    data object Cleared : ClearQuestionLogResult
    data object DatabaseUnavailable : ClearQuestionLogResult
    data class Failed(val message: String?) : ClearQuestionLogResult
}

class ClearQuestionLogUseCase(
    private val questionBankRepository: QuestionBankRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
    ): ClearQuestionLogResult {
        return try {
            val cleared = questionBankRepository.clearLogForQuestion(
                dbName = dbName,
                questionId = questionId,
            )
            if (cleared) ClearQuestionLogResult.Cleared else ClearQuestionLogResult.DatabaseUnavailable
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ClearQuestionLogResult.Failed(e.message)
        }
    }
}
