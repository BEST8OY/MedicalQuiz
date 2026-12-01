package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.model.canonicalizeDbName
import kotlin.random.Random
import kotlin.time.Clock
import kotlinx.coroutines.flow.StateFlow

/**
 * Quiz session history persistence (upsert/rename/delete/restore) with a reactive
 * [historyEntries] feed.
 */
interface QuizSessionRepository {
    val historyEntries: StateFlow<List<QuizSession>>

    fun generateSessionId(databaseName: String): String {
        val canonicalDbName = canonicalizeDbName(databaseName)
        val now = Clock.System.now().toEpochMilliseconds()
        return "$canonicalDbName-$now-${Random.nextLong().toULong().toString(16)}"
    }

    suspend fun listHistory(): List<QuizSession>

    suspend fun appendToHistory(
        databaseName: String,
        selectedSubjectIds: Set<Long>,
        excludedSubjectIds: Set<Long> = emptySet(),
        selectedSystemIds: Set<Long>,
        excludedSystemIds: Set<Long> = emptySet(),
        statusFilter: StatusFilter,
        currentQuestionIndex: Int,
        currentQuestionId: Long? = null,
        isLoggingEnabled: Boolean = false,
        submissionMode: SubmissionMode = SubmissionMode.INSTANT,
        currentSessionId: String = "",
        entryName: String = "",
        selectedDifficultyTiers: Set<DifficultyTier> = emptySet(),
    ): String

    /**
     * Enqueues a non-blocking, coalesced history write onto the repository's
     * process-scoped actor so rapid navigation or leaving the quiz screen cannot
     * cancel or drop pending updates.
     */
    fun enqueueHistoryUpdate(
        databaseName: String,
        selectedSubjectIds: Set<Long>,
        excludedSubjectIds: Set<Long> = emptySet(),
        selectedSystemIds: Set<Long>,
        excludedSystemIds: Set<Long> = emptySet(),
        statusFilter: StatusFilter,
        currentQuestionIndex: Int,
        currentQuestionId: Long? = null,
        isLoggingEnabled: Boolean = false,
        submissionMode: SubmissionMode = SubmissionMode.INSTANT,
        currentSessionId: String = "",
        entryName: String = "",
        selectedDifficultyTiers: Set<DifficultyTier> = emptySet(),
    )

    suspend fun deleteHistoryEntries(entryIds: Set<String>)

    suspend fun renameHistoryEntry(entryId: String, newName: String)

    suspend fun restoreDeletedHistoryEntry(entry: QuizSession)

    suspend fun restoreHistoryEntry(entryId: String): QuizSession?
}
