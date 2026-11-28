package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection

class AddHighlightUseCase(
    private val textHighlightsRepository: TextHighlightsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        section: HighlightSection,
        blockKey: String,
        startOffset: Int,
        endOffset: Int,
        highlightedText: String,
        color: HighlightColor = HighlightColor.YELLOW,
    ): SectionedHighlights = SectionedHighlights.from(
        textHighlightsRepository.addHighlight(
            dbName = dbName,
            questionId = questionId,
            section = section,
            blockKey = blockKey,
            startOffset = startOffset,
            endOffset = endOffset,
            highlightedText = highlightedText,
            color = color,
        ),
    )
}
