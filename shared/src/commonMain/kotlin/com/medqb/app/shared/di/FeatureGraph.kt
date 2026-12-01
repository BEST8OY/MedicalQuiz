package com.medqb.app.shared.di

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.HistoryOperationsGateway
import com.medqb.app.shared.domain.repository.MediaContentGateway
import com.medqb.app.shared.orchestration.AppWorkflowCoordinator
import com.medqb.app.shared.orchestration.MediaNavigationCoordinator
import com.medqb.app.shared.viewmodel.DatabaseSelectionViewModel
import com.medqb.app.shared.viewmodel.FilterHubViewModel
import com.medqb.app.shared.viewmodel.HtmlViewerViewModel
import com.medqb.app.shared.viewmodel.MediaViewerViewModel
import com.medqb.app.shared.viewmodel.QuizViewModel
import com.medqb.app.shared.viewmodel.SettingsViewModel
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs

/**
 * Feature-layer graph contract composing [DataGraph] and [DomainGraph] with orchestration
 * coordinators, domain gateways, and ViewModel factories.
 */
interface FeatureGraph : DataGraph, DomainGraph {
    val workflowCoordinator: AppWorkflowCoordinator
    val mediaNavigationCoordinator: MediaNavigationCoordinator
    val databaseCatalogGateway: DatabaseCatalogGateway
    val historyOperationsGateway: HistoryOperationsGateway
    val mediaContentGateway: MediaContentGateway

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
