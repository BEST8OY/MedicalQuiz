package com.medqb.app.shared.di

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.ui.media.MediaViewerRouteResolver
import com.medqb.app.shared.viewmodel.DatabaseSelectionViewModel
import com.medqb.app.shared.viewmodel.FilterHubViewModel
import com.medqb.app.shared.viewmodel.HtmlViewerViewModel
import com.medqb.app.shared.viewmodel.MediaViewerViewModel
import com.medqb.app.shared.viewmodel.QuizViewModel
import com.medqb.app.shared.viewmodel.SettingsViewModel
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs

/**
 * Feature-layer graph contract composing [DataGraph] and [DomainGraph] with UI helpers
 * and ViewModel factories.
 */
interface FeatureGraph : DataGraph, DomainGraph {
    val databaseLifecycleRepository: DatabaseLifecycleRepository
    val mediaViewerRouteResolver: MediaViewerRouteResolver

    fun createDatabaseSelectionViewModel(): DatabaseSelectionViewModel {
        return DatabaseSelectionViewModel(
            databaseLifecycleRepository = databaseLifecycleRepository,
            localContentRepository = localContentRepository,
        )
    }

    fun createFilterHubViewModel(savedStateHandle: SavedStateHandle): FilterHubViewModel {
        return FilterHubViewModel(
            activeDatabaseState = activeDatabaseState,
            questionBankRepository = questionBankRepository,
            normalizeSystemSelectionUseCase = normalizeSystemSelectionUseCase,
            settingsRepository = settingsRepository,
            snackbarSink = snackbarDispatcher,
            filterStateRepository = filterStateRepository,
            savedStateHandle = savedStateHandle,
            localContentRepository = localContentRepository,
            sessionRepository = sessionRepository,
            markedQuestionsRepository = markedQuestionsRepository,
            ioDispatcher = ioDispatcher,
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
            settingsRepository = settingsRepository,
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
            localContentRepository = localContentRepository,
            mediaDescriptionRepository = mediaDescriptionRepository,
            settingsRepository = settingsRepository,
            snackbarSink = snackbarDispatcher,
            applicationScope = applicationScope,
        )
    }
}
