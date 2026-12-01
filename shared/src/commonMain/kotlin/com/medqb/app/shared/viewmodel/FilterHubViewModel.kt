package com.medqb.app.shared.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.filter.ApplyFiltersUseCase
import com.medqb.app.shared.domain.filter.NormalizeSystemSelectionUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.viewmodel.filter.FilterResultsController
import com.medqb.app.shared.viewmodel.filter.FilterSelectionController
import com.medqb.app.shared.viewmodel.state.FilterPane
import com.medqb.app.shared.viewmodel.state.FilterUiState
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@Inject
class FilterHubViewModel(
    activeDatabaseState: ActiveDatabaseState,
    applyFiltersUseCase: ApplyFiltersUseCase,
    normalizeSystemSelectionUseCase: NormalizeSystemSelectionUseCase,
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingUseCase: UpdateSettingUseCase,
    snackbarSink: SnackbarSink,
    filterStateRepository: FilterStateRepository,
    savedStateHandle: SavedStateHandle,
    historyOperationsGateway: HistoryOperationsGateway,
    sessionRepository: QuizSessionRepository,
    markedQuestionsRepository: MarkedQuestionsRepository,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow(FilterUiState.EMPTY)
    val state: StateFlow<FilterUiState> = _state.asStateFlow()

    private val selectionController = FilterSelectionController(
        scope = viewModelScope,
        state = _state,
        activeDatabaseState = activeDatabaseState,
        filterStateRepository = filterStateRepository,
        savedStateHandle = savedStateHandle,
        applyFiltersUseCase = applyFiltersUseCase,
        normalizeSystemSelectionUseCase = normalizeSystemSelectionUseCase,
        ioDispatcher = ioDispatcher,
    )

    private val resultsController = FilterResultsController(
        scope = viewModelScope,
        state = _state,
        activeDatabaseState = activeDatabaseState,
        filterStateRepository = filterStateRepository,
        applyFiltersUseCase = applyFiltersUseCase,
        snackbarSink = snackbarSink,
        historyOperationsGateway = historyOperationsGateway,
        sessionRepository = sessionRepository,
        markedQuestionsRepository = markedQuestionsRepository,
        ioDispatcher = ioDispatcher,
    )

    val isRestoringHistory: StateFlow<Boolean> = resultsController.isRestoringHistory

    init {
        selectionController.restoreInitialState()
        selectionController.start()
        resultsController.start()
        setupSettingsCollectors()
    }

    private fun setupSettingsCollectors() {
        observeSettingsUseCase.observeAll()
            .map { it.isLoggingEnabled to it.submissionMode }
            .distinctUntilChanged()
            .onEach { (isLoggingEnabled, submissionMode) ->
                _state.update {
                    it.copy(isLoggingEnabled = isLoggingEnabled, submissionMode = submissionMode)
                }
            }
            .launchIn(viewModelScope)
    }

    fun setActivePane(pane: FilterPane) = selectionController.setActivePane(pane)

    fun fetchSubjects() = resultsController.fetchSubjects()

    fun fetchSystems() = resultsController.fetchSystems()

    fun applySelectedSubjects(newSubjectIds: Set<Long>, excludedSubjectIds: Set<Long> = emptySet()) =
        selectionController.applySelectedSubjects(newSubjectIds, excludedSubjectIds)

    fun applySelectedSystems(newSystemIds: Set<Long>, excludedSystemIds: Set<Long> = emptySet()) =
        selectionController.applySelectedSystems(newSystemIds, excludedSystemIds)

    fun setStatusFilter(filter: StatusFilter) = selectionController.setStatusFilter(filter)

    fun setDifficultyFilters(tiers: Set<DifficultyTier>) = selectionController.setDifficultyFilters(tiers)

    fun clearAllFilters() = selectionController.clearAllFilters()

    fun setLoggingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            updateSettingUseCase.setLoggingEnabled(enabled)
        }
    }

    fun setSubmissionMode(mode: SubmissionMode) {
        viewModelScope.launch {
            updateSettingUseCase.setSubmissionMode(mode)
        }
    }

    fun deleteHistoryEntries(entryIds: Set<String>) = resultsController.deleteHistoryEntries(entryIds)

    fun renameHistoryEntry(entryId: String, newName: String) =
        resultsController.renameHistoryEntry(entryId, newName)

    fun undoHistoryEntries(entries: List<QuizSession>) = resultsController.undoHistoryEntries(entries)

    fun restoreHistoryEntry(
        entry: QuizSession,
        onSuccess: suspend (String) -> Unit,
        onFailure: suspend () -> Unit,
    ) = resultsController.restoreHistoryEntry(entry, onSuccess, onFailure)

    fun copyQuestionIdsForHistoryEntries(
        entries: List<QuizSession>,
        onCopied: (String) -> Unit,
    ) = resultsController.copyQuestionIdsForHistoryEntries(entries, onCopied)
}
