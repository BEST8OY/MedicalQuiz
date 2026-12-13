package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.question.LoadFilteredQuestionsUseCase
import com.medqb.app.shared.domain.question.LoadQuestionUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.AppSettings
import com.medqb.app.shared.model.DatabaseOpenFailure
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns active database lifecycle handling, filtered question-id loading,
 * question navigation, retry handling, and elapsed display timing.
 */
internal class QuizSessionController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<QuizUiState>,
    private val activeDatabaseState: ActiveDatabaseState,
    private val filterStateRepository: FilterStateRepository,
    private val historyWriter: QuizHistoryWriter,
    private val loadQuestionUseCase: LoadQuestionUseCase,
    private val loadFilteredQuestionsUseCase: LoadFilteredQuestionsUseCase,
    private val sessionRepository: QuizSessionRepository,
    private val settingsRepository: SettingsRepository,
    private val ioDispatcher: CoroutineDispatcher,
    private val timeSource: TimeSource,
    private val emitSnackbar: (String) -> Unit,
) {
    private var filteredIdsJob: Job? = null
    private var loadQuestionJob: Job? = null
    private var loadedForActiveDb: ActiveDatabaseInfo? = null
    // Canonical name of the last database loaded by this ViewModel instance.
    // Preserved across `active == null` gaps so bankA -> null -> bankB resets the session.
    private var lastLoadedDbName: String? = null
    private var questionDisplayedMark: TimeMark? = null

    fun currentElapsedSeconds(): Long =
        (questionDisplayedMark?.elapsedNow()?.inWholeSeconds ?: 0L).coerceAtLeast(0L)

    fun onOpenFailure(failure: DatabaseOpenFailure?) {
        if (failure == null || loadedForActiveDb != null) return
        val expected = historyWriter.expectedDatabaseName
        if (expected == null || failure.dbName == expected) {
            state.update {
                it.copy(
                    isLoading = false,
                    errorMessage = failure.message,
                )
            }
        }
    }

    fun onActiveDatabaseChanged(active: ActiveDatabaseInfo?) {
        if (active == null) {
            if (loadedForActiveDb != null) {
                loadQuestionJob?.cancel()
                loadQuestionJob = null
                filteredIdsJob?.cancel()
                filteredIdsJob = null
                loadedForActiveDb = null
                questionDisplayedMark = null
                state.update {
                    it.copy(
                        databaseName = "",
                        questionIds = emptyList(),
                        currentQuestionIndex = -1,
                        currentQuestion = null,
                        currentAnswers = emptyList(),
                        selectedAnswerId = null,
                        correctAnswerId = null,
                        questionHighlights = emptyList(),
                        explanationHighlights = emptyList(),
                        currentPerformance = null,
                        answerSubmitted = false,
                        isLoading = false,
                        isCurrentQuestionMarked = false,
                        markedQuestionIds = emptySet(),
                    )
                }
            }
            return
        }

        val canonicalDbName = canonicalizeDbName(active.name)
        val expected = historyWriter.expectedDatabaseName
        if (lastLoadedDbName == null && !expected.isNullOrBlank() && canonicalDbName != expected) {
            // Waiting for the target database of a restored/process-recreated session to finish opening.
            return
        }
        if (active == loadedForActiveDb) {
            return
        }

        val isDifferentDatabase = lastLoadedDbName != null && lastLoadedDbName != canonicalDbName

        loadQuestionJob?.cancel()
        loadQuestionJob = null
        loadedForActiveDb = active
        lastLoadedDbName = canonicalDbName
        historyWriter.expectedDatabaseName = null
        historyWriter.saveDatabaseName(canonicalDbName)

        val settingsSnapshot = currentSettingsSnapshot()
        if (isDifferentDatabase) {
            historyWriter.resetForDifferentDatabase(settingsSnapshot)
        }

        state.update {
            it.copy(
                databaseName = canonicalDbName,
                entryName = if (isDifferentDatabase) "" else it.entryName,
                isLoggingEnabled = if (isDifferentDatabase) settingsSnapshot.isLoggingEnabled else it.isLoggingEnabled,
                sessionMode = if (isDifferentDatabase) settingsSnapshot.sessionMode else it.sessionMode,
                questionIds = emptyList(),
                isCurrentQuestionMarked = false,
                markedQuestionIds = emptySet(),
                doctorAvatarSeed = if (isDifferentDatabase) 0L else it.doctorAvatarSeed,
            )
        }

        // First load / same-DB reopen resumes the saved position;
        // switching to a different QBank starts a fresh session at index 0.
        loadFilteredQuestionIds(
            active = active,
            startFromBeginning = isDifferentDatabase,
        )
    }

    fun loadFilteredQuestionIds(
        active: ActiveDatabaseInfo,
        startFromBeginning: Boolean = false,
    ) {
        loadQuestionJob?.cancel()
        loadQuestionJob = null
        filteredIdsJob?.cancel()
        filteredIdsJob = scope.launch {
            state.update { it.copy(isLoading = true, errorMessage = null) }
            val canonicalDbName = canonicalizeDbName(active.name)
            try {
                if (!startFromBeginning && historyWriter.sessionId.isNotBlank() && !historyWriter.isFilterInitialized) {
                    val restoredSession = withContext(ioDispatcher) {
                        sessionRepository.restoreHistoryEntry(historyWriter.sessionId)
                    }
                    if (activeDatabaseState.activeDatabaseInfo.value != active) {
                        return@launch
                    }
                    if (restoredSession != null) {
                        val restoredFilter = QuestionFilter.create(
                            selectedSubjectIds = restoredSession.selectedSubjectIds.toSet(),
                            excludedSubjectIds = restoredSession.excludedSubjectIds.toSet(),
                            selectedSystemIds = restoredSession.selectedSystemIds.toSet(),
                            excludedSystemIds = restoredSession.excludedSystemIds.toSet(),
                            statusFilter = restoredSession.statusFilter,
                            selectedDifficultyTiers = restoredSession.selectedDifficultyTiers,
                        )
                        historyWriter.saveFilter(restoredFilter)
                        if (historyWriter.currentQuestionId == null && restoredSession.currentQuestionId != null) {
                            historyWriter.saveCurrentQuestionId(restoredSession.currentQuestionId)
                        }
                    } else {
                        historyWriter.saveFilter(filterStateRepository.filter.value)
                    }
                }

                val filterSnapshot = historyWriter.sessionFilter
                val currentState = state.value
                val (ids, markedIds) = withContext(ioDispatcher) {
                    loadFilteredQuestionsUseCase(canonicalDbName, filterSnapshot)
                }

                if (activeDatabaseState.activeDatabaseInfo.value != active) {
                    return@launch
                }

                if (ids.isEmpty()) {
                    questionDisplayedMark = null
                    state.update {
                        it.copy(
                            questionIds = emptyList(),
                            currentQuestionIndex = -1,
                            currentQuestion = null,
                            currentAnswers = emptyList(),
                            selectedAnswerId = null,
                            correctAnswerId = null,
                            questionHighlights = emptyList(),
                            explanationHighlights = emptyList(),
                            currentPerformance = null,
                            answerSubmitted = false,
                            isLoading = false,
                            errorMessage = null,
                            isCurrentQuestionMarked = false,
                            markedQuestionIds = emptySet(),
                        )
                    }
                    return@launch
                }

                val newIndex = loadFilteredQuestionsUseCase.resolveInitialIndex(
                    questionIds = ids,
                    startFromBeginning = startFromBeginning,
                    currentQuestionId = historyWriter.currentQuestionId,
                    fallbackIndex = currentState.currentQuestionIndex,
                )
                state.update {
                    it.copy(
                        questionIds = ids,
                        currentQuestionIndex = newIndex,
                        markedQuestionIds = markedIds,
                    )
                }
                loadQuestion(newIndex)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (activeDatabaseState.activeDatabaseInfo.value == active) {
                    val msg = e.message ?: "Failed to load questions from database"
                    state.update { it.copy(isLoading = false, errorMessage = msg) }
                }
                Logger.e("QuizSessionController", "Error loading filtered questions", e)
            }
        }
    }

    fun loadQuestion(
        index: Int,
        resetAnswerState: Boolean = true,
        appendToHistory: Boolean = true,
    ) {
        val ids = state.value.questionIds
        val questionId = ids.getOrNull(index) ?: return

        loadQuestionJob?.cancel()
        loadQuestionJob = scope.launch {
            val active = activeDatabaseState.activeDatabaseInfo.value
            val activeDbName = active?.name?.let(::canonicalizeDbName).orEmpty()
            val isLogging = state.value.isLoggingEnabled
            state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = withContext(ioDispatcher) {
                    loadQuestionUseCase(
                        dbName = activeDbName,
                        questionId = questionId,
                        isLoggingEnabled = isLogging,
                    )
                }
                ensureActive()
                if (active != null && activeDatabaseState.activeDatabaseInfo.value != active) {
                    return@launch
                }
                if (result.question != null) {
                    questionDisplayedMark = timeSource.markNow()
                    if (appendToHistory && activeDbName.isNotBlank()) {
                        historyWriter.ensureSessionId(activeDbName)
                    }
                    historyWriter.saveCurrentQuestionId(result.question.id)
                }
                val updatedState = state.updateAndGet {
                    val updatedMarkedIds = if (result.question != null) {
                        if (result.isMarked) it.markedQuestionIds + result.question.id
                        else it.markedQuestionIds - result.question.id
                    } else it.markedQuestionIds
                    it.copy(
                        currentQuestionIndex = index,
                        markedQuestionIds = updatedMarkedIds,
                        isLoading = false,
                        doctorAvatarSeed = doctorAvatarSeedForSession(historyWriter.sessionId),
                    )
                        .copyWithQuestion(
                            question = result.question,
                            answers = result.answers,
                            correctAnswerId = result.correctAnswerId,
                            questionHighlights = result.questionHighlights,
                            explanationHighlights = result.explanationHighlights,
                            isMarked = result.isMarked,
                            resetAnswerState = resetAnswerState,
                        )
                        .copy(currentPerformance = result.performance)
                }
                if (result.question != null) {
                    historyWriter.persistStateSnapshot(updatedState)
                    if (appendToHistory) {
                        historyWriter.enqueueHistoryWrite(updatedState, questionId = result.question.id)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("QuizSessionController", "Error loading question $questionId", e)
                val msg = e.message ?: "Failed to load question"
                state.update { it.copy(errorMessage = msg) }
                emitSnackbar("Failed to load question: $msg")
            } finally {
                if (isActive && activeDatabaseState.activeDatabaseInfo.value == active) {
                    state.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun loadNext() {
        val s = state.value
        val index = if (s.currentQuestion == null) {
            if (s.questionIds.isNotEmpty()) 0 else return
        } else {
            val next = s.currentQuestionIndex + 1
            if (next >= s.questionIds.size) return
            next
        }
        loadQuestion(index)
    }

    fun loadPrevious() {
        val s = state.value
        val index = if (s.currentQuestion == null) {
            if (s.questionIds.isNotEmpty()) 0 else return
        } else {
            val prev = s.currentQuestionIndex - 1
            if (prev < 0) return
            prev
        }
        loadQuestion(index)
    }

    fun retry() {
        val s = state.value
        if (s.questionIds.isNotEmpty()) {
            loadQuestion(s.currentQuestionIndex.coerceIn(0, s.questionIds.lastIndex))
        } else {
            val active = activeDatabaseState.activeDatabaseInfo.value
            val expected = historyWriter.expectedDatabaseName
            if (active == null || (lastLoadedDbName == null && !expected.isNullOrBlank() && canonicalizeDbName(active.name) != expected)) {
                val failure = activeDatabaseState.openFailure.value
                if (failure != null && (expected == null || failure.dbName == expected)) {
                    state.update { it.copy(isLoading = false, errorMessage = failure.message) }
                }
                return
            }
            loadFilteredQuestionIds(active = active, startFromBeginning = false)
        }
    }

    private fun currentSettingsSnapshot(): AppSettings = AppSettings(
        showMetadata = settingsRepository.showMetadata.value,
        fontScalePreference = settingsRepository.fontScalePreference.value,
        isLoggingEnabled = settingsRepository.isLoggingEnabled.value,
        sessionMode = settingsRepository.sessionMode.value,
    )
}
