package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.QuizSession

interface HistoryOperationsGateway {
    suspend fun deleteHistoryEntries(entryIds: Set<String>)
    suspend fun renameHistoryEntry(entryId: String, newName: String)
    suspend fun restoreHistoryEntry(entry: QuizSession): String?
    suspend fun getQuestionIdsForHistoryEntries(entries: List<QuizSession>): String
}
