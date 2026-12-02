package com.medqb.app.shared.data

import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.model.canonicalizeDbName

internal class QuestionBankRepositoryImpl(
    private val activeDatabaseHolder: ActiveDatabaseHolder,
) : QuestionBankRepository {

    private fun providerFor(dbName: String): DatabaseProvider? {
        val active = activeDatabaseHolder.activeDatabase.value ?: return null
        if (dbName.isNotEmpty() && canonicalizeDbName(active.name) != canonicalizeDbName(dbName)) {
            return null
        }
        return active.provider
    }

    private fun Set<Long>.toIdListOrNull(): List<Long>? =
        takeIf { it.isNotEmpty() }?.toList()

    override fun isDatabaseActive(dbName: String): Boolean = providerFor(dbName) != null

    override fun isDifficultyAvailable(): Boolean? =
        activeDatabaseHolder.activeDatabase.value?.provider?.isDifficultyAvailable()

    override suspend fun getSubjects(): List<Subject> =
        activeDatabaseHolder.activeDatabase.value?.provider?.getSubjects() ?: emptyList()

    override suspend fun getSystems(subjectIds: List<Long>?): List<System> =
        activeDatabaseHolder.activeDatabase.value?.provider?.getSystems(subjectIds) ?: emptyList()

    override suspend fun countQuestionIds(filter: QuestionFilter): Int {
        val provider = activeDatabaseHolder.activeDatabase.value?.provider ?: return 0
        return provider.countQuestionIds(
            subjectIds = filter.selectedSubjectIds.toIdListOrNull(),
            excludedSubjectIds = filter.excludedSubjectIds.toIdListOrNull(),
            systemIds = filter.selectedSystemIds.toIdListOrNull(),
            excludedSystemIds = filter.excludedSystemIds.toIdListOrNull(),
            statusFilter = filter.statusFilter,
            difficultyFilters = filter.selectedDifficultyTiers,
        )
    }

    override suspend fun getDifficultyCounts(filter: QuestionFilter): Map<DifficultyTier, Int> {
        val provider = activeDatabaseHolder.activeDatabase.value?.provider ?: return emptyMap()
        return provider.getDifficultyCounts(
            subjectIds = filter.selectedSubjectIds.toIdListOrNull(),
            excludedSubjectIds = filter.excludedSubjectIds.toIdListOrNull(),
            systemIds = filter.selectedSystemIds.toIdListOrNull(),
            excludedSystemIds = filter.excludedSystemIds.toIdListOrNull(),
            statusFilter = filter.statusFilter,
        )
    }

    override suspend fun getQuestionIds(dbName: String, filter: QuestionFilter): List<Long> {
        val provider = providerFor(dbName) ?: return emptyList()
        return provider.getQuestionIds(
            subjectIds = filter.selectedSubjectIds.toList(),
            excludedSubjectIds = filter.excludedSubjectIds.toList(),
            systemIds = filter.selectedSystemIds.toList(),
            excludedSystemIds = filter.excludedSystemIds.toList(),
            statusFilter = filter.statusFilter,
            difficultyFilters = filter.selectedDifficultyTiers,
        )
    }

    override suspend fun getQuestionWithDetails(
        dbName: String,
        questionId: Long,
        loadPerformance: Boolean,
    ): QuestionDetails? {
        val provider = providerFor(dbName) ?: return null
        return provider.getQuestionWithDetails(
            questionId = questionId,
            loadPerformance = loadPerformance,
        )
    }

    override suspend fun logAnswer(
        dbName: String,
        qid: Long,
        selectedAnswer: Int,
        corrAnswer: Int,
        time: Long,
        sessionId: String,
    ): Boolean {
        val provider = providerFor(dbName) ?: return false
        provider.logAnswer(
            qid = qid,
            selectedAnswer = selectedAnswer,
            corrAnswer = corrAnswer,
            time = time,
            sessionId = sessionId,
        )
        return true
    }

    override suspend fun clearLogForQuestion(dbName: String, questionId: Long): Boolean {
        val provider = providerFor(dbName) ?: return false
        provider.clearLogForQuestion(questionId)
        return true
    }
}
