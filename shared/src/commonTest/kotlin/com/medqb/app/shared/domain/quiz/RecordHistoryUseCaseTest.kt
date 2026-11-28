package com.medqb.app.shared.domain.quiz

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.viewmodel.FakeQuizSessionRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RecordHistoryUseCaseTest {

    @Test
    fun ensureSessionIdPreservesExistingOrGeneratesForValidDatabase() {
        val repo = FakeQuizSessionRepository().apply { nextSessionId = "generated-1" }
        val useCase = RecordHistoryUseCase(repo)

        assertEquals("existing-1", useCase.ensureSessionId("existing-1", "bank"))
        assertEquals("", useCase.ensureSessionId("", "  "))
        assertEquals("generated-1", useCase.ensureSessionId("", "bank"))
    }

    @Test
    fun enqueueUpdateSkipsBlankSessionOrDatabaseAndOtherwiseForwardsFilter() {
        val repo = FakeQuizSessionRepository()
        val useCase = RecordHistoryUseCase(repo)

        assertFalse(
            useCase.enqueueUpdate(
                sessionId = "",
                databaseName = "bank",
                filter = QuestionFilter.EMPTY,
                currentQuestionIndex = 0,
                currentQuestionId = 1L,
                isLoggingEnabled = true,
                submissionMode = SubmissionMode.INSTANT,
                entryName = "",
            ),
        )
        assertFalse(
            useCase.enqueueUpdate(
                sessionId = "s1",
                databaseName = " ",
                filter = QuestionFilter.EMPTY,
                currentQuestionIndex = 0,
                currentQuestionId = 1L,
                isLoggingEnabled = true,
                submissionMode = SubmissionMode.INSTANT,
                entryName = "",
            ),
        )
        assertTrue(repo.appendedCalls.isEmpty())

        val status = StatusFilter(setOf(QuestionStatus.MARKED), StatusScope.ALL_ATTEMPTS)
        val filter = QuestionFilter.create(
            selectedSubjectIds = setOf(1L),
            excludedSubjectIds = setOf(2L),
            selectedSystemIds = setOf(3L),
            excludedSystemIds = setOf(4L),
            statusFilter = status,
            selectedDifficultyTiers = setOf(DifficultyTier.EASY),
        )

        val enqueued = useCase.enqueueUpdate(
            sessionId = "s1",
            databaseName = "bank",
            filter = filter,
            currentQuestionIndex = 5,
            currentQuestionId = 42L,
            isLoggingEnabled = false,
            submissionMode = SubmissionMode.MANUAL,
            entryName = "Cardio Review",
        )

        assertTrue(enqueued)
        val recorded = repo.appendedCalls.single()
        assertEquals("s1", recorded.id)
        assertEquals("bank", recorded.databaseName)
        assertEquals(listOf(1L), recorded.selectedSubjectIds)
        assertEquals(listOf(2L), recorded.excludedSubjectIds)
        assertEquals(listOf(3L), recorded.selectedSystemIds)
        assertEquals(listOf(4L), recorded.excludedSystemIds)
        assertEquals(status, recorded.statusFilter)
        assertEquals(setOf(DifficultyTier.EASY), recorded.selectedDifficultyTiers)
        assertEquals(5, recorded.currentQuestionIndex)
        assertEquals(42L, recorded.currentQuestionId)
        assertFalse(recorded.isLoggingEnabled)
        assertEquals(SubmissionMode.MANUAL, recorded.submissionMode)
        assertEquals("Cardio Review", recorded.entryName)
    }
}
