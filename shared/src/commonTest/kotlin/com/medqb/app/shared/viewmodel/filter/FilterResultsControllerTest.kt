package com.medqb.app.shared.viewmodel.filter

import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.domain.filter.ApplyFiltersUseCase
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.viewmodel.FakeActiveDatabaseState
import com.medqb.app.shared.viewmodel.FakeHistoryOperationsGateway
import com.medqb.app.shared.viewmodel.FakeMarkedQuestionsRepository
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import com.medqb.app.shared.viewmodel.FakeQuizSessionRepository
import com.medqb.app.shared.viewmodel.FakeSnackbarSink
import com.medqb.app.shared.viewmodel.state.FilterUiState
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
class FilterResultsControllerTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsSubjectsPreviewCountAndFiltersHistoryByActiveDb() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bankA", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bankA").apply {
            delegate.seededSubjects = listOf(Subject(id = 1L, name = "Anatomy", count = 12))
        }
        val sessionRepo = FakeQuizSessionRepository()
        sessionRepo.historyEntries.value = listOf(
            QuizSession(
                id = "s1",
                databaseName = "bankA",
                selectedSubjectIds = emptyList(),
                selectedSystemIds = emptyList(),
                statusFilter = StatusFilter.ALL,
                currentQuestionIndex = 0,
            ),
            QuizSession(
                id = "s2",
                databaseName = "bankB",
                selectedSubjectIds = emptyList(),
                selectedSystemIds = emptyList(),
                statusFilter = StatusFilter.ALL,
                currentQuestionIndex = 0,
            ),
        )
        val markedRepo = FakeMarkedQuestionsRepository().apply {
            seedMarked("bankA", 1L, 2L)
        }
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterResultsController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            filterStateRepository = FilterStateHolder(),
            applyFiltersUseCase = ApplyFiltersUseCase(bankRepo),
            snackbarSink = FakeSnackbarSink(),
            historyOperationsGateway = FakeHistoryOperationsGateway(),
            sessionRepository = sessionRepo,
            markedQuestionsRepository = markedRepo,
            ioDispatcher = dispatcher,
        )

        controller.start()
        advanceUntilIdle()

        assertEquals(Resource.Success(listOf(Subject(1L, "Anatomy", 12))), state.value.subjectsResource)
        assertEquals(10, state.value.previewQuestionCount)
        assertEquals(2, state.value.markedQuestionCount)
        assertEquals(listOf("s1"), state.value.historyEntries.map { it.id })
        controllerScope.cancel()
    }

    @Test
    fun restoreHistoryEntryGuardsAgainstConcurrentInvocationAndHandlesGatewayOperations() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val gateway = FakeHistoryOperationsGateway(
            restoreResult = "bankA.db",
            questionIdsResult = "1\n2\n",
            restoreGate = gate,
        )
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterResultsController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            applyFiltersUseCase = ApplyFiltersUseCase(FakeQuestionBankRepository()),
            snackbarSink = FakeSnackbarSink(),
            historyOperationsGateway = gateway,
            sessionRepository = FakeQuizSessionRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )
        val entry = QuizSession(
            id = "s1",
            databaseName = "bankA",
            selectedSubjectIds = emptyList(),
            selectedSystemIds = emptyList(),
            statusFilter = StatusFilter.ALL,
            currentQuestionIndex = 0,
        )

        var successDb: String? = null
        controller.restoreHistoryEntry(entry, onSuccess = { successDb = it }, onFailure = {})
        runCurrent()
        assertTrue(controller.isRestoringHistory.value)

        // Duplicate call while in flight must be ignored
        controller.restoreHistoryEntry(entry, onSuccess = {}, onFailure = {})
        gate.complete(Unit)
        advanceUntilIdle()

        assertFalse(controller.isRestoringHistory.value)
        assertEquals("bankA.db", successDb)
        assertEquals(1, gateway.restoredEntries.size)

        var copiedText = ""
        controller.copyQuestionIdsForHistoryEntries(listOf(entry)) { copiedText = it }
        controller.deleteHistoryEntries(setOf("s1"))
        controller.renameHistoryEntry("s1", "Renamed")
        advanceUntilIdle()

        assertEquals("1\n2\n", copiedText)
        assertEquals(listOf(setOf("s1")), gateway.deletedSets)
        assertEquals(listOf("s1" to "Renamed"), gateway.renamedCalls)
        controllerScope.cancel()
    }
}
