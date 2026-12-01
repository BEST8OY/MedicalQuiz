package com.medqb.app.shared.di

import com.medqb.app.shared.domain.SnackbarDispatcher
import com.medqb.app.shared.domain.SnackbarSink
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
import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.MediaContentGateway
import com.medqb.app.shared.domain.repository.MediaDescriptionRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.orchestration.AppHistoryCoordinator
import com.medqb.app.shared.orchestration.AppStartupCoordinator
import com.medqb.app.shared.orchestration.MediaNavigationCoordinator
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@ContributesTo(AppScope::class)
@BindingContainer
interface DomainBindings {

    @Binds
    fun bindSnackbarSink(impl: SnackbarDispatcher): SnackbarSink

    @Binds
    fun bindDatabaseCatalogGateway(impl: AppStartupCoordinator): DatabaseCatalogGateway

    @Binds
    fun bindHistoryOperationsGateway(impl: AppHistoryCoordinator): HistoryOperationsGateway

    @Binds
    fun bindMediaContentGateway(impl: MediaNavigationCoordinator): MediaContentGateway

    companion object {
        @Provides
        @SingleIn(AppScope::class)
        fun provideSnackbarDispatcher(): SnackbarDispatcher = SnackbarDispatcher()

        @Provides
        fun provideLoadQuestionUseCase(
            questionBankRepository: QuestionBankRepository,
            textHighlightsRepository: TextHighlightsRepository,
            markedQuestionsRepository: MarkedQuestionsRepository,
        ): LoadQuestionUseCase = LoadQuestionUseCase(
            questionBankRepository = questionBankRepository,
            textHighlightsRepository = textHighlightsRepository,
            markedQuestionsRepository = markedQuestionsRepository,
        )

        @Provides
        fun provideLoadFilteredQuestionsUseCase(
            questionBankRepository: QuestionBankRepository,
            markedQuestionsRepository: MarkedQuestionsRepository,
        ): LoadFilteredQuestionsUseCase = LoadFilteredQuestionsUseCase(
            questionBankRepository = questionBankRepository,
            markedQuestionsRepository = markedQuestionsRepository,
        )

        @Provides
        fun provideSubmitAnswerUseCase(
            questionBankRepository: QuestionBankRepository,
        ): SubmitAnswerUseCase = SubmitAnswerUseCase(questionBankRepository)

        @Provides
        fun provideClearQuestionLogUseCase(
            questionBankRepository: QuestionBankRepository,
        ): ClearQuestionLogUseCase = ClearQuestionLogUseCase(questionBankRepository)

        @Provides
        fun provideRestoreQuizSessionUseCase(
            sessionRepository: QuizSessionRepository,
        ): RestoreQuizSessionUseCase = RestoreQuizSessionUseCase(sessionRepository)

        @Provides
        fun provideRecordHistoryUseCase(
            sessionRepository: QuizSessionRepository,
        ): RecordHistoryUseCase = RecordHistoryUseCase(sessionRepository)

        @Provides
        fun provideToggleMarkUseCase(
            markedQuestionsRepository: MarkedQuestionsRepository,
        ): ToggleMarkUseCase = ToggleMarkUseCase(markedQuestionsRepository)

        @Provides
        fun provideAddHighlightUseCase(
            textHighlightsRepository: TextHighlightsRepository,
        ): AddHighlightUseCase = AddHighlightUseCase(textHighlightsRepository)

        @Provides
        fun provideRemoveHighlightUseCase(
            textHighlightsRepository: TextHighlightsRepository,
        ): RemoveHighlightUseCase = RemoveHighlightUseCase(textHighlightsRepository)

        @Provides
        fun provideChangeHighlightColorUseCase(
            textHighlightsRepository: TextHighlightsRepository,
        ): ChangeHighlightColorUseCase = ChangeHighlightColorUseCase(textHighlightsRepository)

        @Provides
        fun provideApplyFiltersUseCase(
            questionBankRepository: QuestionBankRepository,
        ): ApplyFiltersUseCase = ApplyFiltersUseCase(questionBankRepository)

        @Provides
        fun provideNormalizeSystemSelectionUseCase(
            questionBankRepository: QuestionBankRepository,
        ): NormalizeSystemSelectionUseCase = NormalizeSystemSelectionUseCase(questionBankRepository)

        @Provides
        fun provideObserveSettingsUseCase(
            settingsRepository: SettingsRepository,
        ): ObserveSettingsUseCase = ObserveSettingsUseCase(settingsRepository)

        @Provides
        fun provideUpdateSettingUseCase(
            settingsRepository: SettingsRepository,
        ): UpdateSettingUseCase = UpdateSettingUseCase(settingsRepository)

        @Provides
        fun provideResolveMediaDescriptionUseCase(
            mediaDescriptionRepository: MediaDescriptionRepository,
        ): ResolveMediaDescriptionUseCase = ResolveMediaDescriptionUseCase(mediaDescriptionRepository)
    }
}
