package com.medqb.app.shared.domain.question

import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.TextHighlight
import com.medqb.app.shared.viewmodel.FakeMarkedQuestionsRepository
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import com.medqb.app.shared.viewmodel.FakeTextHighlightsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

class LoadQuestionUseCaseTest {

    @Test
    fun invokeWithInactiveDbReturnsEmptyDetails() = runTest {
        val repo = FakeTextHighlightsRepository()
        val markedRepo = FakeMarkedQuestionsRepository()
        val questionBankRepo = FakeQuestionBankRepository(activeDbName = null)
        val useCase = LoadQuestionUseCase(questionBankRepo, repo, markedRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            isLoggingEnabled = true,
        )

        assertNull(result.question)
        assertTrue(result.answers.isEmpty())
        assertNull(result.performance)
        assertNull(result.correctAnswerId)
        assertFalse(result.isMarked)
    }

    @Test
    fun invokeSplitsQuestionAndExplanationHighlightsAndLoadsMark() = runTest {
        val repo = FakeTextHighlightsRepository().apply {
            seedHighlights(
                dbName = "bank",
                questionId = 1L,
                highlights = listOf(
                    TextHighlight(1, "bank", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Hello", HighlightColor.YELLOW, 0),
                    TextHighlight(2, "bank", 1L, HighlightSection.EXPLANATION, "p:0", 0, 4, "Expl", HighlightColor.GREEN, 0),
                )
            )
        }
        val markedRepo = FakeMarkedQuestionsRepository().apply {
            seedMarked("bank", 1L)
        }
        val questionBankRepo = FakeQuestionBankRepository("bank")
        val useCase = LoadQuestionUseCase(questionBankRepo, repo, markedRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            isLoggingEnabled = true,
        )

        assertNotNull(result.question)
        assertEquals(1, result.questionHighlights.size)
        assertEquals(1L, result.questionHighlights.first().id)
        assertEquals(1, result.explanationHighlights.size)
        assertEquals(2L, result.explanationHighlights.first().id)
        assertTrue(result.isMarked)
    }

    @Test
    fun highlightRepositoryFailureDegradesGracefully() = runTest {
        val throwingRepo = object : TextHighlightsRepository {
            override suspend fun getHighlightsForQuestion(dbName: String, questionId: Long): List<TextHighlight> {
                throw RuntimeException("Database locked")
            }
            override suspend fun addHighlight(dbName: String, questionId: Long, section: HighlightSection, blockKey: String, startOffset: Int, endOffset: Int, highlightedText: String, color: HighlightColor) = emptyList<TextHighlight>()
            override suspend fun removeHighlight(dbName: String, questionId: Long, highlightId: Long) = emptyList<TextHighlight>()
            override suspend fun updateHighlightColor(dbName: String, questionId: Long, highlightId: Long, color: HighlightColor) = emptyList<TextHighlight>()
        }
        val markedRepo = FakeMarkedQuestionsRepository().apply {
            seedMarked("bank", 1L)
        }
        val questionBankRepo = FakeQuestionBankRepository("bank")
        val useCase = LoadQuestionUseCase(questionBankRepo, throwingRepo, markedRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            isLoggingEnabled = true,
        )

        assertNotNull(result.question)
        assertTrue(result.questionHighlights.isEmpty())
        assertTrue(result.explanationHighlights.isEmpty())
        assertTrue(result.isMarked)
    }

    @Test
    fun markedRepositoryFailureDegradesGracefully() = runTest {
        val repo = FakeTextHighlightsRepository()
        val throwingMarkedRepo = FakeMarkedQuestionsRepository().apply {
            failReads = true
        }
        val questionBankRepo = FakeQuestionBankRepository("bank")
        val useCase = LoadQuestionUseCase(questionBankRepo, repo, throwingMarkedRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 1L,
            isLoggingEnabled = true,
        )

        assertNotNull(result.question)
        assertFalse(result.isMarked)
    }

    @Test
    fun nonExistentQuestionIdClearsPerformance() = runTest {
        val repo = FakeTextHighlightsRepository()
        val markedRepo = FakeMarkedQuestionsRepository()
        val questionBankRepo = FakeQuestionBankRepository("bank")
        val useCase = LoadQuestionUseCase(questionBankRepo, repo, markedRepo)

        val result = useCase(
            dbName = "bank",
            questionId = 999L, // question does not exist in FakeDatabaseProvider
            isLoggingEnabled = true,
        )

        assertNull(result.question)
        assertNull(result.performance)
        assertFalse(result.isMarked)
    }
}
