package com.medqb.app.shared.viewmodel.filter

import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.viewmodel.state.FilterUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns filter query results (subjects, systems, preview counts, difficulty counts,
 * marked counts) and history pane operations.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class FilterResultsController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<FilterUiState>,
    private val activeDatabaseState: ActiveDatabaseState,
    private val filterStateRepository: FilterStateRepository,
    private val questionBankRepository: QuestionBankRepository,
    private val snackbarSink: SnackbarSink,
    private val localContentRepository: LocalContentRepository,
    private val sessionRepository: QuizSessionRepository,
    private val markedQuestionsRepository: MarkedQuestionsRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    private data class PreviewFilterParameters(
        val filter: QuestionFilter,
        val active: ActiveDatabaseInfo?,
        val markedIdsTrigger: Set<Long> = emptySet(),
    )

    private data class DifficultyFilterParameters(
        val active: ActiveDatabaseInfo?,
        val filter: QuestionFilter,
        val markedIdsTrigger: Set<Long> = emptySet(),
    )

    private val _subjectsRetry = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private val _systemsRetry = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    private var restoreHistoryJob: Job? = null
    private val _isRestoringHistory = MutableStateFlow(false)
    val isRestoringHistory: StateFlow<Boolean> = _isRestoringHistory.asStateFlow()

    private val markedQuestionIdsState: StateFlow<Set<Long>> = activeDatabaseState.activeDatabaseInfo
        .map { it?.name.orEmpty() }
        .distinctUntilChanged()
        .flatMapLatest { dbName ->
            if (dbName.isBlank()) flowOf(emptySet())
            else markedQuestionsRepository.observeMarkedQuestionIds(dbName)
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun start() {
        setupMarkedQuestionTracking()
        setupDifficultyTracking()
        setupSubjectsFlow()
        setupSystemsFlow()
        setupPreviewCountFlow()
        setupHistoryEntriesFlow()
    }

    private fun setupMarkedQuestionTracking() {
        markedQuestionIdsState
            .onEach { ids ->
                state.update { it.copy(markedQuestionCount = ids.size) }
            }
            .launchIn(scope)
    }

    private fun setupDifficultyTracking() {
        activeDatabaseState.activeDatabaseInfo
            .map { active -> active?.let { questionBankRepository.isDifficultyAvailable() } }
            .distinctUntilChanged()
            .onEach { isAvail ->
                state.update { it.copy(isDifficultyAvailable = isAvail) }
            }
            .launchIn(scope)

        combine(
            activeDatabaseState.activeDatabaseInfo,
            filterStateRepository.filter,
            markedQuestionIdsState,
        ) { active, filter, markedIds ->
            DifficultyFilterParameters(
                active = active,
                filter = filter.copy(selectedDifficultyTiers = emptySet()),
                markedIdsTrigger = if (QuestionStatus.MARKED in filter.statusFilter.statuses) markedIds else emptySet(),
            )
        }
            .distinctUntilChanged()
            .flatMapLatest { params ->
                flow {
                    if (params.active == null || questionBankRepository.isDifficultyAvailable() != true) {
                        emit(emptyMap())
                    } else {
                        val counts = withContext(ioDispatcher) {
                            try {
                                questionBankRepository.getDifficultyCounts(params.filter)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Logger.e(TAG, "Error fetching difficulty counts", e)
                                emptyMap()
                            }
                        }
                        emit(counts)
                    }
                }
            }
            .onEach { counts ->
                state.update { it.copy(difficultyCounts = counts) }
            }
            .launchIn(scope)
    }

    private fun setupSubjectsFlow() {
        combine(
            activeDatabaseState.activeDatabaseInfo,
            _subjectsRetry.onStart { emit(Unit) },
        ) { active, _ -> active }
            .flatMapLatest { active ->
                flow {
                    if (active == null) {
                        emit(Resource.Success(emptyList()))
                        return@flow
                    }
                    emit(Resource.Loading)
                    try {
                        val subjects = withContext(ioDispatcher) { questionBankRepository.getSubjects() }
                        emit(Resource.Success(subjects))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        val msg = e.message ?: "Unknown error"
                        emit(Resource.Error(msg))
                        snackbarSink.emitSnackbar(SnackbarMessage.Simple("Error fetching subjects: $msg"))
                    }
                }
            }
            .onEach { resource -> state.update { it.copy(subjectsResource = resource) } }
            .launchIn(scope)
    }

    private fun setupSystemsFlow() {
        combine(
            activeDatabaseState.activeDatabaseInfo,
            filterStateRepository.filter.map { it.selectedSubjectIds }.distinctUntilChanged(),
            _systemsRetry.onStart { emit(Unit) },
        ) { active, subjectIds, _ -> active to subjectIds }
            .flatMapLatest { (active, subjectIds) ->
                flow {
                    if (active == null) {
                        emit(Resource.Success(emptyList()))
                        return@flow
                    }
                    emit(Resource.Loading)
                    try {
                        val systems = withContext(ioDispatcher) {
                            questionBankRepository.getSystems(subjectIds.takeIf { it.isNotEmpty() }?.toList())
                        }
                        emit(Resource.Success(systems))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        val msg = e.message ?: "Unknown error"
                        emit(Resource.Error(msg))
                        snackbarSink.emitSnackbar(SnackbarMessage.Simple("Error fetching systems: $msg"))
                    }
                }
            }
            .onEach { resource -> state.update { it.copy(systemsResource = resource) } }
            .launchIn(scope)
    }

    private fun setupPreviewCountFlow() {
        combine(
            filterStateRepository.filter,
            activeDatabaseState.activeDatabaseInfo,
            markedQuestionIdsState,
        ) { filter, active, markedIds ->
            PreviewFilterParameters(
                filter = filter,
                active = active,
                markedIdsTrigger = if (QuestionStatus.MARKED in filter.statusFilter.statuses) markedIds else emptySet(),
            )
        }
            .distinctUntilChanged()
            .flatMapLatest { params ->
                flow {
                    if (params.active == null) {
                        emit(0)
                    } else {
                        val count = withContext(ioDispatcher) {
                            try {
                                questionBankRepository.countQuestionIds(params.filter)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                Logger.e(TAG, "Error computing preview question count", e)
                                0
                            }
                        }
                        emit(count)
                    }
                }
            }
            .onEach { count -> state.update { it.copy(previewQuestionCount = count) } }
            .launchIn(scope)
    }

    private fun setupHistoryEntriesFlow() {
        combine(
            sessionRepository.historyEntries,
            activeDatabaseState.activeDatabaseInfo,
        ) { entries, active ->
            val cleanDbName = active?.name.orEmpty()
            entries.filter { it.databaseName == cleanDbName }
        }
            .distinctUntilChanged()
            .onEach { filtered -> state.update { it.copy(historyEntries = filtered) } }
            .launchIn(scope)
    }

    fun fetchSubjects() {
        _subjectsRetry.tryEmit(Unit)
    }

    fun fetchSystems() {
        _systemsRetry.tryEmit(Unit)
    }

    fun deleteHistoryEntries(entryIds: Set<String>) {
        if (entryIds.isEmpty()) return
        scope.launch {
            try {
                sessionRepository.deleteHistoryEntries(entryIds)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Error deleting history entries", e)
            }
        }
    }

    fun renameHistoryEntry(entryId: String, newName: String) {
        scope.launch {
            try {
                sessionRepository.renameHistoryEntry(entryId = entryId, newName = newName)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Error renaming history entry $entryId", e)
            }
        }
    }

    fun undoHistoryEntries(entries: List<QuizSession>) {
        if (entries.isEmpty()) return
        scope.launch {
            try {
                entries.forEach { sessionRepository.restoreDeletedHistoryEntry(it) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Error undoing history entry deletion", e)
            }
        }
    }

    fun restoreHistoryEntry(
        entry: QuizSession,
        onSuccess: suspend (String) -> Unit,
        onFailure: suspend () -> Unit,
    ) {
        if (restoreHistoryJob?.isActive == true || _isRestoringHistory.value) return
        _isRestoringHistory.value = true
        restoreHistoryJob = scope.launch {
            try {
                val canonicalEntryDb = canonicalizeDbName(entry.databaseName)
                val availableDatabases = localContentRepository.listDatabases()
                val matchingDatabase = availableDatabases.firstOrNull {
                    canonicalizeDbName(it) == canonicalEntryDb
                }
                val restored = if (matchingDatabase != null) {
                    sessionRepository.restoreHistoryEntry(entry.id)
                } else {
                    null
                }
                if (matchingDatabase != null && restored != null) {
                    onSuccess(matchingDatabase)
                } else {
                    onFailure()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Error restoring history entry ${entry.id}", e)
                onFailure()
            } finally {
                _isRestoringHistory.value = false
            }
        }
    }

    fun copyQuestionIdsForHistoryEntries(
        entries: List<QuizSession>,
        onCopied: (String) -> Unit,
    ) {
        scope.launch {
            try {
                val qids = withContext(ioDispatcher) {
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
                onCopied(qids)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Error copying question ids for history entries", e)
                onCopied("")
            }
        }
    }

    private companion object {
        const val TAG = "FilterResultsController"
    }
}
