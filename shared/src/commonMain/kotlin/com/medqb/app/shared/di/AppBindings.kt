package com.medqb.app.shared.di

import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.DatabaseLifecycleRepositoryImpl
import com.medqb.app.shared.data.DatabaseManager
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.data.LocalContentRepositoryImpl
import com.medqb.app.shared.data.MarkedQuestionsRepositoryImpl
import com.medqb.app.shared.data.MediaDescriptionRepositoryImpl
import com.medqb.app.shared.data.QuestionBankRepositoryImpl
import com.medqb.app.shared.data.QuizSessionRepositoryImpl
import com.medqb.app.shared.data.SettingsRepositoryImpl
import com.medqb.app.shared.data.TextHighlightsRepositoryImpl
import com.medqb.app.shared.data.UserDataManager
import com.medqb.app.shared.data.UserDataStore
import com.medqb.app.shared.domain.SnackbarDispatcher
import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.filter.NormalizeSystemSelectionUseCase
import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.domain.question.LoadFilteredQuestionsUseCase
import com.medqb.app.shared.domain.question.LoadQuestionUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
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
import com.medqb.app.shared.domain.repository.UserDataLifecycle
import com.medqb.app.shared.generated.resources.Res
import com.medqb.app.shared.platform.DefaultFileSystemClient
import com.medqb.app.shared.platform.DefaultStoragePaths
import com.medqb.app.shared.platform.FileSystemClient
import com.medqb.app.shared.platform.StoragePaths
import com.medqb.app.shared.ui.media.MediaViewerRouteResolver
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.jetbrains.compose.resources.ExperimentalResourceApi

@ContributesTo(AppScope::class)
@BindingContainer
internal interface AppBindings {
    @Binds
    fun bindActiveDatabaseState(impl: ActiveDatabaseHolder): ActiveDatabaseState

    @Binds
    fun bindFilterStateRepository(impl: FilterStateHolder): FilterStateRepository

    @Binds
    fun bindUserDataStore(impl: UserDataManager): UserDataStore

    @Binds
    fun bindUserDataLifecycle(impl: UserDataManager): UserDataLifecycle

    @Binds
    fun bindSnackbarSink(impl: SnackbarDispatcher): SnackbarSink

    companion object {
        @Provides
        @SingleIn(AppScope::class)
        fun provideApplicationScope(): CoroutineScope =
            CoroutineScope(SupervisorJob() + Dispatchers.Default)

        @Provides
        @IoDispatcher
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

        @Provides
        @SingleIn(AppScope::class)
        fun provideStoragePaths(): StoragePaths = DefaultStoragePaths

        @Provides
        @SingleIn(AppScope::class)
        fun provideFileSystemClient(
            storagePaths: StoragePaths,
        ): FileSystemClient = DefaultFileSystemClient(storagePaths)

        @Provides
        @SingleIn(AppScope::class)
        fun provideActiveDatabaseHolder(
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): ActiveDatabaseHolder = ActiveDatabaseHolder(closeContext = ioDispatcher)

        @Provides
        @SingleIn(AppScope::class)
        fun provideFilterStateHolder(): FilterStateHolder = FilterStateHolder()

        @Provides
        @SingleIn(AppScope::class)
        fun provideUserDataManager(
            applicationScope: CoroutineScope,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
            storagePaths: StoragePaths,
        ): UserDataManager = UserDataManager(
            applicationScope = applicationScope,
            ioDispatcher = ioDispatcher,
            storagePaths = storagePaths,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideSettingsRepository(
            applicationScope: CoroutineScope,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
            storagePaths: StoragePaths,
        ): SettingsRepository = SettingsRepositoryImpl(
            applicationScope = applicationScope,
            ioDispatcher = ioDispatcher,
            storagePaths = storagePaths,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideQuizSessionRepository(
            userDataStore: UserDataStore,
            applicationScope: CoroutineScope,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): QuizSessionRepository = QuizSessionRepositoryImpl(
            userDataManager = userDataStore,
            applicationScope = applicationScope,
            ioDispatcher = ioDispatcher,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideTextHighlightsRepository(
            userDataStore: UserDataStore,
        ): TextHighlightsRepository = TextHighlightsRepositoryImpl(userDataStore)

        @Provides
        @SingleIn(AppScope::class)
        fun provideMarkedQuestionsRepository(
            userDataStore: UserDataStore,
        ): MarkedQuestionsRepository = MarkedQuestionsRepositoryImpl(userDataStore)

        @OptIn(ExperimentalResourceApi::class)
        @Provides
        @SingleIn(AppScope::class)
        fun provideMediaDescriptionRepository(
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): MediaDescriptionRepository = MediaDescriptionRepositoryImpl(
            ioDispatcher = ioDispatcher,
            readDescriptionsBytes = { Res.readBytes("files/media_descriptions.json") },
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideLocalContentRepository(
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
            storagePaths: StoragePaths,
            fileSystemClient: FileSystemClient,
        ): LocalContentRepository = LocalContentRepositoryImpl(
            ioDispatcher = ioDispatcher,
            storagePaths = storagePaths,
            fileSystemClient = fileSystemClient,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideQuestionBankRepository(
            activeDatabaseHolder: ActiveDatabaseHolder,
        ): QuestionBankRepository = QuestionBankRepositoryImpl(activeDatabaseHolder)

        @Provides
        @SingleIn(AppScope::class)
        fun provideDatabaseLifecycleRepository(
            activeDatabaseHolder: ActiveDatabaseHolder,
            userDataStore: UserDataStore,
            fileSystemClient: FileSystemClient,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): DatabaseLifecycleRepository = DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = activeDatabaseHolder,
            userDataStore = userDataStore,
            fileSystemClient = fileSystemClient,
            databaseManagerFactory = { dbPath, canonicalDbName ->
                DatabaseManager(
                    dbPath = dbPath,
                    dbName = canonicalDbName,
                    userDataStore = userDataStore,
                    ioDispatcher = ioDispatcher,
                )
            },
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideMediaViewerRouteResolver(
            localContentRepository: LocalContentRepository,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): MediaViewerRouteResolver = MediaViewerRouteResolver(
            mediaFileExists = localContentRepository::mediaFileExists,
            ioDispatcher = ioDispatcher,
        )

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
        fun provideToggleMarkUseCase(
            markedQuestionsRepository: MarkedQuestionsRepository,
        ): ToggleMarkUseCase = ToggleMarkUseCase(markedQuestionsRepository)

        @Provides
        fun provideNormalizeSystemSelectionUseCase(
            questionBankRepository: QuestionBankRepository,
        ): NormalizeSystemSelectionUseCase = NormalizeSystemSelectionUseCase(questionBankRepository)
    }
}
