package com.medqb.app.shared.domain.highlight

import com.medqb.app.shared.domain.repository.TextHighlightsRepository

class RemoveHighlightUseCase(
    private val textHighlightsRepository: TextHighlightsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        highlightId: Long,
    ): SectionedHighlights = SectionedHighlights.from(
        textHighlightsRepository.removeHighlight(
            dbName = dbName,
            questionId = questionId,
            highlightId = highlightId,
        ),
    )
}
