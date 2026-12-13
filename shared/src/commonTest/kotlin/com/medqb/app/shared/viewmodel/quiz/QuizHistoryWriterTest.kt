package com.medqb.app.shared.viewmodel.quiz

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.model.AppSettings
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.viewmodel.FakeQuizSessionRepository
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QuizHistoryWriterTest {

    @Test
    fun restoresInitialStateFromLaunchArgsAndPersistsBundleSafeFilters() {
        val handle = SavedStateHandle()
        val filterRepo = FilterStateHolder().apply {
            updateSubjectIds(setOf(1L, 2L))
            updateExcludedSubjectIds(setOf(3L))
            updateStatusFilter(StatusFilter(setOf(QuestionStatus.ANSWERED_INCORRECTLY), StatusScope.LATEST_ATTEMPT))
            updateDifficultyTiers(setOf(DifficultyTier.EASY, DifficultyTier.DIFFICULT))
        }
        val sessionRepo = FakeQuizSessionRepository()
        val writer = QuizHistoryWriter(
            launchArgs = QuizLaunchArgs(
                sessionId = "",
                databaseName = "cardio.db",
                entryName = "My Quiz",
                initialQuestionIndex = 4,
                initialQuestionId = 99L,
                isLoggingEnabled = true,
                sessionMode = SessionMode.MANUAL,
            ),
            savedStateHandle = handle,
            filterStateRepository = filterRepo,
            sessionRepository = sessionRepo,
        )

        val initialState = writer.restoreInitialState(
            AppSettings(
                showMetadata = true,
                fontScalePreference = null,
                isLoggingEnabled = false,
                sessionMode = SessionMode.INSTANT,
            ),
        )
        assertEquals("My Quiz", initialState.entryName)
        assertEquals(4, initialState.currentQuestionIndex)
        assertTrue(initialState.isLoggingEnabled)
        assertEquals(SessionMode.MANUAL, initialState.sessionMode)
        assertTrue(initialState.isLoading)
        assertTrue(writer.isLoggingSettingLocked)
        assertTrue(writer.isSessionModeLocked)
        assertEquals("cardio", writer.expectedDatabaseName)
        assertEquals(99L, writer.currentQuestionId)
        assertTrue(handle.get<Any>(QuizHistoryWriter.KEY_FILTER_SELECTED_SUBJECTS) is LongArray)
        assertTrue(handle.get<Any>(QuizHistoryWriter.KEY_FILTER_DIFFICULTY_TIERS) is String)
    }

    @Test
    fun resetForDifferentDatabaseClearsSessionLocksAndEntryName() {
        val handle = SavedStateHandle()
        val filterRepo = FilterStateHolder().apply { updateSubjectIds(setOf(10L)) }
        val writer = QuizHistoryWriter(
            launchArgs = QuizLaunchArgs(
                sessionId = "sess-a",
                databaseName = "bankA",
                entryName = "Old Quiz",
                initialQuestionId = 5L,
                isLoggingEnabled = false,
                sessionMode = SessionMode.MANUAL,
            ),
            savedStateHandle = handle,
            filterStateRepository = filterRepo,
            sessionRepository = FakeQuizSessionRepository(),
        )

        filterRepo.updateSubjectIds(setOf(20L))
        writer.resetForDifferentDatabase(
            AppSettings(
                showMetadata = true,
                fontScalePreference = null,
                isLoggingEnabled = true,
                sessionMode = SessionMode.INSTANT,
            ),
        )

        assertEquals("", writer.sessionId)
        assertNull(writer.currentQuestionId)
        assertFalse(writer.isLoggingSettingLocked)
        assertFalse(writer.isSessionModeLocked)
        assertEquals(setOf(20L), writer.sessionFilter.selectedSubjectIds)
        assertEquals("", handle.get<String>(QuizHistoryWriter.KEY_ENTRY_NAME))
        assertEquals(true, handle.get<Boolean>(QuizHistoryWriter.KEY_IS_LOGGING_ENABLED))
        assertEquals(SessionMode.INSTANT.name, handle.get<String>(QuizHistoryWriter.KEY_SESSION_MODE))
    }

    @Test
    fun ensureSessionIdAndEnqueueHistoryWriteDelegateToRepositoryAndRespectBlankGuards() {
        val handle = SavedStateHandle()
        val sessionRepo = FakeQuizSessionRepository().apply { nextSessionId = "generated-1" }
        val writer = QuizHistoryWriter(
            launchArgs = QuizLaunchArgs(databaseName = "bank"),
            savedStateHandle = handle,
            filterStateRepository = FilterStateHolder(),
            sessionRepository = sessionRepo,
        )

        // Blank activeDbName does not generate a session ID
        assertEquals("", writer.ensureSessionId("  "))
        assertEquals("", writer.sessionId)

        // Enqueue with blank sessionId is a no-op
        writer.enqueueHistoryWrite(QuizUiState(databaseName = "bank"), questionId = 42L)
        assertTrue(sessionRepo.appended.isEmpty())

        // Non-blank db generates and caches sessionId; subsequent calls reuse it
        val resolved = writer.ensureSessionId("bank")
        assertEquals("generated-1", resolved)
        assertEquals("generated-1", writer.sessionId)
        assertEquals("generated-1", writer.ensureSessionId("other"))

        // Enqueue with blank databaseName is a no-op
        writer.enqueueHistoryWrite(QuizUiState(databaseName = "  "), questionId = 42L)
        assertTrue(sessionRepo.appended.isEmpty())

        val snapshot = QuizUiState(
            databaseName = "bank",
            entryName = "Session",
            currentQuestionIndex = 2,
            isLoggingEnabled = true,
            sessionMode = SessionMode.INSTANT,
        )
        writer.saveFilter(QuestionFilter.create(selectedSubjectIds = setOf(7L)))
        writer.enqueueHistoryWrite(snapshot, questionId = 42L)

        assertEquals("generated-1", sessionRepo.lastAppendedSessionId)
        assertEquals(42L, sessionRepo.lastAppendedQuestionId)
        assertEquals(2, sessionRepo.lastAppendedQuestionIndex)
        assertEquals(setOf(7L), sessionRepo.lastAppendedSubjectIds)
    }

    @Test
    fun doctorAvatarSeedRestoresDeterministicallyFromSessionIdAndDiffersAcrossSessions() {
        assertEquals(0L, doctorAvatarSeedForSession(""))
        assertEquals(0L, doctorAvatarSeedForSession("   "))

        val writerA = QuizHistoryWriter(
            launchArgs = QuizLaunchArgs(sessionId = "cardio-1000-a1b2", databaseName = "cardio"),
            savedStateHandle = SavedStateHandle(),
            filterStateRepository = FilterStateHolder(),
            sessionRepository = FakeQuizSessionRepository(),
        )
        val writerB = QuizHistoryWriter(
            launchArgs = QuizLaunchArgs(sessionId = "cardio-1000-c3d4", databaseName = "cardio"),
            savedStateHandle = SavedStateHandle(),
            filterStateRepository = FilterStateHolder(),
            sessionRepository = FakeQuizSessionRepository(),
        )

        val settings = AppSettings(
            showMetadata = true,
            fontScalePreference = null,
            isLoggingEnabled = false,
            sessionMode = SessionMode.INSTANT,
        )
        val stateA = writerA.restoreInitialState(settings)
        val stateB = writerB.restoreInitialState(settings)

        assertNotEquals(0L, stateA.doctorAvatarSeed)
        assertEquals(stateA.doctorAvatarSeed, doctorAvatarSeedForSession("cardio-1000-a1b2"))
        assertNotEquals(stateA.doctorAvatarSeed, stateB.doctorAvatarSeed)
    }
}
