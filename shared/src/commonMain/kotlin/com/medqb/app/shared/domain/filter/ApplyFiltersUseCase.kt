package com.medqb.app.shared.domain.filter

import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System

class ApplyFiltersUseCase(
    private val questionBankRepository: QuestionBankRepository,
) {

    suspend fun previewQuestionCount(filter: QuestionFilter): Int =
        questionBankRepository.countQuestionIds(filter)

    suspend fun previewQuestionCount(
        selectedSubjectIds: Set<Long>,
        excludedSubjectIds: Set<Long> = emptySet(),
        selectedSystemIds: Set<Long>,
        excludedSystemIds: Set<Long> = emptySet(),
        statusFilter: StatusFilter,
        difficultyFilters: Set<DifficultyTier> = emptySet(),
    ): Int = previewQuestionCount(
        QuestionFilter.create(
            selectedSubjectIds = selectedSubjectIds,
            excludedSubjectIds = excludedSubjectIds,
            selectedSystemIds = selectedSystemIds,
            excludedSystemIds = excludedSystemIds,
            statusFilter = statusFilter,
            selectedDifficultyTiers = difficultyFilters,
        ),
    )

    suspend fun getDifficultyCounts(filter: QuestionFilter): Map<DifficultyTier, Int> =
        questionBankRepository.getDifficultyCounts(filter)

    suspend fun getDifficultyCounts(
        selectedSubjectIds: Set<Long>,
        excludedSubjectIds: Set<Long> = emptySet(),
        selectedSystemIds: Set<Long>,
        excludedSystemIds: Set<Long> = emptySet(),
        statusFilter: StatusFilter,
    ): Map<DifficultyTier, Int> = getDifficultyCounts(
        QuestionFilter.create(
            selectedSubjectIds = selectedSubjectIds,
            excludedSubjectIds = excludedSubjectIds,
            selectedSystemIds = selectedSystemIds,
            excludedSystemIds = excludedSystemIds,
            statusFilter = statusFilter,
        ),
    )

    fun isDifficultyAvailable(): Boolean? =
        questionBankRepository.isDifficultyAvailable()

    suspend fun getSubjects(): List<Subject> =
        questionBankRepository.getSubjects()

    suspend fun getSystems(subjectIds: Set<Long>): List<System> =
        questionBankRepository.getSystems(subjectIds.takeIf { it.isNotEmpty() }?.toList())
}
