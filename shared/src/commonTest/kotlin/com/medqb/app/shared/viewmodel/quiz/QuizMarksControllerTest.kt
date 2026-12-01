package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.viewmodel.FakeMarkedQuestionsRepository
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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
class QuizMarksControllerTest {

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
        corrAns = 1,
        title = null,
        mediaName = null,
        otherMedias = null,
        pplTaken = null,
        corrTaken = null,
        subId = null,
        sysId = null,
    )

    @Test
    fun toggleMarkUpdatesOptimisticallyAndSkipsSupersededWrites() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val repo = FakeMarkedQuestionsRepository().apply { setGate = gate }
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizMarksController(
            scope = controllerScope,
            state = state,
            toggleMarkUseCase = ToggleMarkUseCase(repo),
            ioDispatcher = dispatcher,
            emitSnackbar = { snackbars += it },
        )

        // First toggle: optimistic -> marked
        controller.toggleMark()
        assertTrue(state.value.isCurrentQuestionMarked)
        assertTrue(1L in state.value.markedQuestionIds)
        runCurrent()

        // Second toggle while first write is parked: optimistic -> unmarked, supersedes first write
        controller.toggleMark()
        assertFalse(state.value.isCurrentQuestionMarked)
        assertFalse(1L in state.value.markedQuestionIds)

        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(state.value.isCurrentQuestionMarked)
        assertFalse(1L in repo.markedIdsFor("bank"))
        assertTrue(snackbars.isEmpty())
        controllerScope.cancel()
    }

    @Test
    fun toggleMarkFailureRevertsStateAndEmitsSnackbar() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val repo = FakeMarkedQuestionsRepository().apply { failWrites = true }
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val snackbars = mutableListOf<String>()
        val controller = QuizMarksController(
            scope = controllerScope,
            state = state,
            toggleMarkUseCase = ToggleMarkUseCase(repo),
            ioDispatcher = dispatcher,
            emitSnackbar = { snackbars += it },
        )

        controller.toggleMark()
        assertTrue(state.value.isCurrentQuestionMarked)

        advanceUntilIdle()

        assertFalse(state.value.isCurrentQuestionMarked)
        assertFalse(1L in state.value.markedQuestionIds)
        assertEquals(listOf("Failed to update marked status"), snackbars)
        controllerScope.cancel()
    }
}
