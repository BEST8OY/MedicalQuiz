package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.viewmodel.FakeTextHighlightsRepository
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class QuizHighlightsControllerTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleQuestion(id: Long) = Question(
        id = id,
        question = "<p>Q$id</p>",
        explanation = "<p>E$id</p>",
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
    fun addChangeAndRemoveHighlightsUpdateCurrentQuestionState() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val repo = FakeTextHighlightsRepository()
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val controller = QuizHighlightsController(
            scope = controllerScope,
            state = state,
            textHighlightsRepository = repo,
            ioDispatcher = dispatcher,
        )

        controller.addHighlight(
            section = HighlightSection.QUESTION,
            blockKey = "stem-0",
            startOffset = 0,
            endOffset = 4,
            highlightedText = "stem",
            color = HighlightColor.YELLOW,
        )
        advanceUntilIdle()

        val added = state.value.questionHighlights.single()
        assertEquals(HighlightColor.YELLOW, added.color)

        controller.changeHighlightColor(added.id, HighlightColor.BLUE)
        advanceUntilIdle()
        assertEquals(HighlightColor.BLUE, state.value.questionHighlights.single().color)

        controller.removeHighlight(added.id)
        advanceUntilIdle()
        assertTrue(state.value.questionHighlights.isEmpty())
        controllerScope.cancel()
    }

    @Test
    fun staleHighlightWriteDoesNotLeakIntoNavigatedQuestion() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val repo = FakeTextHighlightsRepository().apply { addGate = gate }
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val controller = QuizHighlightsController(
            scope = controllerScope,
            state = state,
            textHighlightsRepository = repo,
            ioDispatcher = dispatcher,
        )

        controller.addHighlight(
            section = HighlightSection.QUESTION,
            blockKey = "stem-0",
            startOffset = 0,
            endOffset = 4,
            highlightedText = "stem",
        )
        runCurrent()

        // User switches to question 2 before write finishes
        state.value = state.value.copy(currentQuestion = sampleQuestion(2L), questionHighlights = emptyList())
        gate.complete(Unit)
        advanceUntilIdle()

        assertTrue(state.value.questionHighlights.isEmpty())
        assertEquals(1, repo.highlightsFor("bank", 1L).size)
        controllerScope.cancel()
    }

    @Test
    fun rapidBackToBackRemovalsSerializeWithoutStaleStateOverwrite() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val repo = FakeTextHighlightsRepository()
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val controller = QuizHighlightsController(
            scope = controllerScope,
            state = state,
            textHighlightsRepository = repo,
            ioDispatcher = dispatcher,
        )

        controller.addHighlight(HighlightSection.QUESTION, "p:0", 0, 4, "stem", HighlightColor.YELLOW)
        controller.addHighlight(HighlightSection.QUESTION, "p:0", 10, 14, "word", HighlightColor.BLUE)
        advanceUntilIdle()
        assertEquals(2, state.value.questionHighlights.size)

        val ids = state.value.questionHighlights.map { it.id }
        ids.forEach { controller.removeHighlight(it) }
        advanceUntilIdle()

        assertTrue(state.value.questionHighlights.isEmpty())
        assertTrue(repo.highlightsFor("bank", 1L).isEmpty())
        controllerScope.cancel()
    }

    @Test
    fun partitionsExplanationHighlightsAndCatchesRepositoryExceptions() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val repo = FakeTextHighlightsRepository()
        val state = MutableStateFlow(
            QuizUiState(databaseName = "bank", currentQuestion = sampleQuestion(1L)),
        )
        val controller = QuizHighlightsController(
            scope = controllerScope,
            state = state,
            textHighlightsRepository = repo,
            ioDispatcher = dispatcher,
        )

        controller.addHighlight(HighlightSection.QUESTION, "q:0", 0, 4, "stem", HighlightColor.YELLOW)
        controller.addHighlight(HighlightSection.EXPLANATION, "e:0", 0, 5, "pearl", HighlightColor.GREEN)
        advanceUntilIdle()

        assertEquals(1, state.value.questionHighlights.size)
        assertEquals(1, state.value.explanationHighlights.size)
        assertEquals("pearl", state.value.explanationHighlights.single().highlightedText)

        // Repository write exception is caught without crashing controllerScope or mutating published state
        repo.failWrites = true
        controller.addHighlight(HighlightSection.EXPLANATION, "e:1", 0, 3, "err", HighlightColor.PINK)
        advanceUntilIdle()

        assertTrue(controllerScope.isActive)
        assertEquals(1, state.value.explanationHighlights.size)
        controllerScope.cancel()
    }
}
