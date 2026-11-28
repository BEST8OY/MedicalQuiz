package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.SubmissionMode

class RecordHistoryUseCase(
    private val sessionRepository: QuizSessionRepository,
) {

    fun ensureSessionId(currentSessionId: String, databaseName: String): String {
        if (currentSessionId.isNotBlank()) return currentSessionId
        if (databaseName.isBlank()) return ""
        return sessionRepository.generateSessionId(databaseName)
    }

    fun enqueueUpdate(
        sessionId: String,
        databaseName: String,
        filter: QuestionFilter,
        currentQuestionIndex: Int,
        currentQuestionId: Long?,
        isLoggingEnabled: Boolean,
        submissionMode: SubmissionMode,
        entryName: String,
    ): Boolean {
        if (sessionId.isBlank() || databaseName.isBlank()) return false
        sessionRepository.enqueueHistoryUpdate(
            databaseName = databaseName,
            selectedSubjectIds = filter.selectedSubjectIds,
            excludedSubjectIds = filter.excludedSubjectIds,
            selectedSystemIds = filter.selectedSystemIds,
            excludedSystemIds = filter.excludedSystemIds,
            statusFilter = filter.statusFilter,
            currentQuestionIndex = currentQuestionIndex,
            currentQuestionId = currentQuestionId,
            isLoggingEnabled = isLoggingEnabled,
            submissionMode = submissionMode,
            currentSessionId = sessionId,
            entryName = entryName,
            selectedDifficultyTiers = filter.selectedDifficultyTiers,
        )
        return true
    }
}
