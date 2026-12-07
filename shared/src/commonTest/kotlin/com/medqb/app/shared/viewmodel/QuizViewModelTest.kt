package com.medqb.app.shared.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.data.QuestionBankRepositoryImpl
import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.domain.question.LoadFilteredQuestionsUseCase
import com.medqb.app.shared.domain.question.LoadQuestionUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.TextHighlight
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun runQuizTest(testBody: suspend TestScope.() -> Unit) = runTest(StandardTestDispatcher(scheduler)) {
        testBody()
    }

    private fun buildQuizViewModel(
        activeDatabaseHolder: ActiveDatabaseHolder,
        launchArgs: QuizLaunchArgs = QuizLaunchArgs(),
        settingsRepository: FakeSettingsRepository = FakeSettingsRepository(),
        textHighlightsRepository: FakeTextHighlightsRepository = FakeTextHighlightsRepository(),
        markedQuestionsRepository: FakeMarkedQuestionsRepository = FakeMarkedQuestionsRepository(),
        sessionRepository: FakeQuizSessionRepository = FakeQuizSessionRepository(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        snackbarSink: FakeSnackbarSink = FakeSnackbarSink(),
        filterStateHolder: FilterStateHolder = FilterStateHolder(),
        timeSource: kotlin.time.TimeSource = kotlin.time.TimeSource.Monotonic,
    ): QuizViewModel {
        val questionBankRepository = QuestionBankRepositoryImpl(activeDatabaseHolder)
        return QuizViewModel(
            launchArgs = launchArgs,
            savedStateHandle = savedStateHandle,
            activeDatabaseState = activeDatabaseHolder,
            loadQuestionUseCase = LoadQuestionUseCase(
                questionBankRepository = questionBankRepository,
                textHighlightsRepository = textHighlightsRepository,
                markedQuestionsRepository = markedQuestionsRepository,
            ),
            loadFilteredQuestionsUseCase = LoadFilteredQuestionsUseCase(
                questionBankRepository = questionBankRepository,
                markedQuestionsRepository = markedQuestionsRepository,
            ),
            submitAnswerUseCase = SubmitAnswerUseCase(questionBankRepository),
            toggleMarkUseCase = ToggleMarkUseCase(markedQuestionsRepository),
            questionBankRepository = questionBankRepository,
            sessionRepository = sessionRepository,
            textHighlightsRepository = textHighlightsRepository,
            settingsRepository = settingsRepository,
            snackbarSink = snackbarSink,
            filterStateRepository = filterStateHolder,
            ioDispatcher = StandardTestDispatcher(scheduler),
            timeSource = timeSource,
        )
    }

    private fun createViewModel(
        provider: FakeDatabaseProvider,
        holder: ActiveDatabaseHolder,
        sessionRepository: FakeQuizSessionRepository = FakeQuizSessionRepository(),
        settings: FakeSettingsRepository = FakeSettingsRepository(isLoggingEnabled = true),
        snackbar: FakeSnackbarSink = FakeSnackbarSink(),
        highlights: FakeTextHighlightsRepository = FakeTextHighlightsRepository(),
        markedQuestions: FakeMarkedQuestionsRepository = FakeMarkedQuestionsRepository(),
    ): QuizViewModel = buildQuizViewModel(
        activeDatabaseHolder = holder,
        settingsRepository = settings,
        textHighlightsRepository = highlights,
        markedQuestionsRepository = markedQuestions,
        sessionRepository = sessionRepository,
        snackbarSink = snackbar,
    )

    @Test
    fun databaseSelectionLoadsFirstQuestionWithDerivedCorrectAnswer() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals("bank", state.databaseName)
        assertEquals(listOf(1L, 2L), state.questionIds)
        assertEquals(1L, state.currentQuestion?.id)
        // corrAns=2 (1-based index into ORDER BY id answers) -> answerId 101,
        // derived once during load and exposed through ui state.
        assertEquals(101, state.correctAnswerId)
    }

    @Test
    fun submitAnswerLogsDerivedCorrectAnswerAndUpdatesPerformance() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.onAnswerSelected(101) // correct for q1
        viewModel.submitAnswer(timeTaken = 5)
        advanceUntilIdle()

        val logged = provider.loggedAnswers.single()
        assertEquals(1L, logged.qid)
        assertEquals(101, logged.selectedAnswer)
        assertEquals(101, logged.corrAnswer)
        assertTrue(viewModel.state.value.answerSubmitted)

        val performance = viewModel.state.value.currentPerformance
        assertEquals(1, performance?.attempts)
        assertEquals(1, performance?.correctCount)
    }

    @Test
    fun submitWithoutSelectionShowsPromptAndDoesNotLog() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val snackbar = FakeSnackbarSink()
        val viewModel = createViewModel(provider, holder, snackbar = snackbar)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.submitAnswer(timeTaken = 5)
        advanceUntilIdle()

        assertTrue(provider.loggedAnswers.isEmpty())
        assertTrue(snackbar.messages.any { (it as? SnackbarMessage.Simple)?.message == "Please select an answer" })
        assertFalse(viewModel.state.value.answerSubmitted)
    }

    @Test
    fun submitAnswerFailureResetsSubmissionAndEmitsSnackbar() = runQuizTest {
        val provider = FakeDatabaseProvider().apply { failLogAnswer = true }
        val holder = ActiveDatabaseHolder()
        val snackbar = FakeSnackbarSink()
        val viewModel = createViewModel(provider, holder, snackbar = snackbar)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.onAnswerSelected(102)
        viewModel.submitAnswer(timeTaken = 5)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.answerSubmitted)
        assertTrue(snackbar.messages.any {
            it is SnackbarMessage.Simple && it.message.startsWith("Error saving answer")
        })
        assertTrue(provider.loggedAnswers.isEmpty())
    }

    @Test
    fun slowAnswerLogDoesNotClobberNextQuestionsPerformance() = runQuizTest {
        val provider = FakeDatabaseProvider(
            q2Performance = QuestionPerformance(
                qid = 2,
                lastCorrect = true,
                everCorrect = true,
                everIncorrect = false,
                attempts = 7,
                correctCount = 7,
                incorrectCount = 0,
            )
        )
        val gate = kotlinx.coroutines.CompletableDeferred<Unit>()
        provider.logGate = gate
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        // Submit an incorrect answer for q1; the write parks on the gate.
        viewModel.onAnswerSelected(102)
        viewModel.submitAnswer(timeTaken = 5)
        runCurrent()

        // Navigate to q2 while the write is still in flight.
        viewModel.loadNext()
        advanceUntilIdle()
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertEquals(7, viewModel.state.value.currentPerformance?.attempts)

        // Release the parked write; the stale merge attempt must be skipped.
        gate.complete(Unit)
        advanceUntilIdle()

        val logged = provider.loggedAnswers.single()
        assertEquals(1L, logged.qid)
        assertEquals(102, logged.selectedAnswer)
        // q2's stats are untouched by q1's late result.
        assertEquals(7, viewModel.state.value.currentPerformance?.attempts)
        assertEquals(7, viewModel.state.value.currentPerformance?.correctCount)
    }

    @Test
    fun navigationBoundsAreRespected() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.loadPrevious() // already at first question
        advanceUntilIdle()
        assertEquals(0, viewModel.state.value.currentQuestionIndex)

        viewModel.loadNext()
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.currentQuestionIndex)
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertEquals(200, viewModel.state.value.correctAnswerId)

        viewModel.loadNext() // past the end
        advanceUntilIdle()
        assertEquals(1, viewModel.state.value.currentQuestionIndex)
    }

    @Test
    fun questionLoadPublishesHighlightsAtomicallyWithQuestionText() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val highlights = FakeTextHighlightsRepository().apply {
            seedHighlights("bank", 1L, listOf(highlight(id = 11, qid = 1, section = HighlightSection.QUESTION)))
            seedHighlights("bank", 2L, listOf(highlight(id = 22, qid = 2, section = HighlightSection.EXPLANATION)))
        }
        val viewModel = createViewModel(provider, holder, highlights = highlights)
        provider.installInto(holder)
        advanceUntilIdle()

        // q1's highlights arrive in the same state frame as q1's text...
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertEquals(listOf(11L), viewModel.state.value.questionHighlights.map { it.id })
        assertTrue(viewModel.state.value.explanationHighlights.isEmpty())

        // ...and navigating swaps both together — no cross-question contamination.
        viewModel.loadNext()
        advanceUntilIdle()
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertTrue(viewModel.state.value.questionHighlights.isEmpty())
        assertEquals(listOf(22L), viewModel.state.value.explanationHighlights.map { it.id })
    }

    @Test
    fun highlightMutationsRoundTripThroughUiState() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.addHighlight(HighlightSection.QUESTION, blockKey = "p:0", startOffset = 0, endOffset = 4, highlightedText = "<p>", color = HighlightColor.GREEN)
        advanceUntilIdle()

        val added = viewModel.state.value.questionHighlights.single()
        assertEquals("p:0", added.blockKey)
        assertEquals(0, added.startOffset)
        assertEquals(4, added.endOffset)
        assertEquals(HighlightColor.GREEN, added.color)

        viewModel.changeHighlightColor(added.id, HighlightColor.BLUE)
        advanceUntilIdle()
        assertEquals(HighlightColor.BLUE, viewModel.state.value.questionHighlights.single().color)

        viewModel.removeHighlight(added.id)
        advanceUntilIdle()
        assertTrue(viewModel.state.value.questionHighlights.isEmpty())
    }

    @Test
    fun staleHighlightMutationDoesNotPublishIntoNextQuestion() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val highlights = FakeTextHighlightsRepository()
        val viewModel = createViewModel(provider, holder, highlights = highlights)
        provider.installInto(holder)
        advanceUntilIdle()

        // Park an add for q1 on a gate — the write is in flight.
        val gate = CompletableDeferred<Unit>()
        highlights.addGate = gate
        viewModel.addHighlight(HighlightSection.QUESTION, "p:0", 0, 2, "Q1", HighlightColor.GREEN)
        runCurrent()

        // Navigate to q2 while the write is still parked.
        viewModel.loadNext()
        advanceUntilIdle()
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)

        // Release the parked write; it lands for q1 but must not leak into q2's state.
        gate.complete(Unit)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.questionHighlights.isEmpty())
        assertEquals(1, highlights.highlightsFor("bank", 1L).size)
    }

    @Test
    fun submissionOnUngradableQuestionSkipsLoggingAndExplains() = runQuizTest {
        // corrAns points nowhere — the question cannot be graded.
        val provider = FakeDatabaseProvider().apply { breakQ1AnswerKey = true }
        val holder = ActiveDatabaseHolder()
        val snackbar = FakeSnackbarSink()
        val viewModel = createViewModel(provider, holder, snackbar = snackbar)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.onAnswerSelected(100)
        viewModel.submitAnswer(timeTaken = 5)
        advanceUntilIdle()

        // No poisoned log row, no recorded performance…
        assertTrue(provider.loggedAnswers.isEmpty())
        assertNull(viewModel.state.value.currentPerformance)
        // …but the UI flow still completes and explains why nothing was saved.
        assertTrue(viewModel.state.value.answerSubmitted)
        assertTrue(snackbar.messages.any {
            it is SnackbarMessage.Simple && it.message.contains("no valid answer key")
        })
    }

    private fun highlight(id: Long, qid: Long, section: HighlightSection) = TextHighlight(
        id = id,
        dbName = "bank",
        questionId = qid,
        section = section,
        startOffset = 0,
        endOffset = 3,
        highlightedText = "abc",
        color = HighlightColor.YELLOW,
        createdAt = 0L,
    )

    @Test
    fun clearingLogClearsDisplayedPerformanceAndConfirmsViaSnackbar() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val snackbar = FakeSnackbarSink()
        val viewModel = createViewModel(provider, holder, snackbar = snackbar)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.onAnswerSelected(101)
        viewModel.submitAnswer(timeTaken = 5)
        advanceUntilIdle()

        viewModel.clearCurrentQuestionLog()
        advanceUntilIdle()

        assertNull(viewModel.state.value.currentPerformance)
        assertTrue(snackbar.messages.any {
            it is SnackbarMessage.Simple && it.message.contains("Log cleared")
        })
    }

    @Test
    fun sessionModeRestoredFromSettingsWhenNotSaved() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(sessionMode = SessionMode.MANUAL),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
    }

    @Test
    fun runtimeSettingsChangeUpdatesQuizStateDynamically() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            sessionMode = SessionMode.INSTANT,
            isLoggingEnabled = true,
        )
        val viewModel = createViewModel(provider, holder, settings = settings)
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(SessionMode.INSTANT, viewModel.state.value.sessionMode)
        assertTrue(viewModel.state.value.isLoggingEnabled)

        settings.setSessionMode(SessionMode.MANUAL)
        settings.setLoggingEnabled(false)
        advanceUntilIdle()

        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
        assertFalse(viewModel.state.value.isLoggingEnabled)
    }

    @Test
    fun toolbarTitleReflectsEntryNameOrDatabaseName() = runQuizTest {
        val provider = FakeDatabaseProvider(dbName = "Cardiology.db")
        val holder = ActiveDatabaseHolder()
        val savedStateHandle = SavedStateHandle(mapOf("entryName" to "My Custom Quiz"))
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = savedStateHandle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        // Immediately upon construction without advanceUntilIdle, state.value.toolbarTitle must be synchronous
        assertEquals("My Custom Quiz", viewModel.state.value.toolbarTitle)

        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals("My Custom Quiz", viewModel.state.value.toolbarTitle)

        // Blank entryName falls back to canonical databaseName
        val fallbackHolder = ActiveDatabaseHolder()
        val fallbackVm = buildQuizViewModel(
            savedStateHandle = SavedStateHandle(mapOf("entryName" to "  ")),
            activeDatabaseHolder = fallbackHolder,
        )
        provider.installInto(fallbackHolder)
        advanceUntilIdle()
        assertEquals("Cardiology", fallbackVm.state.value.toolbarTitle)
    }

    @Test
    fun restoredHistorySessionPreservesCustomSettingsOverGlobalChanges() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            sessionMode = SessionMode.INSTANT,
            isLoggingEnabled = true,
        )
        val savedStateHandle = SavedStateHandle(
            mapOf(
                "sessionId" to "history_session_123",
                "isLoggingEnabled" to false,
                "sessionMode" to SessionMode.MANUAL.name,
            )
        )
        val viewModel = buildQuizViewModel(
            settingsRepository = settings,
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = savedStateHandle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        // Restored history session rules are preserved despite global settings being INSTANT / true
        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
        assertFalse(viewModel.state.value.isLoggingEnabled)

        // Global settings changing should not overwrite the restored history session rules
        settings.setSessionMode(SessionMode.INSTANT)
        settings.setLoggingEnabled(true)
        advanceUntilIdle()

        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
        assertFalse(viewModel.state.value.isLoggingEnabled)
    }

    @Test
    fun rapidConsecutiveQuestionLoadsCancelsInFlightAndLoadsLatest() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(1L, viewModel.state.value.currentQuestion?.id)

        // Dispatch load for question 2 then immediately question 1
        viewModel.loadQuestion(1) // q2
        viewModel.loadQuestion(0) // q1
        advanceUntilIdle()

        // Final state reflects latest requested question (q1)
        assertEquals(0, viewModel.state.value.currentQuestionIndex)
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun clearingLogDoesNotWipePerformanceWhenNavigatedToAnotherQuestion() = runQuizTest {
        val provider = FakeDatabaseProvider(
            q2Performance = QuestionPerformance(
                qid = 2,
                lastCorrect = true,
                everCorrect = true,
                everIncorrect = false,
                attempts = 7,
                correctCount = 7,
                incorrectCount = 0,
            )
        )
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        // Load question 2 (which has non-null performance in FakeDatabaseProvider)
        viewModel.loadQuestion(1)
        advanceUntilIdle()
        val q2Performance = viewModel.state.value.currentPerformance
        assertTrue(q2Performance != null && q2Performance.attempts == 7)

        // Clear log for question 2, but simulate user moving back to question 1
        // (Fake clearLog will complete while on question 1)
        viewModel.loadQuestion(0)
        advanceUntilIdle()
        assertNull(viewModel.state.value.currentPerformance) // Question 1 has null performance

        viewModel.clearCurrentQuestionLog()
        advanceUntilIdle()

        // Navigate back to question 2: its performance should be loaded fresh and intact
        viewModel.loadQuestion(1)
        advanceUntilIdle()
        val reloadedPerformance = viewModel.state.value.currentPerformance
        assertTrue(reloadedPerformance != null && reloadedPerformance.attempts == 7)
    }

    @Test
    fun appendToHistoryRecordsSelectedDifficultyTiers() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository()
        val filterHolder = FilterStateHolder()
        filterHolder.updateDifficultyTiers(setOf(DifficultyTier.INTERMEDIATE))

        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = filterHolder,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.loadQuestion(0)
        advanceUntilIdle()

        assertEquals(setOf(DifficultyTier.INTERMEDIATE), sessionRepo.lastAppendedDifficultyTiers)
    }

    @Test
    fun quizInitializationHonorsExcludedSubjectsAndSystems() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val filterHolder = FilterStateHolder()

        filterHolder.updateSubjectIds(setOf(14L))
        filterHolder.updateExcludedSubjectIds(setOf(21L))
        filterHolder.updateSystemIds(setOf(100L))
        filterHolder.updateExcludedSystemIds(setOf(200L))

        var receivedSubjectIds: List<Long>? = null
        var receivedExcludedSubjectIds: List<Long>? = null
        var receivedSystemIds: List<Long>? = null
        var receivedExcludedSystemIds: List<Long>? = null

        provider.questionIdsProvider = { subjects, exclSubjects, systems, exclSystems, _, _ ->
            receivedSubjectIds = subjects
            receivedExcludedSubjectIds = exclSubjects
            receivedSystemIds = systems
            receivedExcludedSystemIds = exclSystems
            listOf(42L)
        }

        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = filterHolder,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.loadQuestion(0)
        advanceUntilIdle()

        assertEquals(listOf(14L), receivedSubjectIds)
        assertEquals(listOf(21L), receivedExcludedSubjectIds)
        assertEquals(listOf(100L), receivedSystemIds)
        assertEquals(listOf(200L), receivedExcludedSystemIds)
    }

    @Test
    fun appendToHistoryRecordsExcludedSubjectsAndSystems() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val filterHolder = FilterStateHolder()
        val sessionRepo = FakeQuizSessionRepository()

        filterHolder.updateSubjectIds(setOf(14L))
        filterHolder.updateExcludedSubjectIds(setOf(21L))
        filterHolder.updateSystemIds(setOf(100L))
        filterHolder.updateExcludedSystemIds(setOf(200L))

        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = filterHolder,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.loadQuestion(0, appendToHistory = true)
        advanceUntilIdle()

        assertEquals(setOf(14L), sessionRepo.lastAppendedSubjectIds)
        assertEquals(setOf(21L), sessionRepo.lastAppendedExcludedSubjectIds)
        assertEquals(setOf(100L), sessionRepo.lastAppendedSystemIds)
        assertEquals(setOf(200L), sessionRepo.lastAppendedExcludedSystemIds)
    }

    @Test
    fun loadFilteredQuestionIdsFailureSetsErrorMessageAndRetryRecovers() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        var shouldFail = true
        provider.questionIdsProvider = { _, _, _, _, _, _ ->
            if (shouldFail) throw RuntimeException("Database disk I/O failure")
            listOf(1L, 2L)
        }

        val viewModel = createViewModel(provider, holder)
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals("Database disk I/O failure", viewModel.state.value.errorMessage)
        assertFalse(viewModel.state.value.isLoading)

        shouldFail = false
        viewModel.retry()
        advanceUntilIdle()

        assertNull(viewModel.state.value.errorMessage)
        assertEquals(listOf(1L, 2L), viewModel.state.value.questionIds)
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
    }

    @Test
    fun toggleMarkOptimisticallyUpdatesUiAndPersists() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertTrue(viewModel.state.value.markedQuestionIds.isEmpty())

        // 1. Toggle mark to true
        viewModel.toggleMark()
        // Optimistic update happens immediately
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)
        assertEquals(setOf(1L), viewModel.state.value.markedQuestionIds)

        // Wait for persistence
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)
        assertTrue(markedRepo.isMarked("bank", 1L))

        // 2. Toggle mark to false
        viewModel.toggleMark()
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertTrue(viewModel.state.value.markedQuestionIds.isEmpty())

        advanceUntilIdle()
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertFalse(markedRepo.isMarked("bank", 1L))
    }

    @Test
    fun rapidDoubleTogglePreservesFinalStateWithoutFlicker() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        // Block persistence in fake
        val gate = CompletableDeferred<Unit>()
        markedRepo.setGate = gate

        // Rapid tap: false -> true -> false
        viewModel.toggleMark()
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)

        viewModel.toggleMark()
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)

        // Release first and second writes
        gate.complete(Unit)
        advanceUntilIdle()

        // Final state must remain false without out-of-order race clobbering
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertFalse(markedRepo.isMarked("bank", 1L))
        assertTrue(viewModel.state.value.markedQuestionIds.isEmpty())
    }

    @Test
    fun slowMarkWriteDoesNotClobberNextQuestion() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        val gate = CompletableDeferred<Unit>()
        markedRepo.setGate = gate

        // Mark question 1 (write hangs at gate)
        viewModel.toggleMark()
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)

        // Move to question 2 (id=2L, which is unmarked)
        viewModel.loadQuestion(1)
        advanceUntilIdle()

        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)

        // Now complete the slow write for question 1
        gate.complete(Unit)
        advanceUntilIdle()

        // Question 2 must still NOT be marked, but question 1 remains in markedQuestionIds
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertEquals(setOf(1L), viewModel.state.value.markedQuestionIds)
        assertTrue(markedRepo.isMarked("bank", 1L))
    }

    @Test
    fun markWriteFailureRevertsOptimisticStateAndEmitsSnackbar() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        val snackbar = FakeSnackbarSink()
        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo, snackbar = snackbar)
        provider.installInto(holder)
        advanceUntilIdle()

        markedRepo.failWrites = true

        viewModel.toggleMark()
        // Optimistic update initially sets it to true
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)

        // Persistence fails
        advanceUntilIdle()

        // Reverted to false
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        assertTrue(viewModel.state.value.markedQuestionIds.isEmpty())
        assertTrue(snackbar.messages.any { (it as? SnackbarMessage.Simple)?.message == "Failed to update marked status" })
    }

    @Test
    fun clearingLogPreservesMarkedStatus() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        viewModel.toggleMark()
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)

        viewModel.clearCurrentQuestionLog()
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isCurrentQuestionMarked)
        assertEquals(setOf(1L), viewModel.state.value.markedQuestionIds)
        assertTrue(markedRepo.isMarked("bank", 1L))
    }

    @Test
    fun initialAtomicLoadReflectsPreExistingMarkAndNavigationUpdatesMarkedState() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val markedRepo = FakeMarkedQuestionsRepository()
        // Pre-seed question 1 as marked
        markedRepo.seedMarked("bank", 1L)

        val viewModel = createViewModel(provider, holder, markedQuestions = markedRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        // Initial question 1 is marked
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertTrue(viewModel.state.value.isCurrentQuestionMarked)
        assertEquals(setOf(1L), viewModel.state.value.markedQuestionIds)

        // Navigate to question 2 (id=2L, unmarked)
        viewModel.loadNext()
        advanceUntilIdle()

        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isCurrentQuestionMarked)
        // Session markedQuestionIds still retains 1L
        assertEquals(setOf(1L), viewModel.state.value.markedQuestionIds)
    }

    @Test
    fun explicitRouteSettingsAreNotOverwrittenByObserveSettings() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            isLoggingEnabled = true,
            sessionMode = SessionMode.INSTANT
        )
        val handle = SavedStateHandle(
            mapOf(
                "isLoggingEnabled" to false,
                "sessionMode" to SessionMode.MANUAL.name
            )
        )
        val viewModel = buildQuizViewModel(
            settingsRepository = settings,
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoggingEnabled)
        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
    }

    @Test
    fun emptyFilterResultsCleansUpAllStaleState() = runQuizTest {
        val provider1 = FakeDatabaseProvider(dbName = "bank1")
        val holder = ActiveDatabaseHolder()
        val highlights = FakeTextHighlightsRepository().apply {
            seedHighlights(
                "bank1", 1L, listOf(
                    TextHighlight(1, "bank1", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Hello", HighlightColor.YELLOW, 0),
                    TextHighlight(2, "bank1", 1L, HighlightSection.EXPLANATION, "p:0", 0, 4, "Expl", HighlightColor.GREEN, 0)
                )
            )
        }
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(isLoggingEnabled = true),
            textHighlightsRepository = highlights,
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        provider1.installInto(holder)
        advanceUntilIdle()

        // Verify question 1 was fully loaded with answers, highlights, and performance
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertEquals(101, viewModel.state.value.correctAnswerId)
        assertEquals(1, viewModel.state.value.questionHighlights.size)
        assertEquals(1, viewModel.state.value.explanationHighlights.size)

        viewModel.onAnswerSelected(101L)
        viewModel.submitAnswer(0L)
        advanceUntilIdle()

        assertTrue(viewModel.state.value.answerSubmitted)
        assertNotNull(viewModel.state.value.currentPerformance)

        // Now switch to a database that returns 0 questions
        val provider2 = FakeDatabaseProvider(dbName = "bank2")
        provider2.questionIdsProvider = { _, _, _, _, _, _ -> emptyList() }
        provider2.installInto(holder)
        advanceUntilIdle()

        // Assert all stale state was wiped clean
        assertEquals(-1, viewModel.state.value.currentQuestionIndex)
        assertNull(viewModel.state.value.currentQuestion)
        assertNull(viewModel.state.value.correctAnswerId)
        assertNull(viewModel.state.value.selectedAnswerId)
        assertNull(viewModel.state.value.currentPerformance)
        assertFalse(viewModel.state.value.answerSubmitted)
        assertTrue(viewModel.state.value.questionHighlights.isEmpty())
        assertTrue(viewModel.state.value.explanationHighlights.isEmpty())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun initialNullActiveDatabaseDoesNotWipeRestoredQuestionIndex() = runQuizTest {
        val holder = ActiveDatabaseHolder()
        val handle = SavedStateHandle(mapOf("currentQuestionIndex" to 42))
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
        )
        advanceUntilIdle()

        assertEquals(42, viewModel.state.value.currentQuestionIndex)
    }

    @Test
    fun firstAnswerKeepsSessionIdAndRapidNextDoesNotDuplicateHistoryWhileNotBlockingLoading() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository().apply {
            appendGate = CompletableDeferred()
            enqueueScope = this@runQuizTest
        }
        val viewModel = createViewModel(provider, holder, sessionRepository = sessionRepo)
        provider.installInto(holder)
        runCurrent()

        // Question 0 is already visible and isLoading is cleared even while history DB write is suspended
        assertEquals(1L, viewModel.state.value.currentQuestion?.id)
        assertFalse(viewModel.state.value.isLoading)

        // Answering immediately must link to the deterministically assigned sessionId (never "")
        viewModel.onAnswerSelected(101L)
        viewModel.submitAnswer()
        runCurrent()

        val logged = provider.loggedAnswers.single()
        assertEquals("session-1", logged.sessionId)

        // Rapid navigation while Question 0's history write is still suspended
        viewModel.loadNext()
        runCurrent()
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)

        // Release the gate and drain the serialized history channel
        sessionRepo.appendGate?.complete(Unit)
        advanceUntilIdle()

        // All history writes targeted the same sessionId — zero duplicate history rows
        val distinctSessionIds = sessionRepo.appendedCalls.map { it.id }.distinct()
        assertEquals(listOf("session-1"), distinctSessionIds)
        assertEquals(2L, sessionRepo.lastAppendedQuestionId)
        assertEquals(1, sessionRepo.lastAppendedQuestionIndex)
    }

    @Test
    fun processDeathPreservesSessionFiltersInsteadOfOverwritingWithEmptyFilters() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val filterHolder = FilterStateHolder().apply {
            updateSubjectIds(setOf(14L))
            updateExcludedSubjectIds(setOf(21L))
            updateStatusFilter(
                com.medqb.app.shared.model.StatusFilter(
                    statuses = setOf(com.medqb.app.shared.model.QuestionStatus.NOT_YET_ANSWERED),
                    scope = com.medqb.app.shared.model.StatusScope.ALL_ATTEMPTS,
                )
            )
            updateDifficultyTiers(setOf(DifficultyTier.EASY))
        }
        val savedStateHandle = SavedStateHandle()
        val sessionRepo1 = FakeQuizSessionRepository()

        val vm1 = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(isLoggingEnabled = true),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo1,
            savedStateHandle = savedStateHandle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = filterHolder,
        )
        provider.installInto(holder)
        advanceUntilIdle()
        assertEquals(setOf(14L), sessionRepo1.lastAppendedSubjectIds)

        // Simulate process death: empty FilterStateHolder, same SavedStateHandle
        var capturedSubjects: List<Long>? = null
        var capturedExcludedSubjects: List<Long>? = null
        var capturedDifficulty: Set<DifficultyTier>? = null
        val freshProvider = FakeDatabaseProvider().apply {
            questionIdsProvider = { subjects, exclSubjects, _, _, _, difficulty ->
                capturedSubjects = subjects
                capturedExcludedSubjects = exclSubjects
                capturedDifficulty = difficulty
                listOf(1L, 2L)
            }
        }
        val freshHolder = ActiveDatabaseHolder()
        val sessionRepo2 = FakeQuizSessionRepository()
        val vm2 = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(isLoggingEnabled = true),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo2,
            savedStateHandle = savedStateHandle,
            activeDatabaseHolder = freshHolder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        freshProvider.installInto(freshHolder)
        advanceUntilIdle()

        assertEquals(listOf(14L), capturedSubjects)
        assertEquals(listOf(21L), capturedExcludedSubjects)
        assertEquals(setOf(DifficultyTier.EASY), capturedDifficulty)
        assertEquals(setOf(14L), sessionRepo2.lastAppendedSubjectIds)
        assertEquals(setOf(21L), sessionRepo2.lastAppendedExcludedSubjectIds)
        assertEquals(setOf(DifficultyTier.EASY), sessionRepo2.lastAppendedDifficultyTiers)
        assertEquals("session-1", sessionRepo2.lastAppendedSessionId)
        assertNotNull(vm2.state.value.currentQuestion)
    }

    @Test
    fun historyLaunchIgnoresMismatchedActiveDatabaseUntilTargetArrives() = runQuizTest {
        val providerA = FakeDatabaseProvider(dbName = "bankA")
        val providerB = FakeDatabaseProvider(dbName = "bankB")
        val holder = ActiveDatabaseHolder()
        providerA.installInto(holder)

        val sessionRepo = FakeQuizSessionRepository()
        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-B",
                databaseName = "bankB",
                entryName = "B Quiz",
                initialQuestionIndex = 1,
                initialQuestionId = 2L,
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        advanceUntilIdle()

        // bankA emission must be ignored; bankB's history row must not be overwritten
        assertTrue(sessionRepo.appended.isEmpty())
        assertTrue(viewModel.state.value.isLoading)

        providerB.installInto(holder)
        advanceUntilIdle()

        assertEquals("bankB", viewModel.state.value.databaseName)
        assertEquals(1, viewModel.state.value.currentQuestionIndex)
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertEquals(listOf("bankB"), sessionRepo.appended)
    }

    @Test
    fun switchingDatabasesResetsSessionIdAndEntryName() = runQuizTest {
        val providerA = FakeDatabaseProvider(dbName = "bankA")
        val providerB = FakeDatabaseProvider(dbName = "bankB")
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository()
        val handle = SavedStateHandle(mapOf("entryName" to "Quiz A"))
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        providerA.installInto(holder)
        advanceUntilIdle()
        val firstSessionId = sessionRepo.lastAppendedSessionId
        assertEquals("Quiz A", viewModel.state.value.entryName)

        providerB.installInto(holder)
        advanceUntilIdle()

        assertEquals("bankB", viewModel.state.value.databaseName)
        assertEquals("", viewModel.state.value.entryName)
        assertTrue(sessionRepo.lastAppendedSessionId.isNotBlank())
        assertTrue(sessionRepo.lastAppendedSessionId != firstSessionId)
    }

    @Test
    fun freshQuizRuntimeSettingsUpdateHistoryAndStayUnlockedAcrossProcessDeath() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            isLoggingEnabled = true,
            sessionMode = SessionMode.INSTANT,
        )
        val sessionRepo = FakeQuizSessionRepository()
        val handle = SavedStateHandle()
        val vm1 = buildQuizViewModel(
            settingsRepository = settings,
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        settings.setSessionMode(SessionMode.MANUAL)
        advanceUntilIdle()
        assertEquals(SessionMode.MANUAL, vm1.state.value.sessionMode)
        assertEquals(SessionMode.MANUAL, sessionRepo.lastAppendedSessionMode)

        // Simulate process death with the same SavedStateHandle on a fresh quiz
        val vm2 = buildQuizViewModel(
            settingsRepository = settings,
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        advanceUntilIdle()

        settings.setLoggingEnabled(false)
        advanceUntilIdle()
        assertFalse(vm2.state.value.isLoggingEnabled)
    }

    @Test
    fun reEmittingSameDbNameWithNewInstanceClearsLoading() = runQuizTest {
        val provider1 = FakeDatabaseProvider(dbName = "bank")
        val provider2 = FakeDatabaseProvider(dbName = "bank")
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(provider1, holder)
        provider1.installInto(holder)
        advanceUntilIdle()

        provider2.installInto(holder)
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertNotNull(viewModel.state.value.currentQuestion)
    }

    @Test
    fun submitAnswerAndClearLogRejectStaleWritesWhenActiveDatabaseSwitchesBeforeIoRuns() = runQuizTest {
        val providerA = FakeDatabaseProvider(dbName = "bankA")
        val providerB = FakeDatabaseProvider(dbName = "bankB")
        val holder = ActiveDatabaseHolder()
        val viewModel = createViewModel(providerA, holder)
        providerA.installInto(holder)
        advanceUntilIdle()

        viewModel.onAnswerSelected(101L)
        viewModel.submitAnswer()
        // Switch active DB before submitAnswer's IO coroutine runs:
        // QuestionBankRepositoryImpl.providerFor("bankA") sees bankB is active and refuses the write.
        providerB.installInto(holder)
        advanceUntilIdle()

        assertTrue(providerA.loggedAnswers.isEmpty())
        assertTrue(providerB.loggedAnswers.isEmpty(), "Answer from bankA must never be logged to bankB")

        // Now on bankB Q1, clear log and immediately switch back to bankA before IO runs
        viewModel.clearCurrentQuestionLog()
        providerA.installInto(holder)
        advanceUntilIdle()

        assertTrue(providerB.clearedLogQids.isEmpty())
        assertTrue(providerA.clearedLogQids.isEmpty(), "Clear log for bankB must never clear bankA")
    }

    @Test
    fun resumingSessionLocatesCurrentQuestionIdDespiteDynamicFilterShift() = runQuizTest {
        val provider = FakeDatabaseProvider().apply {
            // Simulates Q1 dropped from NOT_YET_ANSWERED list, leaving only [2L]
            questionIdsProvider = { _, _, _, _, _, _ -> listOf(2L) }
        }
        val holder = ActiveDatabaseHolder()
        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-shift",
                databaseName = "bank",
                initialQuestionIndex = 1,
                initialQuestionId = 2L,
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.currentQuestionIndex)
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
    }

    @Test
    fun loadQuestionSkipsHistoryWriteWhenQuestionIsNull() = runQuizTest {
        val provider = FakeDatabaseProvider().apply {
            questionIdsProvider = { _, _, _, _, _, _ -> listOf(999L) }
        }
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository()
        val viewModel = createViewModel(provider, holder, sessionRepository = sessionRepo)
        provider.installInto(holder)
        advanceUntilIdle()

        assertNull(viewModel.state.value.currentQuestion)
        assertTrue(sessionRepo.appended.isEmpty())
    }

    @Test
    fun submitAnswerTracksElapsedSecondsFromQuestionDisplay() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val fakeTimeSource = kotlin.time.TestTimeSource()
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(isLoggingEnabled = true),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
            timeSource = fakeTimeSource,
        )
        provider.installInto(holder)
        advanceUntilIdle()

        fakeTimeSource += kotlin.time.Duration.parse("12s")
        viewModel.onAnswerSelected(101L)
        viewModel.submitAnswer()
        advanceUntilIdle()

        assertEquals(12L, provider.loggedAnswers.single().time)
    }

    @Test
    fun restoredSessionWithoutSavedFilterHydratesFromRepositoryBeforeQueryingIds() = runQuizTest {
        var capturedSubjects: List<Long>? = null
        val provider = FakeDatabaseProvider().apply {
            questionIdsProvider = { subjects, _, _, _, _, _ ->
                capturedSubjects = subjects
                listOf(1L, 2L)
            }
        }
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository().apply {
            restorableEntries["sess-repo-restore"] = com.medqb.app.shared.model.QuizSession(
                id = "sess-repo-restore",
                databaseName = "bank",
                selectedSubjectIds = listOf(77L),
                selectedSystemIds = emptyList(),
                statusFilter = com.medqb.app.shared.model.StatusFilter.ALL,
                currentQuestionIndex = 0,
                currentQuestionId = 2L,
            )
        }

        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-repo-restore",
                databaseName = "bank",
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        provider.installInto(holder)
        advanceUntilIdle()

        assertEquals(listOf(77L), capturedSubjects)
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertEquals(setOf(77L), sessionRepo.lastAppendedSubjectIds)
    }

    @Test
    fun savedStateHandleUsesBundleSafeLongArrayAndStringForFilters() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val filterHolder = FilterStateHolder().apply {
            updateSubjectIds(setOf(10L, 20L))
            updateExcludedSubjectIds(setOf(30L))
            updateSystemIds(setOf(40L))
            updateExcludedSystemIds(setOf(50L))
            updateDifficultyTiers(setOf(DifficultyTier.EASY, DifficultyTier.DIFFICULT))
        }
        val handle = SavedStateHandle()
        val viewModel = buildQuizViewModel(
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = filterHolder,
        )
        provider.installInto(holder)
        advanceUntilIdle()

        assertTrue(handle.get<Any>("filterSelectedSubjects") is LongArray)
        assertTrue(handle.get<Any>("filterExcludedSubjects") is LongArray)
        assertTrue(handle.get<Any>("filterSelectedSystems") is LongArray)
        assertTrue(handle.get<Any>("filterExcludedSystems") is LongArray)
        assertTrue(handle.get<Any>("filterDifficultyTiers") is String)
        assertNotNull(viewModel.state.value.currentQuestion)
    }

    @Test
    fun bankAToNullToBankBResetsSessionEntryNameFiltersAndSettingsLocks() = runQuizTest {
        val providerA = FakeDatabaseProvider(dbName = "bankA")
        val providerB = FakeDatabaseProvider(dbName = "bankB")
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            isLoggingEnabled = true,
            sessionMode = SessionMode.INSTANT,
        )
        val sessionRepo = FakeQuizSessionRepository()
        val handle = SavedStateHandle()
        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-A",
                databaseName = "bankA",
                entryName = "Restored A",
                isLoggingEnabled = false,
                sessionMode = SessionMode.MANUAL,
            ),
            settingsRepository = settings,
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = handle,
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        providerA.installInto(holder)
        advanceUntilIdle()
        assertEquals("sess-A", sessionRepo.lastAppendedSessionId)
        assertFalse(viewModel.state.value.isLoggingEnabled)
        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)

        // Transition through null (closing DB) before installing bankB
        holder.closeDatabase()
        advanceUntilIdle()
        assertEquals("", viewModel.state.value.databaseName)

        providerB.installInto(holder)
        advanceUntilIdle()

        assertEquals("bankB", viewModel.state.value.databaseName)
        assertEquals("bankB", handle.get<String>("databaseName"))
        assertEquals("", viewModel.state.value.entryName)
        assertTrue(sessionRepo.lastAppendedSessionId != "sess-A")
        assertTrue(sessionRepo.lastAppendedSessionId.isNotBlank())
        // bankB must adopt global settings and remain unlocked to runtime changes
        assertTrue(viewModel.state.value.isLoggingEnabled)
        assertEquals(SessionMode.INSTANT, viewModel.state.value.sessionMode)
        settings.setSessionMode(SessionMode.MANUAL)
        advanceUntilIdle()
        assertEquals(SessionMode.MANUAL, viewModel.state.value.sessionMode)
    }

    @Test
    fun expectedDatabaseOpenFailureClearsLoadingAndShowsError() = runQuizTest {
        val holder = ActiveDatabaseHolder()
        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-missing",
                databaseName = "missingBank",
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        runCurrent()
        assertTrue(viewModel.state.value.isLoading)

        holder.reportOpenFailure("missingBank.db", IllegalStateException("File not found"))
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isLoading)
        assertEquals("File not found", viewModel.state.value.errorMessage)

        holder.clearOpenFailure()
        val retryVm = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-missing",
                databaseName = "missingBank",
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        runCurrent()
        assertTrue(retryVm.state.value.isLoading)
        assertNull(retryVm.state.value.errorMessage)
    }

    @Test
    fun retryOnRestoredSessionPreservesRestoredIndexAndHydratesFilters() = runQuizTest {
        var shouldFail = true
        val provider = FakeDatabaseProvider().apply {
            questionIdsProvider = { _, _, _, _, _, _ ->
                if (shouldFail) throw RuntimeException("transient failure")
                listOf(1L, 2L)
            }
        }
        val holder = ActiveDatabaseHolder()
        val sessionRepo = FakeQuizSessionRepository().apply {
            restorableEntries["sess-retry"] = com.medqb.app.shared.model.QuizSession(
                id = "sess-retry",
                databaseName = "bank",
                selectedSubjectIds = listOf(55L),
                selectedSystemIds = emptyList(),
                statusFilter = com.medqb.app.shared.model.StatusFilter.ALL,
                currentQuestionIndex = 1,
                currentQuestionId = 2L,
            )
        }
        val viewModel = buildQuizViewModel(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-retry",
                databaseName = "bank",
                initialQuestionIndex = 1,
                initialQuestionId = 2L,
            ),
            settingsRepository = FakeSettingsRepository(),
            textHighlightsRepository = FakeTextHighlightsRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            sessionRepository = sessionRepo,
            savedStateHandle = SavedStateHandle(),
            activeDatabaseHolder = holder,
            snackbarSink = FakeSnackbarSink(),
            filterStateHolder = FilterStateHolder(),
        )
        provider.installInto(holder)
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.errorMessage)

        shouldFail = false
        viewModel.retry()
        advanceUntilIdle()

        assertNull(viewModel.state.value.errorMessage)
        assertEquals(1, viewModel.state.value.currentQuestionIndex)
        assertEquals(2L, viewModel.state.value.currentQuestion?.id)
        assertEquals(setOf(55L), sessionRepo.lastAppendedSubjectIds)
    }

    @Test
    fun studyModeRevealsResultWithoutRecordingSelectionOrLogs() = runQuizTest {
        val provider = FakeDatabaseProvider()
        val holder = ActiveDatabaseHolder()
        val settings = FakeSettingsRepository(
            isLoggingEnabled = true,
            sessionMode = SessionMode.STUDY,
        )
        val viewModel = createViewModel(provider, holder, settings = settings)
        provider.installInto(holder)
        advanceUntilIdle()

        val state = viewModel.state.value
        assertEquals(SessionMode.STUDY, state.sessionMode)
        assertTrue(state.isResultRevealed)
        assertFalse(state.answerSubmitted)
        assertNull(state.selectedAnswerId)

        viewModel.onAnswerSelected(2L)
        viewModel.submitAnswer(timeTaken = 5L)
        advanceUntilIdle()

        assertNull(viewModel.state.value.selectedAnswerId)
        assertFalse(viewModel.state.value.answerSubmitted)
        assertTrue(provider.loggedAnswers.isEmpty())
    }
}

