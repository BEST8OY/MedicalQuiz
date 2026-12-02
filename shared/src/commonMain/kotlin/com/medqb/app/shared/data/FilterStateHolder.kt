package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.StatusFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Shared filter state holder scoped to the app graph.
 * Holds active query filter selections as a single atomic [QuestionFilter].
 */
internal class FilterStateHolder : FilterStateRepository {
    private val _filter = MutableStateFlow(QuestionFilter.EMPTY)
    override val filter: StateFlow<QuestionFilter> = _filter.asStateFlow()

    private fun updateFilterInternal(transform: (QuestionFilter) -> QuestionFilter) {
        _filter.update { transform(it).sanitized() }
    }

    override fun updateSubjectIds(ids: Set<Long>) {
        updateFilterInternal { it.copy(selectedSubjectIds = ids, excludedSubjectIds = it.excludedSubjectIds - ids) }
    }

    override fun updateExcludedSubjectIds(ids: Set<Long>) {
        updateFilterInternal { it.copy(excludedSubjectIds = ids, selectedSubjectIds = it.selectedSubjectIds - ids) }
    }

    override fun setSubjects(included: Set<Long>, excluded: Set<Long>) {
        updateFilterInternal { it.copy(selectedSubjectIds = included, excludedSubjectIds = excluded - included) }
    }

    override fun updateSystemIds(ids: Set<Long>) {
        updateFilterInternal { it.copy(selectedSystemIds = ids, excludedSystemIds = it.excludedSystemIds - ids) }
    }

    override fun updateExcludedSystemIds(ids: Set<Long>) {
        updateFilterInternal { it.copy(excludedSystemIds = ids, selectedSystemIds = it.selectedSystemIds - ids) }
    }

    override fun setSystems(included: Set<Long>, excluded: Set<Long>) {
        updateFilterInternal { it.copy(selectedSystemIds = included, excludedSystemIds = excluded - included) }
    }

    override fun setSubjectsAndSystems(
        selectedSubjects: Set<Long>,
        excludedSubjects: Set<Long>,
        selectedSystems: Set<Long>,
        excludedSystems: Set<Long>,
    ) {
        updateFilterInternal {
            it.copy(
                selectedSubjectIds = selectedSubjects,
                excludedSubjectIds = excludedSubjects - selectedSubjects,
                selectedSystemIds = selectedSystems,
                excludedSystemIds = excludedSystems - selectedSystems,
            )
        }
    }

    override fun updateStatusFilter(filter: StatusFilter) {
        updateFilterInternal { it.copy(statusFilter = filter) }
    }

    override fun updateDifficultyTiers(tiers: Set<DifficultyTier>) {
        updateFilterInternal { it.copy(selectedDifficultyTiers = tiers) }
    }

    override fun updateFilter(filter: QuestionFilter) {
        updateFilterInternal { filter }
    }

    override fun reset() {
        updateFilterInternal { QuestionFilter.EMPTY }
    }
}
