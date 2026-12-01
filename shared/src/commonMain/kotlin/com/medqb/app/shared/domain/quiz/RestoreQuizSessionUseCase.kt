package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.QuestionFilter

data class RestoredQuizSession(
    val filter: QuestionFilter,
    val currentQuestionId: Long?,
)

class RestoreQuizSessionUseCase(
    private val sessionRepository: QuizSessionRepository,
) {

    suspend operator fun invoke(sessionId: String): RestoredQuizSession? {
        if (sessionId.isBlank()) return null
        val restoredSession = sessionRepository.restoreHistoryEntry(sessionId) ?: return null
        return RestoredQuizSession(
            filter = QuestionFilter.create(
                selectedSubjectIds = restoredSession.selectedSubjectIds.toSet(),
                excludedSubjectIds = restoredSession.excludedSubjectIds.toSet(),
                selectedSystemIds = restoredSession.selectedSystemIds.toSet(),
                excludedSystemIds = restoredSession.excludedSystemIds.toSet(),
                statusFilter = restoredSession.statusFilter,
                selectedDifficultyTiers = restoredSession.selectedDifficultyTiers,
            ),
            currentQuestionId = restoredSession.currentQuestionId,
        )
    }
}
