package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.TextHighlight
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SectionedHighlightsTest {

    private fun sampleHighlight(
        id: Long,
        section: HighlightSection,
    ) = TextHighlight(
        id = id,
        dbName = "Cardio",
        questionId = 10L,
        section = section,
        blockKey = "p:0",
        startOffset = 0,
        endOffset = 4,
        highlightedText = "text-$id",
        color = HighlightColor.YELLOW,
        createdAt = id,
    )

    @Test
    fun emptyConstantHasEmptyListsAndFromEmptyListReturnsEmpty() {
        assertTrue(SectionedHighlights.EMPTY.questionHighlights.isEmpty())
        assertTrue(SectionedHighlights.EMPTY.explanationHighlights.isEmpty())
        assertEquals(SectionedHighlights.EMPTY, SectionedHighlights.from(emptyList()))
    }

    @Test
    fun fromPartitionsQuestionAndExplanationHighlightsPreservingRelativeOrder() {
        val q1 = sampleHighlight(1L, HighlightSection.QUESTION)
        val q2 = sampleHighlight(2L, HighlightSection.QUESTION)
        val e1 = sampleHighlight(3L, HighlightSection.EXPLANATION)
        val e2 = sampleHighlight(4L, HighlightSection.EXPLANATION)

        val questionOnly = SectionedHighlights.from(listOf(q1, q2))
        assertEquals(listOf(q1, q2), questionOnly.questionHighlights)
        assertTrue(questionOnly.explanationHighlights.isEmpty())

        val explanationOnly = SectionedHighlights.from(listOf(e1, e2))
        assertTrue(explanationOnly.questionHighlights.isEmpty())
        assertEquals(listOf(e1, e2), explanationOnly.explanationHighlights)

        val mixed = SectionedHighlights.from(listOf(q1, e1, q2, e2))
        assertEquals(listOf(q1, q2), mixed.questionHighlights)
        assertEquals(listOf(e1, e2), mixed.explanationHighlights)
    }
}
