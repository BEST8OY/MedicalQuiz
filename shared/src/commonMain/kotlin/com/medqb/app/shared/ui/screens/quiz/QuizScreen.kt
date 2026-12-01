package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.HtmlSanitizer
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.ui.adaptive.LocalAdaptiveLayoutInfo
import com.medqb.app.shared.ui.components.ContentMaxWidth
import com.medqb.app.shared.ui.components.ResponsiveContentContainer
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.ui.richtext.RichTextHighlightHost
import com.medqb.app.shared.ui.richtext.RichTextScaleProvider
import com.medqb.app.shared.ui.richtext.parser.QuestionHtmlExtractor
import com.medqb.app.shared.ui.richtext.rememberRichTextHighlightHostState
import com.medqb.app.shared.ui.screens.quiz.labs.LabsBottomSheet
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun QuizScreen(
    state: QuizUiState,
    mediaHandler: MediaHandler,
    onAnswerSelected: (Long) -> Unit,
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit,
    onHighlightRemove: (Long) -> Unit,
    onHighlightColorChange: (Long, HighlightColor) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit = {},
    onRetry: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    bottomClearance: Dp = 80.dp,
) {
    val fontScalePreference = state.fontScalePreference

    RichTextScaleProvider(proseScale = fontScalePreference ?: 1f) {
        QuestionContent(
            state = state,
            mediaHandler = mediaHandler,
            onAnswerSelected = onAnswerSelected,
            onHighlightAdd = onHighlightAdd,
            onHighlightRemove = onHighlightRemove,
            onHighlightColorChange = onHighlightColorChange,
            onShowSnackbar = onShowSnackbar,
            onRetry = onRetry,
            onNavigateHome = onNavigateHome,
            modifier = modifier,
            contentPadding = contentPadding,
            bottomClearance = bottomClearance,
        )
    }
}

@Composable
private fun QuestionContent(
    state: QuizUiState,
    mediaHandler: MediaHandler,
    onAnswerSelected: (Long) -> Unit,
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit,
    onHighlightRemove: (Long) -> Unit,
    onHighlightColorChange: (Long, HighlightColor) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit,
    onRetry: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    bottomClearance: Dp = 80.dp,
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("quiz_surface"),
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .consumeWindowInsets(contentPadding)
        ) {
            val adaptive = LocalAdaptiveLayoutInfo.current
            ResponsiveContentContainer(
                maxWidth = if (adaptive.useTwoPaneLayout) ContentMaxWidth.TwoPane else ContentMaxWidth.Standard,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                QuizQuestionCard(
                    state = state,
                    mediaHandler = mediaHandler,
                    onAnswerSelected = onAnswerSelected,
                    onHighlightAdd = onHighlightAdd,
                    onHighlightRemove = onHighlightRemove,
                    onHighlightColorChange = onHighlightColorChange,
                    onShowSnackbar = onShowSnackbar,
                    onRetry = onRetry,
                    onNavigateHome = onNavigateHome,
                    bottomClearance = bottomClearance,
                )
            }
        }
    }
}

@Composable
private fun QuizQuestionCard(
    state: QuizUiState,
    mediaHandler: MediaHandler,
    onAnswerSelected: (Long) -> Unit,
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit,
    onHighlightRemove: (Long) -> Unit,
    onHighlightColorChange: (Long, HighlightColor) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit,
    onRetry: () -> Unit,
    onNavigateHome: () -> Unit,
    bottomClearance: Dp,
    modifier: Modifier = Modifier,
) {
    val question = state.currentQuestion
    val answers = state.currentAnswers
    val metadataSections = remember(question) { computeMetadataSections(question) }
    val uriHandler = LocalUriHandler.current
    val linkHandler: (String) -> Unit = remember(question?.id, mediaHandler) {
        { url ->
            val normalizedUrl = url.trim()
            if (normalizedUrl.isNotEmpty()) {
                if (!mediaHandler.handleMediaLink(normalizedUrl)) {
                    try {
                        uriHandler.openUri(normalizedUrl)
                    } catch (e: Exception) {
                        // Ignore
                    }
                }
            }
        }
    }
    val mediaClick: (String, String) -> Unit = remember(mediaHandler) {
        { ref, ownerKey -> mediaHandler.handleMediaLink(ref, ownerKey) }
    }

    LaunchedEffect(question?.id, question != null) {
        if (question != null) {
            val mediaFiles = withContext(Dispatchers.IO) {
                HtmlSanitizer.collectMediaFiles(question)
            }
            mediaHandler.updateMedia(question.id, mediaFiles)
        } else {
            mediaHandler.reset()
        }
    }

    if (question == null) {
        QuizPlaceholderState(
            isLoading = state.isLoading,
            errorMessage = state.errorMessage,
            onRetry = onRetry,
            onNavigateHome = onNavigateHome,
            modifier = modifier,
        )
        return
    }

    val questionParts = remember(question.id, question.question) {
        QuestionHtmlExtractor.extractQuestionHtmlParts(question.question)
    }
    val questionHtml = questionParts.contentHtml.ifBlank { "<p>Question content unavailable.</p>" }
    val hintHtml = questionParts.hintHtml
    val explanationHtml = remember(question.id, question.explanation) {
        HtmlSanitizer.sanitizeForRichText(question.explanation)
    }
    val sanitizedAnswers = remember(question.id, answers) {
        answers.associate { answer ->
            val normalized = HtmlSanitizer.normalizeAnswerHtml(answer.answerText)
            val sanitized = HtmlSanitizer.sanitizeForRichText(normalized)
            answer.answerId to sanitized
        }
    }
    val correctAnswerId = state.correctAnswerId
    val answerPercentages = remember(answers) { computeAnswerPercentages(answers) }
    val hasKeyInfo = remember(question.id, questionHtml) {
        HtmlSanitizer.hasKeyInfo(questionHtml)
    }
    var keyInfoToggled by rememberSaveable(question.id) { mutableStateOf<Boolean?>(null) }
    val isKeyInfoActive = keyInfoToggled ?: state.answerSubmitted
    var attendingTipVisible by rememberSaveable(question.id) { mutableStateOf(false) }
    var showLabsSheet by rememberSaveable { mutableStateOf(false) }

    val adaptive = LocalAdaptiveLayoutInfo.current
    val highlightHostState = rememberRichTextHighlightHostState(question.id)

    RichTextHighlightHost(
        state = highlightHostState,
        modifier = modifier.fillMaxSize(),
    ) {
        val renderStemAndStudy: @Composable () -> Unit = {
            key(question.id) {
                QuestionStemCard(
                    questionId = question.id,
                    questionHtml = questionHtml,
                    highlights = state.questionHighlights,
                    isKeyInfoActive = isKeyInfoActive,
                    onHighlightAdd = onHighlightAdd,
                    onHighlightRemove = onHighlightRemove,
                    onHighlightColorChange = onHighlightColorChange,
                    linkHandler = linkHandler,
                    mediaClick = mediaClick,
                    onShowSnackbar = onShowSnackbar,
                )
            }

            QuizStudySection(
                questionId = question.id,
                hasKeyInfo = hasKeyInfo,
                isKeyInfoActive = isKeyInfoActive,
                onToggleKeyInfo = {
                    highlightHostState.dismiss()
                    keyInfoToggled = !isKeyInfoActive
                },
                hasAttendingTip = hintHtml != null,
                isAttendingTipActive = attendingTipVisible,
                onToggleAttendingTip = {
                    highlightHostState.dismiss()
                    attendingTipVisible = !attendingTipVisible
                },
                isLabsActive = showLabsSheet,
                onOpenLabs = {
                    highlightHostState.dismiss()
                    showLabsSheet = true
                },
                hintHtml = hintHtml,
                linkHandler = linkHandler,
                mediaClick = mediaClick,
            )
        }

        val renderAnswersAndExplanation: @Composable () -> Unit = {
            AnswerOptions(
                questionId = question.id,
                answers = answers,
                sanitizedAnswers = sanitizedAnswers,
                selectedAnswerId = state.selectedAnswerId,
                correctAnswerId = correctAnswerId,
                answerSubmitted = state.answerSubmitted,
                answerPercentages = answerPercentages,
                onAnswerSelected = { answerId ->
                    highlightHostState.dismiss()
                    onAnswerSelected(answerId)
                },
                onLinkClick = linkHandler,
                onMediaClick = mediaClick,
            )

            key(question.id) {
                QuizExplanationAndMetadata(
                    state = state,
                    explanationHtml = explanationHtml,
                    metadataSections = metadataSections,
                    onHighlightAdd = onHighlightAdd,
                    onHighlightRemove = onHighlightRemove,
                    onHighlightColorChange = onHighlightColorChange,
                    linkHandler = linkHandler,
                    mediaClick = mediaClick,
                    onShowSnackbar = onShowSnackbar,
                )
            }
        }

        if (adaptive.useTwoPaneLayout) {
            val leftScrollState = key(state.currentQuestionIndex) { rememberScrollState() }
            val rightScrollState = key(state.currentQuestionIndex) { rememberScrollState() }

            LaunchedEffect(leftScrollState.isScrollInProgress, rightScrollState.isScrollInProgress) {
                if (leftScrollState.isScrollInProgress || rightScrollState.isScrollInProgress) {
                    highlightHostState.dismiss()
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = adaptive.horizontalPadding),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(leftScrollState)
                        .padding(top = 12.dp, bottom = bottomClearance + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    renderStemAndStudy()
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rightScrollState)
                        .padding(top = 12.dp, bottom = bottomClearance + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    renderAnswersAndExplanation()
                }
            }
        } else {
            val scrollState = key(state.currentQuestionIndex) { rememberScrollState() }

            LaunchedEffect(scrollState.isScrollInProgress) {
                if (scrollState.isScrollInProgress) {
                    highlightHostState.dismiss()
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = adaptive.horizontalPadding)
                    .padding(top = 12.dp, bottom = bottomClearance + 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                renderStemAndStudy()
                renderAnswersAndExplanation()
            }
        }
    }

    if (showLabsSheet) {
        LabsBottomSheet(onDismiss = { showLabsSheet = false })
    }
}
