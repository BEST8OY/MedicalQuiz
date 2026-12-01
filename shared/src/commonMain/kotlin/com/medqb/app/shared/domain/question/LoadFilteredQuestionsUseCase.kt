package com.medqb.app.shared.domain.question

import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

data class FilteredQuestionsResult(
    val questionIds: List<Long>,
    val markedQuestionIds: Set<Long>,
)

class LoadFilteredQuestionsUseCase(
    private val questionBankRepository: QuestionBankRepository,
    private val markedQuestionsRepository: MarkedQuestionsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        filter: QuestionFilter,
    ): FilteredQuestionsResult = coroutineScope {
        val marksDeferred = async {
            if (dbName.isBlank()) {
                emptySet()
            } else {
                try {
                    markedQuestionsRepository.getMarkedQuestionIds(dbName)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e("LoadFilteredQuestionsUseCase", "Error loading marked question ids", e)
                    emptySet()
                }
            }
        }
        val idsDeferred = async {
            questionBankRepository.getQuestionIds(dbName, filter)
        }
        FilteredQuestionsResult(
            questionIds = idsDeferred.await(),
            markedQuestionIds = marksDeferred.await(),
        )
    }

    fun resolveInitialIndex(
        questionIds: List<Long>,
        startFromBeginning: Boolean,
        currentQuestionId: Long?,
        fallbackIndex: Int,
    ): Int {
        if (questionIds.isEmpty()) return -1
        if (startFromBeginning) return 0
        val matchedIndex = currentQuestionId?.let { targetId ->
            questionIds.indexOf(targetId)
        }?.takeIf { it >= 0 }
        return matchedIndex ?: fallbackIndex.coerceIn(0, questionIds.lastIndex)
    }
}
