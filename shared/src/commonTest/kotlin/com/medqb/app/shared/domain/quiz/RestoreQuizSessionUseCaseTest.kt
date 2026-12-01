package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.viewmodel.FakeQuizSessionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

class RestoreQuizSessionUseCaseTest {

    @Test
    fun returnsNullForBlankOrMissingSession() = runTest {
        val sessionRepo = FakeQuizSessionRepository()
        val useCase = RestoreQuizSessionUseCase(sessionRepo)

        assertNull(useCase(""))
        assertNull(useCase("   "))
        assertNull(useCase("nonexistent"))
    }

    @Test
    fun restoresSanitizedFilterAndQuestionId() = runTest {
        val status = StatusFilter(setOf(QuestionStatus.ANSWERED_INCORRECTLY), StatusScope.LATEST_ATTEMPT)
        val sessionRepo = FakeQuizSessionRepository().apply {
            restorableEntries["sess-1"] = QuizSession(
                id = "sess-1",
                databaseName = "bank",
                selectedSubjectIds = listOf(1L, 2L),
                excludedSubjectIds = listOf(2L, 3L), // 2L overlaps -> sanitized out
                selectedSystemIds = listOf(10L),
                excludedSystemIds = listOf(10L, 20L), // 10L overlaps -> sanitized out
                statusFilter = status,
                currentQuestionIndex = 4,
                currentQuestionId = 99L,
                selectedDifficultyTiers = setOf(DifficultyTier.DIFFICULT),
            )
        }
        val useCase = RestoreQuizSessionUseCase(sessionRepo)

        val restored = useCase("sess-1")
        assertNotNull(restored)
        assertEquals(setOf(1L, 2L), restored.filter.selectedSubjectIds)
        assertEquals(setOf(3L), restored.filter.excludedSubjectIds)
        assertEquals(setOf(10L), restored.filter.selectedSystemIds)
        assertEquals(setOf(20L), restored.filter.excludedSystemIds)
        assertEquals(status, restored.filter.statusFilter)
        assertEquals(setOf(DifficultyTier.DIFFICULT), restored.filter.selectedDifficultyTiers)
        assertEquals(99L, restored.currentQuestionId)
    }

    @Test
    fun repositoryExceptionPropagates() = runTest {
        val failingRepo = object : QuizSessionRepository {
            override val historyEntries = MutableStateFlow<List<QuizSession>>(emptyList())
            override suspend fun listHistory() = emptyList<QuizSession>()
            override suspend fun appendToHistory(
                databaseName: String,
                selectedSubjectIds: Set<Long>,
                excludedSubjectIds: Set<Long>,
                selectedSystemIds: Set<Long>,
                excludedSystemIds: Set<Long>,
                statusFilter: StatusFilter,
                currentQuestionIndex: Int,
                currentQuestionId: Long?,
                isLoggingEnabled: Boolean,
                submissionMode: SubmissionMode,
                currentSessionId: String,
                entryName: String,
                selectedDifficultyTiers: Set<DifficultyTier>,
            ) = ""

            override fun enqueueHistoryUpdate(
                databaseName: String,
                selectedSubjectIds: Set<Long>,
                excludedSubjectIds: Set<Long>,
                selectedSystemIds: Set<Long>,
                excludedSystemIds: Set<Long>,
                statusFilter: StatusFilter,
                currentQuestionIndex: Int,
                currentQuestionId: Long?,
                isLoggingEnabled: Boolean,
                submissionMode: SubmissionMode,
                currentSessionId: String,
                entryName: String,
                selectedDifficultyTiers: Set<DifficultyTier>,
            ) = Unit

            override suspend fun deleteHistoryEntries(entryIds: Set<String>) = Unit
            override suspend fun renameHistoryEntry(entryId: String, newName: String) = Unit
            override suspend fun restoreDeletedHistoryEntry(entry: QuizSession) = Unit
            override suspend fun restoreHistoryEntry(entryId: String): QuizSession? =
                throw IllegalStateException("restore failed")
        }

        assertFailsWith<IllegalStateException> {
            RestoreQuizSessionUseCase(failingRepo)("sess-1")
        }
    }
}
