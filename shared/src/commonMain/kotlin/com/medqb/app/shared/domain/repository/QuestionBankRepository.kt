package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System

/**
 * Read/write gateway to the currently active question-bank database.
 *
 * Methods without an explicit `dbName` operate on whichever bank is currently active
 * (returning empty/zero/null fallbacks when none is open). Methods taking `dbName`
 * verify that the active bank still matches `dbName` to prevent stale-switch writes
 * or cross-bank reads.
 */
interface QuestionBankRepository {
    fun isDatabaseActive(dbName: String): Boolean
    fun isDifficultyAvailable(): Boolean?
    suspend fun getSubjects(): List<Subject>
    suspend fun getSystems(subjectIds: List<Long>? = null): List<System>
    suspend fun countQuestionIds(filter: QuestionFilter): Int
    suspend fun getDifficultyCounts(filter: QuestionFilter): Map<DifficultyTier, Int>
    suspend fun getQuestionIds(dbName: String, filter: QuestionFilter): List<Long>
    suspend fun getQuestionWithDetails(
        dbName: String,
        questionId: Long,
        loadPerformance: Boolean,
    ): QuestionDetails?

    suspend fun logAnswer(
        dbName: String,
        qid: Long,
        selectedAnswer: Int,
        corrAnswer: Int,
        time: Long,
        sessionId: String,
    ): Boolean

    suspend fun clearLogForQuestion(dbName: String, questionId: Long): Boolean
}
