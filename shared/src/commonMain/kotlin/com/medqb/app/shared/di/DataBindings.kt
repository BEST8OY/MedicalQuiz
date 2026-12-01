package com.medqb.app.shared.di

import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.DatabaseLifecycleRepositoryImpl
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.data.LocalContentRepositoryImpl
import com.medqb.app.shared.data.MarkedQuestionsRepositoryImpl
import com.medqb.app.shared.data.MediaDescriptionRepositoryImpl
import com.medqb.app.shared.data.QuizSessionRepositoryImpl
import com.medqb.app.shared.data.QuestionBankRepositoryImpl
import com.medqb.app.shared.data.SettingsRepositoryImpl
import com.medqb.app.shared.data.TextHighlightsRepositoryImpl
import com.medqb.app.shared.data.UserDataManager
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.MediaDescriptionRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@ContributesTo(AppScope::class)
@BindingContainer
interface DataBindings {
    @Binds
    fun bindActiveDatabaseState(impl: ActiveDatabaseHolder): ActiveDatabaseState

    @Binds
    fun bindFilterStateRepository(impl: FilterStateHolder): FilterStateRepository

    companion object {
        @Provides
        @SingleIn(AppScope::class)
        fun provideActiveDatabaseHolder(): ActiveDatabaseHolder = ActiveDatabaseHolder()

        @Provides
        @SingleIn(AppScope::class)
        fun provideFilterStateHolder(): FilterStateHolder = FilterStateHolder()

        @Provides
        @SingleIn(AppScope::class)
        fun provideUserDataManager(): UserDataManager = UserDataManager()

        @Provides
        @SingleIn(AppScope::class)
        fun provideSettingsRepository(): SettingsRepository = SettingsRepositoryImpl()

        @Provides
        @SingleIn(AppScope::class)
        fun provideQuizSessionRepository(
            userDataManager: UserDataManager,
        ): QuizSessionRepository = QuizSessionRepositoryImpl(userDataManager)

        @Provides
        @SingleIn(AppScope::class)
        fun provideTextHighlightsRepository(
            userDataManager: UserDataManager,
        ): TextHighlightsRepository = TextHighlightsRepositoryImpl(userDataManager)

        @Provides
        @SingleIn(AppScope::class)
        fun provideMarkedQuestionsRepository(
            userDataManager: UserDataManager,
        ): MarkedQuestionsRepository = MarkedQuestionsRepositoryImpl(userDataManager)

        @Provides
        @SingleIn(AppScope::class)
        fun provideMediaDescriptionRepository(): MediaDescriptionRepository =
            MediaDescriptionRepositoryImpl()

        @Provides
        @SingleIn(AppScope::class)
        fun provideLocalContentRepository(): LocalContentRepository =
            LocalContentRepositoryImpl()

        @Provides
        @SingleIn(AppScope::class)
        fun provideQuestionBankRepository(
            activeDatabaseHolder: ActiveDatabaseHolder,
        ): QuestionBankRepository = QuestionBankRepositoryImpl(activeDatabaseHolder)

        @Provides
        @SingleIn(AppScope::class)
        fun provideDatabaseLifecycleRepository(
            activeDatabaseHolder: ActiveDatabaseHolder,
            userDataManager: UserDataManager,
        ): DatabaseLifecycleRepository = DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = activeDatabaseHolder,
            userDataManager = userDataManager,
        )
    }
}
