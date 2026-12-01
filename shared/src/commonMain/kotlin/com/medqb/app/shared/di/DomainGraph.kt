package com.medqb.app.shared.di

import com.medqb.app.shared.domain.SnackbarDispatcher
import com.medqb.app.shared.domain.filter.ApplyFiltersUseCase
import com.medqb.app.shared.domain.filter.NormalizeSystemSelectionUseCase
import com.medqb.app.shared.domain.highlight.AddHighlightUseCase
import com.medqb.app.shared.domain.highlight.ChangeHighlightColorUseCase
import com.medqb.app.shared.domain.highlight.RemoveHighlightUseCase
import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.domain.media.ResolveMediaDescriptionUseCase
import com.medqb.app.shared.domain.question.LoadFilteredQuestionsUseCase
import com.medqb.app.shared.domain.question.LoadQuestionUseCase
import com.medqb.app.shared.domain.quiz.ClearQuestionLogUseCase
import com.medqb.app.shared.domain.quiz.RecordHistoryUseCase
import com.medqb.app.shared.domain.quiz.RestoreQuizSessionUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase

/**
 * Domain-layer graph contract exposing [SnackbarDispatcher] and all domain use cases.
 */
interface DomainGraph {
    val snackbarDispatcher: SnackbarDispatcher
    val applyFiltersUseCase: ApplyFiltersUseCase
    val normalizeSystemSelectionUseCase: NormalizeSystemSelectionUseCase
    val loadQuestionUseCase: LoadQuestionUseCase
    val loadFilteredQuestionsUseCase: LoadFilteredQuestionsUseCase
    val submitAnswerUseCase: SubmitAnswerUseCase
    val clearQuestionLogUseCase: ClearQuestionLogUseCase
    val restoreQuizSessionUseCase: RestoreQuizSessionUseCase
    val recordHistoryUseCase: RecordHistoryUseCase
    val toggleMarkUseCase: ToggleMarkUseCase
    val addHighlightUseCase: AddHighlightUseCase
    val removeHighlightUseCase: RemoveHighlightUseCase
    val changeHighlightColorUseCase: ChangeHighlightColorUseCase
    val observeSettingsUseCase: ObserveSettingsUseCase
    val updateSettingUseCase: UpdateSettingUseCase
    val resolveMediaDescriptionUseCase: ResolveMediaDescriptionUseCase
}
