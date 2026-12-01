package com.medqb.app.shared.di

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.data.UserDataManager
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
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.MediaContentGateway
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.orchestration.AppHistoryCoordinator
import com.medqb.app.shared.orchestration.AppStartupCoordinator
import com.medqb.app.shared.orchestration.AppWorkflowCoordinator
import com.medqb.app.shared.orchestration.MediaNavigationCoordinator
import com.medqb.app.shared.viewmodel.DatabaseSelectionViewModel
import com.medqb.app.shared.viewmodel.FilterHubViewModel
import com.medqb.app.shared.viewmodel.HtmlViewerViewModel
import com.medqb.app.shared.viewmodel.MediaViewerViewModel
import com.medqb.app.shared.viewmodel.QuizViewModel
import com.medqb.app.shared.viewmodel.SettingsViewModel
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Common dependency graph interface.
 * Platform-specific graphs extend this and add @DependencyGraph.
 */
interface AppGraph {
    val activeDatabaseHolder: ActiveDatabaseHolder
    val activeDatabaseState: ActiveDatabaseState
    val settingsRepository: SettingsRepository
    val localContentRepository: LocalContentRepository
    val userDataManager: UserDataManager
    val sessionRepository: QuizSessionRepository
    val textHighlightsRepository: TextHighlightsRepository
    val markedQuestionsRepository: MarkedQuestionsRepository
    val filterStateHolder: FilterStateHolder
    val filterStateRepository: FilterStateRepository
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
    val historyCoordinator: AppHistoryCoordinator
    val historyOperationsGateway: HistoryOperationsGateway
    val startupCoordinator: AppStartupCoordinator
    val databaseCatalogGateway: DatabaseCatalogGateway
    val workflowCoordinator: AppWorkflowCoordinator
    val mediaNavigationCoordinator: MediaNavigationCoordinator
    val mediaContentGateway: MediaContentGateway

    @Provides
    @SingleIn(AppScope::class)
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun createDatabaseSelectionViewModel(): DatabaseSelectionViewModel {
        return DatabaseSelectionViewModel(
            databaseCatalogGateway = databaseCatalogGateway
        )
    }

    fun createFilterHubViewModel(savedStateHandle: SavedStateHandle): FilterHubViewModel {
        return FilterHubViewModel(
            activeDatabaseState = activeDatabaseState,
            applyFiltersUseCase = applyFiltersUseCase,
            normalizeSystemSelectionUseCase = normalizeSystemSelectionUseCase,
            observeSettingsUseCase = observeSettingsUseCase,
            updateSettingUseCase = updateSettingUseCase,
            snackbarSink = snackbarDispatcher,
            filterStateRepository = filterStateRepository,
            savedStateHandle = savedStateHandle,
            historyOperationsGateway = historyOperationsGateway,
            sessionRepository = sessionRepository,
            markedQuestionsRepository = markedQuestionsRepository,
        )
    }

    fun createQuizViewModel(
        savedStateHandle: SavedStateHandle,
        launchArgs: QuizLaunchArgs = QuizLaunchArgs(),
    ): QuizViewModel {
        return QuizViewModel(
            launchArgs = launchArgs,
            savedStateHandle = savedStateHandle,
            activeDatabaseState = activeDatabaseState,
            loadQuestionUseCase = loadQuestionUseCase,
            loadFilteredQuestionsUseCase = loadFilteredQuestionsUseCase,
            submitAnswerUseCase = submitAnswerUseCase,
            clearQuestionLogUseCase = clearQuestionLogUseCase,
            restoreQuizSessionUseCase = restoreQuizSessionUseCase,
            recordHistoryUseCase = recordHistoryUseCase,
            toggleMarkUseCase = toggleMarkUseCase,
            addHighlightUseCase = addHighlightUseCase,
            removeHighlightUseCase = removeHighlightUseCase,
            changeHighlightColorUseCase = changeHighlightColorUseCase,
            observeSettingsUseCase = observeSettingsUseCase,
            snackbarSink = snackbarDispatcher,
            filterStateRepository = filterStateRepository,
        )
    }

    fun createSettingsViewModel(): SettingsViewModel {
        return SettingsViewModel(
            observeSettingsUseCase = observeSettingsUseCase,
            updateSettingUseCase = updateSettingUseCase,
        )
    }

    fun createHtmlViewerViewModel(fileName: String): HtmlViewerViewModel {
        return HtmlViewerViewModel(
            fileName = fileName,
            localContentRepository = localContentRepository,
            settingsRepository = settingsRepository,
        )
    }

    fun createMediaViewerViewModel(): MediaViewerViewModel {
        return MediaViewerViewModel(
            mediaContentGateway = mediaContentGateway,
            resolveMediaDescriptionUseCase = resolveMediaDescriptionUseCase,
            observeSettingsUseCase = observeSettingsUseCase,
        )
    }
}
