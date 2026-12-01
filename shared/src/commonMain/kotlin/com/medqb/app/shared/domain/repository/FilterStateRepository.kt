package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.StatusFilter
import kotlinx.coroutines.flow.StateFlow

interface FilterStateRepository {
    val filter: StateFlow<QuestionFilter>
    val selectedSubjectIds: StateFlow<Set<Long>>
    val excludedSubjectIds: StateFlow<Set<Long>>
    val selectedSystemIds: StateFlow<Set<Long>>
    val excludedSystemIds: StateFlow<Set<Long>>
    val statusFilter: StateFlow<StatusFilter>
    val selectedDifficultyTiers: StateFlow<Set<DifficultyTier>>

    fun updateSubjectIds(ids: Set<Long>)
    fun updateExcludedSubjectIds(ids: Set<Long>)
    fun setSubjects(included: Set<Long>, excluded: Set<Long>)
    fun updateSystemIds(ids: Set<Long>)
    fun updateExcludedSystemIds(ids: Set<Long>)
    fun setSystems(included: Set<Long>, excluded: Set<Long>)
    fun setSubjectsAndSystems(
        selectedSubjects: Set<Long>,
        excludedSubjects: Set<Long>,
        selectedSystems: Set<Long>,
        excludedSystems: Set<Long>,
    )
    fun updateStatusFilter(filter: StatusFilter)
    fun updateDifficultyTiers(tiers: Set<DifficultyTier>)
    fun updateFilter(filter: QuestionFilter)
    fun reset()
}
