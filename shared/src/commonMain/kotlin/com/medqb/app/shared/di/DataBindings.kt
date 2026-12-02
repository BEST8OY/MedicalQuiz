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
import com.medqb.app.shared.platform.DefaultFileSystemClient
import com.medqb.app.shared.platform.DefaultStoragePaths
import com.medqb.app.shared.platform.FileSystemClient
import com.medqb.app.shared.platform.StoragePaths
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@ContributesTo(AppScope::class)
@BindingContainer
internal interface DataBindings {
    @Binds
    fun bindActiveDatabaseState(impl: ActiveDatabaseHolder): ActiveDatabaseState

    @Binds
    fun bindFilterStateRepository(impl: FilterStateHolder): FilterStateRepository

    @Binds
    fun bindUserDataStore(impl: UserDataManager): UserDataStore

    @Binds
    fun bindUserDataLifecycle(impl: UserDataManager): UserDataLifecycle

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
        fun provideSettingsRepository(): SettingsRepository = SettingsRepositoryImpl()

        @Provides
        @SingleIn(AppScope::class)
        fun provideQuizSessionRepository(
            userDataStore: UserDataStore,
        ): QuizSessionRepository = QuizSessionRepositoryImpl(userDataStore)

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
    }
}
