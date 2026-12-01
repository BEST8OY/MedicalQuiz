package com.medqb.app.shared.domain.marks

import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException

sealed interface MarkUpdateResult {
    data class Persisted(val isMarked: Boolean) : MarkUpdateResult
    data class Failed(val fallbackMarked: Boolean) : MarkUpdateResult
}

class ToggleMarkUseCase(
    private val markedQuestionsRepository: MarkedQuestionsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        targetMarked: Boolean,
        previousMarked: Boolean,
    ): MarkUpdateResult {
        if (dbName.isBlank()) return MarkUpdateResult.Failed(previousMarked)
        return try {
            val persisted = markedQuestionsRepository.setMarked(dbName, questionId, targetMarked)
            MarkUpdateResult.Persisted(persisted)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("ToggleMarkUseCase", "Error updating mark for question $questionId", e)
            val fallbackMarked = try {
                markedQuestionsRepository.isMarked(dbName, questionId)
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                previousMarked
            }
            MarkUpdateResult.Failed(fallbackMarked)
        }
    }
}
