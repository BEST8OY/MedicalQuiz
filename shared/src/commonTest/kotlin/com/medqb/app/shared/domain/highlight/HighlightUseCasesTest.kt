package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.TextHighlight
import com.medqb.app.shared.viewmodel.FakeTextHighlightsRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class HighlightUseCasesTest {

    @Test
    fun addHighlightPartitionsQuestionAndExplanationHighlights() = runTest {
        val repo = FakeTextHighlightsRepository()
        val addUseCase = AddHighlightUseCase(repo)

        val afterQuestion = addUseCase(
            dbName = "bank",
            questionId = 1L,
            section = HighlightSection.QUESTION,
            blockKey = "p:0",
            startOffset = 0,
            endOffset = 5,
            highlightedText = "Alpha",
            color = HighlightColor.YELLOW,
        )
        assertEquals(1, afterQuestion.questionHighlights.size)
        assertTrue(afterQuestion.explanationHighlights.isEmpty())

        val afterExplanation = addUseCase(
            dbName = "bank",
            questionId = 1L,
            section = HighlightSection.EXPLANATION,
            blockKey = "p:0",
            startOffset = 0,
            endOffset = 4,
            highlightedText = "Beta",
            color = HighlightColor.GREEN,
        )
        assertEquals(1, afterExplanation.questionHighlights.size)
        assertEquals(1, afterExplanation.explanationHighlights.size)
        assertEquals("Alpha", afterExplanation.questionHighlights.single().highlightedText)
        assertEquals("Beta", afterExplanation.explanationHighlights.single().highlightedText)
    }

    @Test
    fun changeHighlightColorUpdatesColorAndPreservesPartitioning() = runTest {
        val repo = FakeTextHighlightsRepository()
        val addUseCase = AddHighlightUseCase(repo)
        val colorUseCase = ChangeHighlightColorUseCase(repo)

        val added = addUseCase(
            dbName = "bank",
            questionId = 1L,
            section = HighlightSection.QUESTION,
            blockKey = "p:0",
            startOffset = 0,
            endOffset = 5,
            highlightedText = "Alpha",
            color = HighlightColor.YELLOW,
        )
        val highlightId = added.questionHighlights.single().id

        val updated = colorUseCase(
            dbName = "bank",
            questionId = 1L,
            highlightId = highlightId,
            color = HighlightColor.BLUE,
        )
        assertEquals(HighlightColor.BLUE, updated.questionHighlights.single().color)
        assertTrue(updated.explanationHighlights.isEmpty())
    }

    @Test
    fun removeHighlightDeletesTargetAndKeepsOtherSection() = runTest {
        val repo = FakeTextHighlightsRepository()
        val addUseCase = AddHighlightUseCase(repo)
        val removeUseCase = RemoveHighlightUseCase(repo)

        val qAdded = addUseCase("bank", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Alpha", HighlightColor.YELLOW)
        addUseCase("bank", 1L, HighlightSection.EXPLANATION, "p:0", 0, 4, "Beta", HighlightColor.GREEN)

        val afterRemove = removeUseCase(
            dbName = "bank",
            questionId = 1L,
            highlightId = qAdded.questionHighlights.single().id,
        )
        assertTrue(afterRemove.questionHighlights.isEmpty())
        assertEquals(1, afterRemove.explanationHighlights.size)
    }

    @Test
    fun repositoryExceptionPropagatesWithoutSwallowing() = runTest {
        val failingRepo = object : TextHighlightsRepository {
            override suspend fun getHighlightsForQuestion(dbName: String, questionId: Long) = emptyList<TextHighlight>()
            override suspend fun addHighlight(
                dbName: String,
                questionId: Long,
                section: HighlightSection,
                blockKey: String,
                startOffset: Int,
                endOffset: Int,
                highlightedText: String,
                color: HighlightColor,
            ): List<TextHighlight> = throw IllegalStateException("add failed")

            override suspend fun removeHighlight(dbName: String, questionId: Long, highlightId: Long): List<TextHighlight> =
                throw IllegalStateException("remove failed")

            override suspend fun updateHighlightColor(
                dbName: String,
                questionId: Long,
                highlightId: Long,
                color: HighlightColor,
            ): List<TextHighlight> = throw IllegalStateException("color failed")
        }

        assertFailsWith<IllegalStateException> {
            AddHighlightUseCase(failingRepo)("bank", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Alpha")
        }
        assertFailsWith<IllegalStateException> {
            RemoveHighlightUseCase(failingRepo)("bank", 1L, 10L)
        }
        assertFailsWith<IllegalStateException> {
            ChangeHighlightColorUseCase(failingRepo)("bank", 1L, 10L, HighlightColor.PINK)
        }
    }

    @Test
    fun cancellationExceptionPropagatesFromAllHighlightUseCases() = runTest {
        val cancellingRepo = object : TextHighlightsRepository {
            override suspend fun getHighlightsForQuestion(dbName: String, questionId: Long) = emptyList<TextHighlight>()
            override suspend fun addHighlight(
                dbName: String,
                questionId: Long,
                section: HighlightSection,
                blockKey: String,
                startOffset: Int,
                endOffset: Int,
                highlightedText: String,
                color: HighlightColor,
            ): List<TextHighlight> = throw CancellationException("cancelled")

            override suspend fun removeHighlight(dbName: String, questionId: Long, highlightId: Long): List<TextHighlight> =
                throw CancellationException("cancelled")

            override suspend fun updateHighlightColor(
                dbName: String,
                questionId: Long,
                highlightId: Long,
                color: HighlightColor,
            ): List<TextHighlight> = throw CancellationException("cancelled")
        }

        assertFailsWith<CancellationException> {
            AddHighlightUseCase(cancellingRepo)("bank", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Alpha")
        }
        assertFailsWith<CancellationException> {
            RemoveHighlightUseCase(cancellingRepo)("bank", 1L, 10L)
        }
        assertFailsWith<CancellationException> {
            ChangeHighlightColorUseCase(cancellingRepo)("bank", 1L, 10L, HighlightColor.BLUE)
        }
    }

    @Test
    fun blankDbNameDelegatesAndMapsEmptyResultCleanly() = runTest {
        val recordedDbNames = mutableListOf<String>()
        val blankSafeRepo = object : TextHighlightsRepository {
            override suspend fun getHighlightsForQuestion(dbName: String, questionId: Long) = emptyList<TextHighlight>()
            override suspend fun addHighlight(
                dbName: String,
                questionId: Long,
                section: HighlightSection,
                blockKey: String,
                startOffset: Int,
                endOffset: Int,
                highlightedText: String,
                color: HighlightColor,
            ): List<TextHighlight> {
                recordedDbNames += dbName
                return if (dbName.isBlank()) emptyList() else error("unexpected")
            }

            override suspend fun removeHighlight(dbName: String, questionId: Long, highlightId: Long): List<TextHighlight> {
                recordedDbNames += dbName
                return if (dbName.isBlank()) emptyList() else error("unexpected")
            }

            override suspend fun updateHighlightColor(
                dbName: String,
                questionId: Long,
                highlightId: Long,
                color: HighlightColor,
            ): List<TextHighlight> {
                recordedDbNames += dbName
                return if (dbName.isBlank()) emptyList() else error("unexpected")
            }
        }

        assertEquals(
            SectionedHighlights.EMPTY,
            AddHighlightUseCase(blankSafeRepo)(" ", 1L, HighlightSection.QUESTION, "p:0", 0, 5, "Alpha"),
        )
        assertEquals(SectionedHighlights.EMPTY, RemoveHighlightUseCase(blankSafeRepo)("", 1L, 1L))
        assertEquals(SectionedHighlights.EMPTY, ChangeHighlightColorUseCase(blankSafeRepo)("  ", 1L, 1L, HighlightColor.GREEN))
        assertEquals(listOf(" ", "", "  "), recordedDbNames)
    }
}
