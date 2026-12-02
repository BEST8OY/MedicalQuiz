package com.medqb.app.shared.di

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.domain.SnackbarDispatcher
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
import com.medqb.app.shared.ui.media.MediaViewerRouteResolver
import com.medqb.app.shared.viewmodel.DatabaseSelectionViewModel
import com.medqb.app.shared.viewmodel.FilterHubViewModel
import com.medqb.app.shared.viewmodel.HtmlViewerViewModel
import com.medqb.app.shared.viewmodel.MediaViewerViewModel
import com.medqb.app.shared.viewmodel.QuizViewModel
import com.medqb.app.shared.viewmodel.SettingsViewModel
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

/**
 * Common application dependency graph exposing repositories, use cases, UI helpers,
 * and ViewModel factories. Platform-specific graphs (`AndroidAppGraph`, `DesktopAppGraph`)
 * extend this and add `@DependencyGraph(AppScope::class)`.
 */
interface AppGraph {
    val userDataLifecycle: UserDataLifecycle
    val activeDatabaseState: ActiveDatabaseState
    val databaseLifecycleRepository: DatabaseLifecycleRepository
    val filterStateRepository: FilterStateRepository
    val localContentRepository: LocalContentRepository
    val settingsRepository: SettingsRepository
    val sessionRepository: QuizSessionRepository
    val markedQuestionsRepository: MarkedQuestionsRepository
    val mediaDescriptionRepository: MediaDescriptionRepository
    val questionBankRepository: QuestionBankRepository
    val textHighlightsRepository: TextHighlightsRepository
    val applicationScope: CoroutineScope

    @get:IoDispatcher
    val ioDispatcher: CoroutineDispatcher

    val snackbarDispatcher: SnackbarDispatcher
    val mediaViewerRouteResolver: MediaViewerRouteResolver
    val normalizeSystemSelectionUseCase: NormalizeSystemSelectionUseCase
    val loadQuestionUseCase: LoadQuestionUseCase
    val loadFilteredQuestionsUseCase: LoadFilteredQuestionsUseCase
    val submitAnswerUseCase: SubmitAnswerUseCase
    val toggleMarkUseCase: ToggleMarkUseCase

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
            toggleMarkUseCase = toggleMarkUseCase,
            questionBankRepository = questionBankRepository,
            sessionRepository = sessionRepository,
            textHighlightsRepository = textHighlightsRepository,
            settingsRepository = settingsRepository,
            snackbarSink = snackbarDispatcher,
            filterStateRepository = filterStateRepository,
            ioDispatcher = ioDispatcher,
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
