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
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.navigation.MedQBRoutes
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
    val settingsRepository: SettingsRepository
    val localContentRepository: LocalContentRepository
    val userDataManager: UserDataManager
    val sessionRepository: QuizSessionRepository
    val textHighlightsRepository: TextHighlightsRepository
    val markedQuestionsRepository: MarkedQuestionsRepository
    val filterStateHolder: FilterStateHolder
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
    val startupCoordinator: AppStartupCoordinator
    val workflowCoordinator: AppWorkflowCoordinator
    val mediaNavigationCoordinator: MediaNavigationCoordinator

    @Provides
    @SingleIn(AppScope::class)
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun createDatabaseSelectionViewModel(): DatabaseSelectionViewModel {
        return DatabaseSelectionViewModel(
            startupCoordinator = startupCoordinator
        )
    }

    fun createFilterHubViewModel(savedStateHandle: SavedStateHandle): FilterHubViewModel {
        return FilterHubViewModel(
            activeDatabaseHolder = activeDatabaseHolder,
            applyFiltersUseCase = applyFiltersUseCase,
            normalizeSystemSelectionUseCase = normalizeSystemSelectionUseCase,
            observeSettingsUseCase = observeSettingsUseCase,
            updateSettingUseCase = updateSettingUseCase,
            snackbarSink = snackbarDispatcher,
            filterStateHolder = filterStateHolder,
            savedStateHandle = savedStateHandle,
            historyCoordinator = historyCoordinator,
            sessionRepository = sessionRepository,
            markedQuestionsRepository = markedQuestionsRepository,
        )
    }

    fun createQuizViewModel(
        savedStateHandle: SavedStateHandle,
        route: MedQBRoutes.Quiz = MedQBRoutes.Quiz(),
    ): QuizViewModel {
        return QuizViewModel(
            route = route,
            savedStateHandle = savedStateHandle,
            activeDatabaseHolder = activeDatabaseHolder,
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
            filterStateHolder = filterStateHolder,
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
            mediaNavigationCoordinator = mediaNavigationCoordinator,
            resolveMediaDescriptionUseCase = resolveMediaDescriptionUseCase,
            observeSettingsUseCase = observeSettingsUseCase,
        )
    }
}
