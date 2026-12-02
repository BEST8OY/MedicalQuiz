package com.medqb.app.shared.data.database

import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System

/**
 * A single question-bank database.
 *
 * Implementations own their database name — callers never pass one, so the
 * connection and its identity can never disagree (e.g. across a db switch).
 */
internal interface DatabaseProvider {
    suspend fun closeDatabase()

    suspend fun getQuestionIds(
        subjectIds: List<Long>? = null,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>? = null,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter = StatusFilter.ALL,
        difficultyFilters: Set<DifficultyTier> = emptySet(),
    ): List<Long>

    suspend fun getQuestionById(id: Long): Question?
    suspend fun getAnswersForQuestion(questionId: Long): List<Answer>
    suspend fun getQuestionWithDetails(
        questionId: Long,
        loadPerformance: Boolean,
    ): QuestionDetails
    suspend fun countQuestionIds(
        subjectIds: List<Long>?,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>?,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter,
        difficultyFilters: Set<DifficultyTier> = emptySet(),
    ): Int

    fun isDifficultyAvailable(): Boolean = false
    suspend fun getDifficultyCounts(
        subjectIds: List<Long>? = null,
        excludedSubjectIds: List<Long>? = null,
        systemIds: List<Long>? = null,
        excludedSystemIds: List<Long>? = null,
        statusFilter: StatusFilter = StatusFilter.ALL,
    ): Map<DifficultyTier, Int> = emptyMap()

    suspend fun getSubjects(): List<Subject>
    suspend fun getSystems(subjectIds: List<Long>? = null): List<System>

    suspend fun logAnswer(
        qid: Long,
        selectedAnswer: Int,
        corrAnswer: Int,
        time: Long,
        sessionId: String
    )

    suspend fun clearLogForQuestion(qid: Long)
    suspend fun getQuestionPerformance(qid: Long): QuestionPerformance?
}
