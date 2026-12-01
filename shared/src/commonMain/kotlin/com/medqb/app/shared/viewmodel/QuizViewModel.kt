package com.medqb.app.shared.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.highlight.AddHighlightUseCase
import com.medqb.app.shared.domain.highlight.ChangeHighlightColorUseCase
import com.medqb.app.shared.domain.highlight.RemoveHighlightUseCase
import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.domain.question.LoadFilteredQuestionsUseCase
import com.medqb.app.shared.domain.question.LoadQuestionUseCase
import com.medqb.app.shared.domain.quiz.ClearQuestionLogUseCase
import com.medqb.app.shared.domain.quiz.RecordHistoryUseCase
import com.medqb.app.shared.domain.quiz.RestoreQuizSessionUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.viewmodel.quiz.QuizAnswerController
import com.medqb.app.shared.viewmodel.quiz.QuizHighlightsController
import com.medqb.app.shared.viewmodel.quiz.QuizHistoryWriter
import com.medqb.app.shared.viewmodel.quiz.QuizMarksController
import com.medqb.app.shared.viewmodel.quiz.QuizSessionController
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import com.medqb.app.shared.viewmodel.state.QuizUiState
import dev.zacsweers.metro.Inject
import kotlin.time.TimeSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@Inject
class QuizViewModel(
    launchArgs: QuizLaunchArgs = QuizLaunchArgs(),
    savedStateHandle: SavedStateHandle,
    activeDatabaseState: ActiveDatabaseState,
    loadQuestionUseCase: LoadQuestionUseCase,
    loadFilteredQuestionsUseCase: LoadFilteredQuestionsUseCase,
    submitAnswerUseCase: SubmitAnswerUseCase,
    clearQuestionLogUseCase: ClearQuestionLogUseCase,
    restoreQuizSessionUseCase: RestoreQuizSessionUseCase,
    recordHistoryUseCase: RecordHistoryUseCase,
    toggleMarkUseCase: ToggleMarkUseCase,
    addHighlightUseCase: AddHighlightUseCase,
    removeHighlightUseCase: RemoveHighlightUseCase,
    changeHighlightColorUseCase: ChangeHighlightColorUseCase,
    private val observeSettingsUseCase: ObserveSettingsUseCase,
    private val snackbarSink: SnackbarSink,
    filterStateRepository: FilterStateRepository,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    timeSource: TimeSource = TimeSource.Monotonic,
) : ViewModel() {

    private val historyWriter = QuizHistoryWriter(
        launchArgs = launchArgs,
        savedStateHandle = savedStateHandle,
        filterStateRepository = filterStateRepository,
        recordHistoryUseCase = recordHistoryUseCase,
    )

    private val _state = MutableStateFlow(
        historyWriter.restoreInitialState(observeSettingsUseCase.currentSnapshot()),
    )
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    val toolbarTitle: StateFlow<String> = state
        .map { it.toolbarTitle }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value.toolbarTitle)

    private val highlightsController = QuizHighlightsController(
        scope = viewModelScope,
        state = _state,
        addHighlightUseCase = addHighlightUseCase,
        removeHighlightUseCase = removeHighlightUseCase,
        changeHighlightColorUseCase = changeHighlightColorUseCase,
        ioDispatcher = ioDispatcher,
    )

    private val marksController = QuizMarksController(
        scope = viewModelScope,
        state = _state,
        toggleMarkUseCase = toggleMarkUseCase,
        ioDispatcher = ioDispatcher,
        emitSnackbar = ::emitSnackbar,
    )

    private val sessionController = QuizSessionController(
        scope = viewModelScope,
        state = _state,
        activeDatabaseState = activeDatabaseState,
        filterStateRepository = filterStateRepository,
        historyWriter = historyWriter,
        loadQuestionUseCase = loadQuestionUseCase,
        loadFilteredQuestionsUseCase = loadFilteredQuestionsUseCase,
        restoreQuizSessionUseCase = restoreQuizSessionUseCase,
        observeSettingsUseCase = observeSettingsUseCase,
        ioDispatcher = ioDispatcher,
        timeSource = timeSource,
        emitSnackbar = ::emitSnackbar,
    )

    private val answerController = QuizAnswerController(
        scope = viewModelScope,
        state = _state,
        activeDatabaseState = activeDatabaseState,
        submitAnswerUseCase = submitAnswerUseCase,
        clearQuestionLogUseCase = clearQuestionLogUseCase,
        ioDispatcher = ioDispatcher,
        sessionIdProvider = { historyWriter.sessionId },
        elapsedSecondsProvider = sessionController::currentElapsedSeconds,
        emitSnackbar = ::emitSnackbar,
    )

    init {
        observeSettings()

        viewModelScope.launch {
            activeDatabaseState.openFailure.collect(sessionController::onOpenFailure)
        }

        viewModelScope.launch {
            activeDatabaseState.activeDatabaseInfo.collect(sessionController::onActiveDatabaseChanged)
        }
    }

    fun addHighlight(
        section: HighlightSection,
        blockKey: String,
        startOffset: Int,
        endOffset: Int,
        highlightedText: String,
        color: HighlightColor = HighlightColor.YELLOW,
    ) = highlightsController.addHighlight(
        section = section,
        blockKey = blockKey,
        startOffset = startOffset,
        endOffset = endOffset,
        highlightedText = highlightedText,
        color = color,
    )

    fun removeHighlight(highlightId: Long) = highlightsController.removeHighlight(highlightId)

    fun changeHighlightColor(highlightId: Long, color: HighlightColor) =
        highlightsController.changeHighlightColor(highlightId, color)

    fun loadQuestion(
        index: Int,
        resetAnswerState: Boolean = true,
        appendToHistory: Boolean = true,
    ) = sessionController.loadQuestion(
        index = index,
        resetAnswerState = resetAnswerState,
        appendToHistory = appendToHistory,
    )

    fun loadNext() = sessionController.loadNext()

    fun loadPrevious() = sessionController.loadPrevious()

    fun onAnswerSelected(answerId: Long) = answerController.onAnswerSelected(answerId)

    fun submitAnswer(timeTaken: Long? = null) = answerController.submitAnswer(timeTaken)

    fun retry() = sessionController.retry()

    fun clearCurrentQuestionLog() = answerController.clearCurrentQuestionLog()

    fun toggleMark() = marksController.toggleMark()

    private fun observeSettings() {
        observeSettingsUseCase.observeAll()
            .onEach { settings ->
                var sessionSettingsChanged = false
                val updated = _state.updateAndGet { current ->
                    val nextLogging = if (historyWriter.isLoggingSettingLocked) {
                        current.isLoggingEnabled
                    } else {
                        settings.isLoggingEnabled
                    }
                    val nextMode = if (historyWriter.isSubmissionModeLocked) {
                        current.submissionMode
                    } else {
                        settings.submissionMode
                    }
                    if (nextLogging != current.isLoggingEnabled || nextMode != current.submissionMode) {
                        sessionSettingsChanged = true
                    }
                    current.copy(
                        showMetadata = settings.showMetadata,
                        fontScalePreference = settings.fontScalePreference,
                        isLoggingEnabled = nextLogging,
                        submissionMode = nextMode,
                    )
                }
                if (sessionSettingsChanged) {
                    historyWriter.persistStateSnapshot(updated)
                    if (historyWriter.sessionId.isNotBlank() && updated.currentQuestion != null) {
                        historyWriter.enqueueHistoryWrite(updated, questionId = updated.currentQuestion.id)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun emitSnackbar(message: String) {
        viewModelScope.launch {
            snackbarSink.emitSnackbar(SnackbarMessage.Simple(message))
        }
    }

    /**
     * Public entrypoint for composables nested under this ViewModel to surface a
     * typed snackbar (e.g. an undo/copy action) via the ViewModel's sink.
     */
    fun emitSnackbar(message: SnackbarMessage) {
        viewModelScope.launch {
            snackbarSink.emitSnackbar(message)
        }
    }
}
