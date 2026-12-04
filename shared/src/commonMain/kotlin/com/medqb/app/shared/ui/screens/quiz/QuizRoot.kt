package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.SubmissionMode
import com.medqb.app.shared.ui.LocalActiveSharedElementKey
import com.medqb.app.shared.ui.components.SnackbarBottomClearanceEffect
import com.medqb.app.shared.ui.dialogs.JumpToDialog
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.viewmodel.state.QuizUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuizRoot(
    state: QuizUiState,
    mediaHandler: MediaHandler,
    onAnswerSelected: (Long) -> Unit = {},
    onSubmitAnswer: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onJumpToQuestion: (Int) -> Unit = {},
    onToggleMark: () -> Unit = {},
    onResetLogClick: () -> Unit = {},
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit = { _, _, _, _, _, _ -> },
    onHighlightRemove: (Long) -> Unit = {},
    onHighlightColorChange: (Long, HighlightColor) -> Unit = { _, _ -> },
    onShowSnackbar: suspend (SnackbarMessage) -> Unit = {},
    onRetry: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onOpenSettingsScreen: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val title = state.toolbarTitle

    // Dialog states - these are overlays within the quiz screen
    var showJumpToDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.questionIds.isEmpty()) {
        if (state.questionIds.isEmpty()) showJumpToDialog = false
    }

    SnackbarBottomClearanceEffect(
        clearance = 84.dp,
        active = state.questionIds.isNotEmpty(),
    )

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    CompositionLocalProvider(LocalActiveSharedElementKey provides mediaHandler.activeSharedElementKey) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onKeyEvent { event ->
                    if (showJumpToDialog || event.type != KeyEventType.KeyDown ||
                        event.isCtrlPressed || event.isMetaPressed || event.isAltPressed
                    ) {
                        return@onKeyEvent false
                    }
                    when (event.key) {
                        Key.DirectionLeft -> if (state.hasPreviousQuestion) {
                            onPrevious()
                            true
                        } else {
                            false
                        }
                        Key.DirectionRight -> if (state.hasNextQuestion) {
                            onNext()
                            true
                        } else {
                            false
                        }
                        Key.Enter, Key.NumPadEnter -> if (
                            !state.isLoading &&
                            !state.answerSubmitted &&
                            state.currentQuestion != null &&
                            state.submissionMode == SubmissionMode.MANUAL &&
                            state.selectedAnswerId != null
                        ) {
                            onSubmitAnswer()
                            true
                        } else {
                            false
                        }
                        Key.F -> if (state.currentQuestion != null) {
                            onToggleMark()
                            true
                        } else {
                            false
                        }
                        Key.J -> if (state.questionIds.isNotEmpty()) {
                            showJumpToDialog = true
                            true
                        } else {
                            false
                        }
                        else -> {
                            val answerIndex = when (event.key) {
                                Key.One -> 0
                                Key.Two -> 1
                                Key.Three -> 2
                                Key.Four -> 3
                                Key.Five -> 4
                                Key.Six -> 5
                                Key.Seven -> 6
                                Key.Eight -> 7
                                Key.Nine -> 8
                                else -> -1
                            }
                            if (
                                !state.isLoading &&
                                !state.answerSubmitted &&
                                state.currentQuestion != null &&
                                answerIndex in state.currentAnswers.indices
                            ) {
                                val answerId = state.currentAnswers[answerIndex].answerId
                                onAnswerSelected(answerId)
                                if (state.submissionMode == SubmissionMode.INSTANT) {
                                    onSubmitAnswer()
                                }
                                true
                            } else {
                                false
                            }
                        }
                    }
                }
        ) {
            val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            val topAppBarState = rememberTopAppBarState()
            val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

            LaunchedEffect(state.currentQuestionIndex) {
                topAppBarState.heightOffset = 0f
                topAppBarState.contentOffset = 0f
            }

            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                topBar = {
                    TopBar(
                        title = title,
                        isMarked = state.isCurrentQuestionMarked,
                        canMark = state.currentQuestion != null,
                        onToggleMark = onToggleMark,
                        onNavigateBack = onNavigateBack,
                        onSettingsClick = onOpenSettingsScreen,
                        scrollBehavior = scrollBehavior,
                    )
                },
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                ),
            ) { padding ->
                QuizScreen(
                    state = state,
                    mediaHandler = mediaHandler,
                    onAnswerSelected = { answerId ->
                        if (!state.isLoading && !state.answerSubmitted && state.currentQuestion != null) {
                            onAnswerSelected(answerId)
                            if (state.submissionMode == SubmissionMode.INSTANT) {
                                onSubmitAnswer()
                            }
                        }
                    },
                    onHighlightAdd = onHighlightAdd,
                    onHighlightRemove = onHighlightRemove,
                    onHighlightColorChange = onHighlightColorChange,
                    onShowSnackbar = onShowSnackbar,
                    onRetry = onRetry,
                    onNavigateHome = onNavigateBack,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = padding,
                    bottomClearance = bottomPadding + 80.dp
                )
            }

            // Floating toolbar - overlays content
            if (state.questionIds.isNotEmpty()) {
                QuizFloatingToolbar(
                    uiState = QuizBottomToolbarUiState(
                        currentQuestionIndex = state.currentQuestionIndex,
                        totalQuestions = state.totalQuestions,
                        hasPreviousQuestion = state.hasPreviousQuestion,
                        hasNextQuestion = state.hasNextQuestion,
                        showSubmitButton = !state.answerSubmitted && state.submissionMode == SubmissionMode.MANUAL,
                        canSubmit = !state.isLoading && state.selectedAnswerId != null,
                        isCurrentQuestionMarked = state.isCurrentQuestionMarked,
                    ),
                    onPrevious = onPrevious,
                    onNext = onNext,
                    onJumpTo = { showJumpToDialog = true },
                    onSubmit = onSubmitAnswer,
                    onResetLogClick = onResetLogClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomPadding + 16.dp)
                        .zIndex(1f)
                )
            }
        }

        // Dialogs - rendered as overlays
        if (showJumpToDialog && state.questionIds.isNotEmpty()) {
            JumpToDialog(
                totalQuestions = state.totalQuestions,
                currentIndex = state.currentQuestionIndex,
                onJumpTo = { index ->
                    onJumpToQuestion(index)
                    showJumpToDialog = false
                },
                onDismiss = { showJumpToDialog = false }
            )
        }
    }
}
