package com.medqb.app.shared.orchestration

import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.canonicalizeDbName
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppHistoryCoordinator(
    private val sessionRepository: QuizSessionRepository,
    private val localContentRepository: LocalContentRepository,
    private val questionBankRepository: QuestionBankRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : HistoryOperationsGateway {
    override suspend fun restoreHistoryEntry(
        entry: QuizSession,
    ): String? {
        val canonicalEntryDb = canonicalizeDbName(entry.databaseName)
        val availableDatabases = localContentRepository.listDatabases()
        val matchingDatabase = availableDatabases.firstOrNull {
            canonicalizeDbName(it) == canonicalEntryDb
        } ?: return null

        if (sessionRepository.restoreHistoryEntry(entry.id) == null) {
            return null
        }

        return matchingDatabase
    }

    override suspend fun deleteHistoryEntries(entryIds: Set<String>) {
        if (entryIds.isEmpty()) return
        sessionRepository.deleteHistoryEntries(entryIds)
    }

    override suspend fun renameHistoryEntry(entryId: String, newName: String) {
        sessionRepository.renameHistoryEntry(entryId, newName)
    }

    override suspend fun getQuestionIdsForHistoryEntries(
        entries: List<QuizSession>,
    ): String = withContext(ioDispatcher) {
        buildString {
            entries.forEach { entry ->
                if (canonicalizeDbName(entry.databaseName).isBlank()) return@forEach
                val questionIds = questionBankRepository.getQuestionIds(entry.databaseName, entry.filter)
                questionIds.forEach { qid ->
                    appendLine(qid)
                }
            }
        }
    }
}
