package com.medqb.app.shared.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medqb.app.shared.navigation.AppNavigator
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.ui.screens.quiz.QuizRoot
import com.medqb.app.shared.viewmodel.QuizViewModel
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs

@Composable
fun QuizEntry(
    route: MedQBRoutes.Quiz,
    createViewModel: (SavedStateHandle, QuizLaunchArgs) -> QuizViewModel,
    navigator: AppNavigator,
    onOpenMedia: (files: List<String>, startIndex: Int) -> Unit,
    onOpenHtml: (fileName: String) -> Unit,
) {
    val quizVM = viewModel {
        createViewModel(createSavedStateHandle(), route.toLaunchArgs())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    // Survives QuizEntry leaving composition after the forward transition completes so the
    // returning hero sharedElement key is still active when MediaViewer pops back.
    val activeSharedElementKey = rememberSaveable { mutableStateOf<String?>(null) }
    val mediaHandler = remember(lifecycleOwner, onOpenMedia, onOpenHtml, activeSharedElementKey) {
        MediaHandler(
            onOpenMedia = onOpenMedia,
            onOpenHtml = onOpenHtml,
            activeSharedElementKey = activeSharedElementKey,
            canNavigate = { lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) },
        )
    }

    val state by quizVM.state.collectAsStateWithLifecycle()

    QuizRoot(
        state = state,
        mediaHandler = mediaHandler,
        onAnswerSelected = quizVM::onAnswerSelected,
        onSubmitAnswer = { quizVM.submitAnswer() },
        onPrevious = quizVM::loadPrevious,
        onNext = quizVM::loadNext,
        onJumpToQuestion = { quizVM.loadQuestion(it) },
        onToggleMark = quizVM::toggleMark,
        onResetLogClick = quizVM::clearCurrentQuestionLog,
        onHighlightAdd = quizVM::addHighlight,
        onHighlightRemove = quizVM::removeHighlight,
        onHighlightColorChange = quizVM::changeHighlightColor,
        onShowSnackbar = { quizVM.emitSnackbar(it) },
        onRetry = quizVM::retry,
        onNavigateBack = dropUnlessResumed {
            navigator.navigateBack()
        },
        onOpenSettingsScreen = dropUnlessResumed {
            navigator.navigateTo(MedQBRoutes.Settings)
        },
    )
}

private fun MedQBRoutes.Quiz.toLaunchArgs(): QuizLaunchArgs = QuizLaunchArgs(
    sessionId = sessionId,
    databaseName = databaseName,
    entryName = entryName,
    initialQuestionIndex = initialQuestionIndex,
    initialQuestionId = initialQuestionId,
    isLoggingEnabled = isLoggingEnabled,
    submissionMode = submissionMode,
)
