package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.viewmodel.FakeActiveDatabaseState
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class QuizAnswerControllerTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleQuestion(id: Long = 1L) = Question(
        id = id,
        question = "<p>Q$id</p>",
        explanation = "",
        corrAns = 2,
        title = null,
        mediaName = null,
        otherMedias = null,
        pplTaken = null,
        corrTaken = null,
        subId = null,
        sysId = null,
    )

    private fun samplePerformance(qid: Long = 1L) = QuestionPerformance(
        qid = qid,
        lastCorrect = true,
        everCorrect = true,
        everIncorrect = false,
        attempts = 1,
        correctCount = 1,
        incorrectCount = 0,
    )

    @Test
    fun submitAnswerAndClearLogUpdatePerformanceAndRespectStaleDbGuard() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bank", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bank")
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bank",
                currentQuestion = sampleQuestion(1L),
                correctAnswerId = 101,
                isLoggingEnabled = true,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 9L },
            emitSnackbar = { snackbars += it },
        )

        controller.onAnswerSelected(101L)
        controller.submitAnswer()
        advanceUntilIdle()

        assertTrue(state.value.answerSubmitted)
        assertNotNull(state.value.currentPerformance)
        assertEquals(1, bankRepo.delegate.loggedAnswers.size)
        assertEquals(9L, bankRepo.delegate.loggedAnswers.single().time)

        controller.clearCurrentQuestionLog()
        advanceUntilIdle()
        assertNull(state.value.currentPerformance)
        assertEquals(listOf(1L), bankRepo.delegate.clearedLogQids)
        assertTrue(snackbars.contains("Log cleared for current question"))
        controllerScope.cancel()
    }

    @Test
    fun submitAnswerRejectsMissingAnswerKeyWithoutLogging() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bank", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bank")
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bank",
                currentQuestion = sampleQuestion(1L),
                correctAnswerId = null,
                isLoggingEnabled = true,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 5L },
            emitSnackbar = { snackbars += it },
        )

        controller.onAnswerSelected(101L)
        controller.submitAnswer()
        advanceUntilIdle()

        assertTrue(state.value.answerSubmitted)
        assertTrue(bankRepo.delegate.loggedAnswers.isEmpty())
        assertEquals(listOf("Question has no valid answer key — result not saved"), snackbars)
        controllerScope.cancel()
    }

    @Test
    fun submitAnswerDoesNotRevertSubmittedFlagWhenDatabaseSwitchedMidFailure() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bankA", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bankA").apply {
            delegate.logGate = gate
            delegate.failLogAnswer = true
        }
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bankA",
                currentQuestion = sampleQuestion(1L),
                correctAnswerId = 101,
                isLoggingEnabled = true,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 5L },
            emitSnackbar = { snackbars += it },
        )

        controller.onAnswerSelected(102L)
        controller.submitAnswer()
        runCurrent()

        // Switch DB while write is in flight before failure returns
        activeState.activeDatabaseInfo.value = ActiveDatabaseInfo("bankB", instanceId = 2L)
        gate.complete(Unit)
        advanceUntilIdle()

        // answerSubmitted stays true for bankA's snapshot (not clobbered after DB switch)
        assertTrue(state.value.answerSubmitted)
        assertFalse(snackbars.isEmpty())
        controllerScope.cancel()
    }

    @Test
    fun clearCurrentQuestionLogEmitsDatabaseUnavailableWhenRepositoryReturnsFalse() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bank", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bank").apply {
            clearLogResultOverride = false
        }
        val initialPerf = samplePerformance(1L)
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bank",
                currentQuestion = sampleQuestion(1L),
                currentPerformance = initialPerf,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 0L },
            emitSnackbar = { snackbars += it },
        )

        controller.clearCurrentQuestionLog()
        advanceUntilIdle()

        assertEquals(initialPerf, state.value.currentPerformance)
        assertEquals(listOf("Database not available"), snackbars)
        controllerScope.cancel()
    }

    @Test
    fun clearCurrentQuestionLogEmitsErrorSnackbarAndPreservesPerformanceWhenRepositoryThrows() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bank", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bank").apply {
            failClearLog = true
        }
        val initialPerf = samplePerformance(1L)
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bank",
                currentQuestion = sampleQuestion(1L),
                currentPerformance = initialPerf,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 0L },
            emitSnackbar = { snackbars += it },
        )

        controller.clearCurrentQuestionLog()
        advanceUntilIdle()

        assertEquals(initialPerf, state.value.currentPerformance)
        assertEquals(listOf("Failed to clear log: clear log boom"), snackbars)
        controllerScope.cancel()
    }

    @Test
    fun clearCurrentQuestionLogIgnoresStaleResultWhenDatabaseSwitchesMidClear() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bankA", instanceId = 1L))
        val baseBankRepo = FakeQuestionBankRepository("bankA")
        val bankRepo = object : QuestionBankRepository by baseBankRepo {
            override suspend fun clearLogForQuestion(dbName: String, questionId: Long): Boolean {
                gate.await()
                return baseBankRepo.clearLogForQuestion(dbName, questionId)
            }
        }
        val initialPerf = samplePerformance(1L)
        val state = MutableStateFlow(
            QuizUiState(
                databaseName = "bankA",
                currentQuestion = sampleQuestion(1L),
                currentPerformance = initialPerf,
            ),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizAnswerController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            submitAnswerUseCase = SubmitAnswerUseCase(bankRepo),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
            sessionIdProvider = { "sess-1" },
            elapsedSecondsProvider = { 0L },
            emitSnackbar = { snackbars += it },
        )

        controller.clearCurrentQuestionLog()
        runCurrent()

        activeState.activeDatabaseInfo.value = ActiveDatabaseInfo("bankB", instanceId = 2L)
        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(initialPerf, state.value.currentPerformance)
        assertTrue(snackbars.isEmpty())
        controllerScope.cancel()
    }
}
