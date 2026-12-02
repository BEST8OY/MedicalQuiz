package com.medqb.app.shared.viewmodel.filter

import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.viewmodel.FakeActiveDatabaseState
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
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

    private fun sampleSession(
        id: String = "sess-1",
        databaseName: String = "Cardio.db",
        selectedSubjects: List<Long> = listOf(1L),
    ) = QuizSession(
        id = id,
        databaseName = databaseName,
        selectedSubjectIds = selectedSubjects,
        excludedSubjectIds = listOf(2L),
        selectedSystemIds = listOf(3L),
        excludedSystemIds = listOf(4L),
        statusFilter = StatusFilter(setOf(QuestionStatus.ANSWERED_INCORRECTLY), StatusScope.LATEST_ATTEMPT),
        currentQuestionIndex = 0,
        selectedDifficultyTiers = setOf(DifficultyTier.EASY),
    )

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
            questionBankRepository = bankRepo,
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = FakeLocalContentRepository(),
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
    fun restoreHistoryEntryChecksAvailabilitySessionPresenceAndConcurrentCalls() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val gate = CompletableDeferred<Unit>()
        val baseSessionRepo = FakeQuizSessionRepository()
        val sessionRepo = object : QuizSessionRepository by baseSessionRepo {
            override suspend fun restoreHistoryEntry(entryId: String): QuizSession? {
                gate.await()
                return baseSessionRepo.restoreHistoryEntry(entryId)
            }
        }
        val localContent = FakeLocalContentRepository(databases = listOf("Cardio.db"))
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterResultsController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = FakeQuestionBankRepository("Cardio"),
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = localContent,
            sessionRepository = sessionRepo,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )

        // Missing DB fails cleanly
        var failureCount = 0
        controller.restoreHistoryEntry(
            entry = sampleSession(id = "s-missing-db", databaseName = "Renal.db"),
            onSuccess = {},
            onFailure = { failureCount++ },
        )
        advanceUntilIdle()
        assertEquals(1, failureCount)

        // Missing session in DB fails cleanly
        controller.restoreHistoryEntry(
            entry = sampleSession(id = "s-missing", databaseName = "Cardio"),
            onSuccess = {},
            onFailure = { failureCount++ },
        )
        runCurrent()
        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(2, failureCount)

        // Matching DB & session succeeds and rejects duplicate in-flight restore
        val secondGate = CompletableDeferred<Unit>()
        baseSessionRepo.restorableEntries["sess-1"] = sampleSession(id = "sess-1", databaseName = "Cardio")
        val gatedRepo = object : QuizSessionRepository by baseSessionRepo {
            override suspend fun restoreHistoryEntry(entryId: String): QuizSession? {
                secondGate.await()
                return baseSessionRepo.restoreHistoryEntry(entryId)
            }
        }
        val gatedController = FilterResultsController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = FakeQuestionBankRepository("Cardio"),
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = localContent,
            sessionRepository = gatedRepo,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )
        var successDb: String? = null
        var successCount = 0
        gatedController.restoreHistoryEntry(
            entry = sampleSession(id = "sess-1", databaseName = "Cardio"),
            onSuccess = {
                successCount++
                successDb = it
            },
            onFailure = {},
        )
        runCurrent()
        assertTrue(gatedController.isRestoringHistory.value)

        gatedController.restoreHistoryEntry(
            entry = sampleSession(id = "sess-1", databaseName = "Cardio"),
            onSuccess = { successCount++ },
            onFailure = {},
        )
        secondGate.complete(Unit)
        advanceUntilIdle()

        assertFalse(gatedController.isRestoringHistory.value)
        assertEquals(1, successCount)
        assertEquals("Cardio.db", successDb)
        controllerScope.cancel()
    }

    @Test
    fun deleteRenameAndUndoDelegateCleanlyAndSkipEmptySets() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val deletedCalls = mutableListOf<Set<String>>()
        val renamedCalls = mutableListOf<Pair<String, String>>()
        val restoredDeletedCalls = mutableListOf<QuizSession>()
        val sessionRepo = object : QuizSessionRepository by FakeQuizSessionRepository() {
            override suspend fun deleteHistoryEntries(entryIds: Set<String>) {
                deletedCalls += entryIds
            }

            override suspend fun renameHistoryEntry(entryId: String, newName: String) {
                renamedCalls += entryId to newName
            }

            override suspend fun restoreDeletedHistoryEntry(entry: QuizSession) {
                restoredDeletedCalls += entry
            }
        }
        val controller = FilterResultsController(
            scope = controllerScope,
            state = MutableStateFlow(FilterUiState.EMPTY),
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = FakeQuestionBankRepository(),
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = FakeLocalContentRepository(),
            sessionRepository = sessionRepo,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )

        controller.deleteHistoryEntries(emptySet())
        controller.undoHistoryEntries(emptyList())
        advanceUntilIdle()
        assertTrue(deletedCalls.isEmpty())
        assertTrue(restoredDeletedCalls.isEmpty())

        val entry = sampleSession()
        controller.deleteHistoryEntries(setOf("a", "b"))
        controller.renameHistoryEntry("a", "Renamed")
        controller.undoHistoryEntries(listOf(entry))
        advanceUntilIdle()

        assertEquals(listOf(setOf("a", "b")), deletedCalls)
        assertEquals(listOf("a" to "Renamed"), renamedCalls)
        assertEquals(listOf(entry), restoredDeletedCalls)
        controllerScope.cancel()
    }

    @Test
    fun copyQuestionIdsForHistoryEntriesFiltersByActiveDbSkipsBlankAndFormatsLines() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        var capturedDifficulty: Set<DifficultyTier>? = null
        val bankRepo = FakeQuestionBankRepository("Cardio").apply {
            delegate.questionIdsProvider = { subjects, excludedSubjects, systems, excludedSystems, statusFilter, difficulty ->
                capturedDifficulty = difficulty
                assertEquals(listOf(1L), subjects)
                assertEquals(listOf(2L), excludedSubjects)
                assertEquals(listOf(3L), systems)
                assertEquals(listOf(4L), excludedSystems)
                assertEquals(StatusScope.LATEST_ATTEMPT, statusFilter.scope)
                listOf(101L, 102L)
            }
        }
        val controller = FilterResultsController(
            scope = controllerScope,
            state = MutableStateFlow(FilterUiState.EMPTY),
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = bankRepo,
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = FakeLocalContentRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )

        val entries = listOf(
            sampleSession(id = "blank", databaseName = "  "),
            sampleSession(id = "other", databaseName = "Renal.db"),
            sampleSession(id = "match", databaseName = "Cardio.db"),
        )
        var copiedText = ""
        controller.copyQuestionIdsForHistoryEntries(entries) { copiedText = it }
        advanceUntilIdle()

        assertEquals(setOf(DifficultyTier.EASY), capturedDifficulty)
        assertEquals("101\n102\n", copiedText)
        controllerScope.cancel()
    }

    @Test
    fun subjectsAndSystemsFetchErrorsEmitErrorResourceAndSnackbar() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val snackbarSink = FakeSnackbarSink()
        val bankRepo = FakeQuestionBankRepository("bankA").apply {
            failGetSubjects = true
            failGetSystems = true
        }
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterResultsController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = FakeActiveDatabaseState(ActiveDatabaseInfo("bankA", instanceId = 1L)),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = bankRepo,
            snackbarSink = snackbarSink,
            localContentRepository = FakeLocalContentRepository(),
            sessionRepository = FakeQuizSessionRepository(),
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )

        controller.start()
        advanceUntilIdle()

        assertEquals(Resource.Error("subjects boom"), state.value.subjectsResource)
        assertEquals(Resource.Error("systems boom"), state.value.systemsResource)
        assertEquals<List<SnackbarMessage>>(
            listOf(
                SnackbarMessage.Simple("Error fetching subjects: subjects boom"),
                SnackbarMessage.Simple("Error fetching systems: systems boom"),
            ),
            snackbarSink.messages,
        )
        controllerScope.cancel()
    }

    @Test
    fun historyMutationsCatchRepositoryExceptionsWithoutCrashingScope() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val sessionRepo = object : QuizSessionRepository by FakeQuizSessionRepository() {
            override suspend fun deleteHistoryEntries(entryIds: Set<String>) {
                throw IllegalStateException("delete boom")
            }

            override suspend fun renameHistoryEntry(entryId: String, newName: String) {
                throw IllegalStateException("rename boom")
            }

            override suspend fun restoreDeletedHistoryEntry(entry: QuizSession) {
                throw IllegalStateException("undo boom")
            }
        }
        val bankRepo = FakeQuestionBankRepository("Cardio").apply {
            failGetQuestionIds = true
        }
        val localContent = FakeLocalContentRepository().apply {
            listDatabasesError = IllegalStateException("list boom")
        }
        val controller = FilterResultsController(
            scope = controllerScope,
            state = MutableStateFlow(FilterUiState.EMPTY),
            activeDatabaseState = FakeActiveDatabaseState(),
            filterStateRepository = FilterStateHolder(),
            questionBankRepository = bankRepo,
            snackbarSink = FakeSnackbarSink(),
            localContentRepository = localContent,
            sessionRepository = sessionRepo,
            markedQuestionsRepository = FakeMarkedQuestionsRepository(),
            ioDispatcher = dispatcher,
        )

        var restoreFailureCalled = false
        var copiedResult: String? = null
        controller.deleteHistoryEntries(setOf("s1"))
        controller.renameHistoryEntry("s1", "New")
        controller.undoHistoryEntries(listOf(sampleSession()))
        controller.restoreHistoryEntry(sampleSession(), onSuccess = {}, onFailure = { restoreFailureCalled = true })
        controller.copyQuestionIdsForHistoryEntries(listOf(sampleSession())) { copiedResult = it }
        advanceUntilIdle()

        assertTrue(restoreFailureCalled)
        assertFalse(controller.isRestoringHistory.value)
        assertEquals("", copiedResult)
        controllerScope.cancel()
    }
}
