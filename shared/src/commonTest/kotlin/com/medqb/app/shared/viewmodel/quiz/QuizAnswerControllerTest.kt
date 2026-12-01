package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.quiz.ClearQuestionLogUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.Question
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
            clearQuestionLogUseCase = ClearQuestionLogUseCase(bankRepo),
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
            clearQuestionLogUseCase = ClearQuestionLogUseCase(bankRepo),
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
            clearQuestionLogUseCase = ClearQuestionLogUseCase(bankRepo),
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
}
