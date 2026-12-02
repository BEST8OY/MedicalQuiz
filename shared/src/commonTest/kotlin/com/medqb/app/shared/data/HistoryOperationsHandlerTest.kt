package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import com.medqb.app.shared.viewmodel.FakeQuizSessionRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryOperationsHandlerTest {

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
    fun restoreHistoryEntryChecksDatabaseAvailabilityAndSessionPresence() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val sessionRepo = FakeQuizSessionRepository()
        val localContent = FakeLocalContentRepository(databases = listOf("Cardio.db"))
        val handler = HistoryOperationsHandler(
            sessionRepository = sessionRepo,
            localContentRepository = localContent,
            questionBankRepository = FakeQuestionBankRepository("Cardio"),
            ioDispatcher = dispatcher,
        )

        val missingDbEntry = sampleSession(id = "s-missing-db", databaseName = "Renal.db")
        assertNull(handler.restoreHistoryEntry(missingDbEntry))

        val missingSessionEntry = sampleSession(id = "s-missing", databaseName = "Cardio")
        assertNull(handler.restoreHistoryEntry(missingSessionEntry))

        sessionRepo.restorableEntries["sess-1"] = sampleSession(id = "sess-1", databaseName = "Cardio")
        assertEquals("Cardio.db", handler.restoreHistoryEntry(sampleSession(id = "sess-1", databaseName = "Cardio")))
    }

    @Test
    fun deleteAndRenameDelegateOnlyWhenApplicable() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val deletedCalls = mutableListOf<Set<String>>()
        val renamedCalls = mutableListOf<Pair<String, String>>()
        val sessionRepo = object : QuizSessionRepository by FakeQuizSessionRepository() {
            override suspend fun deleteHistoryEntries(entryIds: Set<String>) {
                deletedCalls += entryIds
            }

            override suspend fun renameHistoryEntry(entryId: String, newName: String) {
                renamedCalls += entryId to newName
            }
        }
        val handler = HistoryOperationsHandler(
            sessionRepository = sessionRepo,
            localContentRepository = FakeLocalContentRepository(),
            questionBankRepository = FakeQuestionBankRepository(),
            ioDispatcher = dispatcher,
        )

        handler.deleteHistoryEntries(emptySet())
        assertEquals(emptyList(), deletedCalls)

        handler.deleteHistoryEntries(setOf("a", "b"))
        assertEquals(listOf(setOf("a", "b")), deletedCalls)

        handler.renameHistoryEntry("a", "Renamed")
        assertEquals(listOf("a" to "Renamed"), renamedCalls)
    }

    @Test
    fun getQuestionIdsForHistoryEntriesFiltersByActiveDbSkipsBlankAndFormatsLines() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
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
        val handler = HistoryOperationsHandler(
            sessionRepository = FakeQuizSessionRepository(),
            localContentRepository = FakeLocalContentRepository(),
            questionBankRepository = bankRepo,
            ioDispatcher = dispatcher,
        )

        val entries = listOf(
            sampleSession(id = "blank", databaseName = "  "),
            sampleSession(id = "other", databaseName = "Renal.db"),
            sampleSession(id = "match", databaseName = "Cardio.db"),
        )
        val result = handler.getQuestionIdsForHistoryEntries(entries)

        assertEquals(setOf(DifficultyTier.EASY), capturedDifficulty)
        assertEquals("101\n102\n", result)
    }
}
