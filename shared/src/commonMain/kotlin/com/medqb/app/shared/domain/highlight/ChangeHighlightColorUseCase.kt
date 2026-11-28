package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.model.HighlightColor

class ChangeHighlightColorUseCase(
    private val textHighlightsRepository: TextHighlightsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        highlightId: Long,
        color: HighlightColor,
    ): SectionedHighlights = SectionedHighlights.from(
        textHighlightsRepository.updateHighlightColor(
            dbName = dbName,
            questionId = questionId,
            highlightId = highlightId,
            color = color,
        ),
    )
}
