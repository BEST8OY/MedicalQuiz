package com.medqb.app.shared.viewmodel.filter

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.domain.filter.NormalizeSystemSelectionUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.viewmodel.state.FilterPane
import com.medqb.app.shared.viewmodel.state.FilterUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns filter selection state, SavedStateHandle restoration/persistence,
 * active pane switching, and subject/system normalization mutations.
 */
internal class FilterSelectionController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<FilterUiState>,
    private val activeDatabaseState: ActiveDatabaseState,
    private val filterStateRepository: FilterStateRepository,
    private val savedStateHandle: SavedStateHandle,
    private val questionBankRepository: QuestionBankRepository,
    private val normalizeSystemSelectionUseCase: NormalizeSystemSelectionUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    internal companion object {
        const val KEY_DATABASE_NAME = "database_name"
        const val KEY_SELECTED_SUBJECT_IDS = "selected_subject_ids"
        const val KEY_EXCLUDED_SUBJECT_IDS = "excluded_subject_ids"
        const val KEY_SELECTED_SYSTEM_IDS = "selected_system_ids"
        const val KEY_EXCLUDED_SYSTEM_IDS = "excluded_system_ids"
        const val KEY_STATUS_FILTER = "status_filter"
        const val KEY_SELECTED_DIFFICULTY_TIERS = "selected_difficulty_tiers"
        const val KEY_ACTIVE_PANE = "activePane"
    }

    private var lastKnownDbName: String? = null
    private var applySubjectsJob: Job? = null
    private var applySystemsJob: Job? = null

    /**
     * Restores database name, synchronous difficulty availability seed, active pane,
     * and saved filters. Must run before collectors start.
     */
    fun restoreInitialState() {
        val restoredDbName = savedStateHandle.get<String>(KEY_DATABASE_NAME).orEmpty()
        if (restoredDbName.isNotEmpty()) {
            lastKnownDbName = restoredDbName
            state.update { it.copy(databaseName = restoredDbName) }
        }

        // Seed difficulty availability synchronously if the matching database is already open so
        // frame 0 doesn't render pending/unavailable state before collectors run.
        activeDatabaseState.activeDatabaseInfo.value?.let { active ->
            if (restoredDbName.isEmpty() || restoredDbName == active.name) {
                state.update {
                    it.copy(
                        databaseName = active.name,
                        isDifficultyAvailable = questionBankRepository.isDifficultyAvailable(),
                    )
                }
            }
        }

        val restoredPaneStr = savedStateHandle.get<String>(KEY_ACTIVE_PANE).orEmpty()
        if (restoredPaneStr.isNotEmpty()) {
            runCatching { FilterPane.valueOf(restoredPaneStr) }.getOrNull()?.let { pane ->
                state.update { it.copy(activePane = pane) }
            }
        }

        restoreSavedFilters()
    }

    fun start() {
        setupDatabaseNameTracking()
        setupFilterSelectionSync()
        setupFilterPersistence()
    }

    private fun restoreSavedFilters() {
        val subjectIds = savedStateHandle.get<List<Long>>(KEY_SELECTED_SUBJECT_IDS)?.toSet() ?: emptySet()
        val excludedSubjectIds = savedStateHandle.get<List<Long>>(KEY_EXCLUDED_SUBJECT_IDS)?.toSet() ?: emptySet()
        val systemIds = savedStateHandle.get<List<Long>>(KEY_SELECTED_SYSTEM_IDS)?.toSet() ?: emptySet()
        val excludedSystemIds = savedStateHandle.get<List<Long>>(KEY_EXCLUDED_SYSTEM_IDS)?.toSet() ?: emptySet()
        val statusFilter = savedStateHandle.get<String>(KEY_STATUS_FILTER)?.let { StatusFilter.deserialize(it) }
            ?: StatusFilter.ALL
        val difficultyTiers = savedStateHandle.get<List<String>>(KEY_SELECTED_DIFFICULTY_TIERS)
            ?.mapNotNull { name -> runCatching { DifficultyTier.valueOf(name) }.getOrNull() }
            ?.toSet()
            ?: emptySet()

        val restoredFilter = QuestionFilter.create(
            selectedSubjectIds = subjectIds,
            excludedSubjectIds = excludedSubjectIds,
            selectedSystemIds = systemIds,
            excludedSystemIds = excludedSystemIds,
            statusFilter = statusFilter,
            selectedDifficultyTiers = difficultyTiers,
        )
        if (!restoredFilter.isDefault) {
            filterStateRepository.updateFilter(restoredFilter)
        }
    }

    private fun setupDatabaseNameTracking() {
        var hasObservedActiveDb = activeDatabaseState.activeDatabaseInfo.value != null
        activeDatabaseState.activeDatabaseInfo
            .map { it?.name.orEmpty() }
            .onEach { dbName ->
                if (dbName.isNotEmpty()) {
                    hasObservedActiveDb = true
                    val previous = lastKnownDbName
                    val dbChanged = previous != null && previous != dbName
                    lastKnownDbName = dbName
                    state.update { it.copy(databaseName = dbName) }
                    savedStateHandle[KEY_DATABASE_NAME] = dbName
                    if (dbChanged) {
                        filterStateRepository.reset()
                    }
                } else if (hasObservedActiveDb) {
                    state.update { it.copy(databaseName = "") }
                    savedStateHandle[KEY_DATABASE_NAME] = ""
                }
            }
            .launchIn(scope)

        activeDatabaseState.openFailure
            .onEach { failure ->
                if (failure != null && activeDatabaseState.activeDatabaseInfo.value == null) {
                    state.update { it.copy(databaseName = "") }
                    savedStateHandle[KEY_DATABASE_NAME] = ""
                }
            }
            .launchIn(scope)
    }

    private fun setupFilterSelectionSync() {
        filterStateRepository.filter
            .onEach { filter ->
                state.update {
                    it.copy(
                        selectedSubjectIds = filter.selectedSubjectIds,
                        excludedSubjectIds = filter.excludedSubjectIds,
                        selectedSystemIds = filter.selectedSystemIds,
                        excludedSystemIds = filter.excludedSystemIds,
                        statusFilter = filter.statusFilter,
                        selectedDifficultyTiers = filter.selectedDifficultyTiers,
                    )
                }
            }
            .launchIn(scope)
    }

    private fun setupFilterPersistence() {
        filterStateRepository.filter
            .onEach { filter ->
                savedStateHandle[KEY_SELECTED_SUBJECT_IDS] = filter.selectedSubjectIds.toList()
                savedStateHandle[KEY_EXCLUDED_SUBJECT_IDS] = filter.excludedSubjectIds.toList()
                savedStateHandle[KEY_SELECTED_SYSTEM_IDS] = filter.selectedSystemIds.toList()
                savedStateHandle[KEY_EXCLUDED_SYSTEM_IDS] = filter.excludedSystemIds.toList()
                savedStateHandle[KEY_STATUS_FILTER] = filter.statusFilter.serialize()
                savedStateHandle[KEY_SELECTED_DIFFICULTY_TIERS] = filter.selectedDifficultyTiers.map { it.name }
            }
            .launchIn(scope)
    }

    fun setActivePane(pane: FilterPane) {
        state.update { it.copy(activePane = pane) }
        savedStateHandle[KEY_ACTIVE_PANE] = pane.name
    }

    fun applySelectedSubjects(newSubjectIds: Set<Long>, excludedSubjectIds: Set<Long> = emptySet()) {
        applySubjectsJob?.cancel()
        applySystemsJob?.cancel()
        applySubjectsJob = scope.launch {
            try {
                val currentFilter = filterStateRepository.filter.value
                val (prunedSelectedSystems, prunedExcludedSystems) = withContext(ioDispatcher) {
                    normalizeSystemSelectionUseCase.pruneSystemsForSubjects(
                        newSubjectIds = newSubjectIds,
                        selectedSystems = currentFilter.selectedSystemIds,
                        excludedSystems = currentFilter.excludedSystemIds,
                    )
                }
                filterStateRepository.setSubjectsAndSystems(
                    selectedSubjects = newSubjectIds,
                    excludedSubjects = excludedSubjectIds,
                    selectedSystems = prunedSelectedSystems,
                    excludedSystems = prunedExcludedSystems,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("FilterSelectionController", "Error applying selected subjects", e)
            }
        }
    }

    fun applySelectedSystems(newSystemIds: Set<Long>, excludedSystemIds: Set<Long> = emptySet()) {
        applySystemsJob?.cancel()
        applySystemsJob = scope.launch {
            try {
                val selectedSubjectIds = filterStateRepository.filter.value.selectedSubjectIds
                val (normalizedSelection, normalizedExcluded) = withContext(ioDispatcher) {
                    normalizeSystemSelectionUseCase.normalizeSelectedSystems(
                        selectedSubjectIds = selectedSubjectIds,
                        selectedSystems = newSystemIds,
                        excludedSystems = excludedSystemIds,
                    )
                }
                filterStateRepository.setSystems(normalizedSelection, normalizedExcluded)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("FilterSelectionController", "Error applying selected systems", e)
            }
        }
    }

    fun setStatusFilter(filter: StatusFilter) {
        filterStateRepository.updateStatusFilter(filter)
    }

    fun setDifficultyFilters(tiers: Set<DifficultyTier>) {
        filterStateRepository.updateDifficultyTiers(tiers)
    }

    fun clearAllFilters() {
        filterStateRepository.reset()
    }
}
