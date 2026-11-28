package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.TextHighlight

data class SectionedHighlights(
    val questionHighlights: List<TextHighlight>,
    val explanationHighlights: List<TextHighlight>,
) {
    companion object {
        val EMPTY = SectionedHighlights(emptyList(), emptyList())

        fun from(highlights: List<TextHighlight>): SectionedHighlights = SectionedHighlights(
            questionHighlights = highlights.filter { it.section == HighlightSection.QUESTION },
            explanationHighlights = highlights.filter { it.section == HighlightSection.EXPLANATION },
        )
    }
}
