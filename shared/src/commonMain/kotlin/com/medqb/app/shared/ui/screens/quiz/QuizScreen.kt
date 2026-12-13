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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.HtmlSanitizer
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.ui.LocalIoDispatcher
import com.medqb.app.shared.ui.adaptive.LocalAdaptiveLayoutInfo
import com.medqb.app.shared.ui.components.ContentMaxWidth
import com.medqb.app.shared.ui.components.ResponsiveContentContainer
import com.medqb.app.shared.ui.media.BoundedLruCache
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.ui.richtext.RichTextHighlightHost
import com.medqb.app.shared.ui.richtext.RichTextScaleProvider
import com.medqb.app.shared.ui.richtext.parser.QuestionHtmlExtractor
import com.medqb.app.shared.ui.richtext.rememberRichTextHighlightHostState
import com.medqb.app.shared.ui.screens.quiz.labs.LabsBottomSheet
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.withContext

private data class PreparedQuestionCacheKey(
    val question: Question,
    val answers: List<Answer>,
)

/**
 * Small bounded LRU cache of prepared question HTML payloads so popping back from
 * `MediaViewer`, `HtmlViewer`, or `Settings` renders the question and its inline
 * media synchronously on frame 0 without flashing a loading indicator.
 */
internal object PreparedQuestionContentCache {
    private val entries = BoundedLruCache<PreparedQuestionCacheKey, PreparedQuestionContent>(maxEntries = 16)

    fun get(question: Question, answers: List<Answer>): PreparedQuestionContent? =
        entries.get(PreparedQuestionCacheKey(question, answers))

    fun put(question: Question, answers: List<Answer>, value: PreparedQuestionContent) {
        entries.put(PreparedQuestionCacheKey(question, answers), value)
    }

    fun clear() = entries.clear()
}

internal data class PreparedQuestionContent(
    val questionId: Long,
    val questionHtml: String,
    val hintHtml: String?,
    val explanationHtml: String,
    val sanitizedAnswers: Map<Long, String>,
    val hasKeyInfo: Boolean,
    val mediaFiles: List<String>,
)

internal fun prepareQuestionContent(
    question: Question,
    answers: List<Answer>,
): PreparedQuestionContent {
    val questionParts = QuestionHtmlExtractor.extractQuestionHtmlParts(question.question)
    val questionHtml = questionParts.contentHtml.ifBlank { "<p>Question content unavailable.</p>" }
    val explanationHtml = HtmlSanitizer.sanitizeForRichText(question.explanation)
    val sanitizedAnswers = answers.associate { answer ->
        val normalized = HtmlSanitizer.normalizeAnswerHtml(answer.answerText)
        val sanitized = HtmlSanitizer.sanitizeForRichText(normalized)
        answer.answerId to sanitized
    }
    return PreparedQuestionContent(
        questionId = question.id,
        questionHtml = questionHtml,
        hintHtml = questionParts.hintHtml,
        explanationHtml = explanationHtml,
        sanitizedAnswers = sanitizedAnswers,
        hasKeyInfo = HtmlSanitizer.hasKeyInfo(questionHtml),
        mediaFiles = HtmlSanitizer.collectMediaFiles(question),
    )
}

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
    val uriHandler = LocalUriHandler.current
    val linkHandler: (String) -> Unit = remember(mediaHandler, uriHandler) {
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

    val ioContext = LocalIoDispatcher.current
    val cachedPrepared = remember(question, answers) {
        question?.let { PreparedQuestionContentCache.get(it, answers) }
    }
    val prepared by produceState<PreparedQuestionContent?>(
        initialValue = cachedPrepared,
        question,
        answers,
        ioContext,
    ) {
        value = when {
            question == null -> null
            cachedPrepared != null -> cachedPrepared
            else -> withContext(ioContext) {
                prepareQuestionContent(question, answers).also {
                    PreparedQuestionContentCache.put(question, answers, it)
                }
            }
        }
    }

    LaunchedEffect(question?.id, prepared?.questionId, prepared?.mediaFiles) {
        if (question == null) {
            mediaHandler.reset()
        } else {
            val ready = prepared
            if (ready != null && ready.questionId == question.id) {
                mediaHandler.updateMedia(question.id, ready.mediaFiles)
            }
        }
    }

    var lastRendered by remember { mutableStateOf<Pair<QuizUiState, PreparedQuestionContent>?>(null) }
    val matchingPrepared = prepared?.takeIf { question != null && it.questionId == question.id }
    val displayPair = when {
        question == null -> {
            lastRendered = null
            null
        }
        matchingPrepared != null -> {
            val pair = state to matchingPrepared
            lastRendered = pair
            pair
        }
        else -> lastRendered
    }

    if (displayPair == null) {
        if (question == null) {
            QuizPlaceholderState(
                isLoading = state.isLoading,
                errorMessage = state.errorMessage,
                onRetry = onRetry,
                onNavigateHome = onNavigateHome,
                modifier = modifier,
            )
        }
        return
    }

    val displayState = displayPair.first
    val displayQuestion = displayState.currentQuestion ?: return
    val displayAnswers = displayState.currentAnswers
    val activeContent = displayPair.second
    val metadataSections = remember(displayQuestion) { computeMetadataSections(displayQuestion) }

    val correctAnswerId = displayState.correctAnswerId
    val answerPercentages = remember(displayAnswers) { computeAnswerPercentages(displayAnswers) }
    var keyInfoToggled by rememberSaveable(displayQuestion.id) { mutableStateOf<Boolean?>(null) }
    val isKeyInfoActive = keyInfoToggled ?: displayState.isResultRevealed
    var attendingTipVisible by rememberSaveable(displayQuestion.id) { mutableStateOf(false) }
    var showLabsSheet by rememberSaveable { mutableStateOf(false) }

    val adaptive = LocalAdaptiveLayoutInfo.current
    val highlightHostState = rememberRichTextHighlightHostState(displayQuestion.id)

    RichTextHighlightHost(
        state = highlightHostState,
        modifier = modifier.fillMaxSize(),
    ) {
        val renderStemAndStudy: @Composable () -> Unit = {
            key(displayQuestion.id) {
                QuestionStemCard(
                    questionId = displayQuestion.id,
                    questionHtml = activeContent.questionHtml,
                    highlights = displayState.questionHighlights,
                    isKeyInfoActive = isKeyInfoActive,
                    onHighlightAdd = onHighlightAdd,
                    onHighlightRemove = onHighlightRemove,
                    onHighlightColorChange = onHighlightColorChange,
                    linkHandler = linkHandler,
                    mediaClick = mediaClick,
                    onShowSnackbar = onShowSnackbar,
                )
            }

            key(displayQuestion.id) {
                QuizStudySection(
                    questionId = displayQuestion.id,
                    doctorAvatarSeed = displayState.doctorAvatarSeed,
                    hasKeyInfo = activeContent.hasKeyInfo,
                    isKeyInfoActive = isKeyInfoActive,
                    onToggleKeyInfo = {
                        highlightHostState.dismiss()
                        keyInfoToggled = !isKeyInfoActive
                    },
                    hasAttendingTip = activeContent.hintHtml != null,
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
                    hintHtml = activeContent.hintHtml,
                    linkHandler = linkHandler,
                    mediaClick = mediaClick,
                )
            }
        }

        val renderAnswersAndExplanation: @Composable () -> Unit = {
            key(displayQuestion.id) {
                AnswerOptions(
                    questionId = displayQuestion.id,
                    answers = displayAnswers,
                    sanitizedAnswers = activeContent.sanitizedAnswers,
                    selectedAnswerId = displayState.selectedAnswerId,
                    correctAnswerId = correctAnswerId,
                    answerSubmitted = displayState.isResultRevealed,
                    answerPercentages = answerPercentages,
                    onAnswerSelected = { answerId ->
                        highlightHostState.dismiss()
                        onAnswerSelected(answerId)
                    },
                    onLinkClick = linkHandler,
                    onMediaClick = mediaClick,
                )
            }

            key(displayQuestion.id) {
                QuizExplanationAndMetadata(
                    state = displayState,
                    explanationHtml = activeContent.explanationHtml,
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
            val leftScrollState = key(displayQuestion.id) { rememberScrollState() }
            val rightScrollState = key(displayQuestion.id) { rememberScrollState() }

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
            val scrollState = key(displayQuestion.id) { rememberScrollState() }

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
