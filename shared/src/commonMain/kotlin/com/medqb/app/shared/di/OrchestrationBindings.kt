package com.medqb.app.shared.di

import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MediaContentGateway
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.orchestration.AppHistoryCoordinator
import com.medqb.app.shared.orchestration.AppStartupCoordinator
import com.medqb.app.shared.orchestration.AppWorkflowCoordinator
import com.medqb.app.shared.orchestration.MediaNavigationCoordinator
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@ContributesTo(AppScope::class)
@BindingContainer
interface OrchestrationBindings {

    @Binds
    fun bindDatabaseCatalogGateway(impl: AppStartupCoordinator): DatabaseCatalogGateway

    @Binds
    fun bindHistoryOperationsGateway(impl: AppHistoryCoordinator): HistoryOperationsGateway

    @Binds
    fun bindMediaContentGateway(impl: MediaNavigationCoordinator): MediaContentGateway

    companion object {
        @Provides
        @SingleIn(AppScope::class)
        fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        @Provides
        @SingleIn(AppScope::class)
        fun provideAppHistoryCoordinator(
            sessionRepository: QuizSessionRepository,
            localContentRepository: LocalContentRepository,
            questionBankRepository: QuestionBankRepository,
        ): AppHistoryCoordinator = AppHistoryCoordinator(
            sessionRepository = sessionRepository,
            localContentRepository = localContentRepository,
            questionBankRepository = questionBankRepository,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideAppStartupCoordinator(
            localContentRepository: LocalContentRepository,
            databaseLifecycleRepository: DatabaseLifecycleRepository,
        ): AppStartupCoordinator = AppStartupCoordinator(
            localContentRepository = localContentRepository,
            databaseLifecycleRepository = databaseLifecycleRepository,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideAppWorkflowCoordinator(
            startupCoordinator: AppStartupCoordinator,
            filterStateRepository: FilterStateRepository,
        ): AppWorkflowCoordinator = AppWorkflowCoordinator(
            startupCoordinator = startupCoordinator,
            filterStateRepository = filterStateRepository,
        )

        @Provides
        @SingleIn(AppScope::class)
        fun provideMediaNavigationCoordinator(
            localContentRepository: LocalContentRepository,
            snackbarSink: SnackbarSink,
            applicationScope: CoroutineScope,
        ): MediaNavigationCoordinator = MediaNavigationCoordinator(
            localContentRepository = localContentRepository,
            snackbarSink = snackbarSink,
            applicationScope = applicationScope,
        )
    }
}
