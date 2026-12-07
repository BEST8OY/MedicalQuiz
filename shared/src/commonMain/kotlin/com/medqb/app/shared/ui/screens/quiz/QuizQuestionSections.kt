package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.TextHighlight
import com.medqb.app.shared.ui.richtext.RichText
import com.medqb.app.shared.ui.richtext.RichTextHighlightConfig
import com.medqb.app.shared.viewmodel.state.QuizUiState

internal fun computeAnswerPercentages(answers: List<Answer>): Map<Long, Int?> {
    val total = answers.sumOf { it.correctPercentage ?: 0 }
    if (total == 0) {
        return answers.associate { it.answerId to null }
    }
    val exactPercentages = answers.map { answer ->
        val count = answer.correctPercentage ?: 0
        answer.answerId to ((count * 100.0) / total)
    }
    val floored = exactPercentages.map { it.first to it.second.toInt() }
    val remainders = exactPercentages.mapIndexed { index, pair ->
        index to (pair.second - floored[index].second)
    }
    val deficit = 100 - floored.sumOf { it.second }
    val indicesToIncrement = remainders.sortedByDescending { it.second }.take(deficit).map { it.first }.toSet()

    return floored.mapIndexed { index, pair ->
        pair.first to (pair.second + if (index in indicesToIncrement) 1 else 0)
    }.toMap()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun QuizPlaceholderState(
    isLoading: Boolean,
    errorMessage: String?,
    onRetry: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val defaultEffectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn(animationSpec = defaultEffectsSpec),
            exit = fadeOut(animationSpec = defaultEffectsSpec),
        ) {
            LoadingIndicator(modifier = Modifier.testTag("quiz_loading_indicator"))
        }
        AnimatedVisibility(
            visible = !isLoading && errorMessage != null,
            enter = fadeIn(animationSpec = defaultEffectsSpec),
            exit = fadeOut(animationSpec = defaultEffectsSpec),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = "Unable to load question",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = onRetry) {
                    Text(text = "Retry")
                }
            }
        }
        AnimatedVisibility(
            visible = !isLoading && errorMessage == null,
            enter = fadeIn(animationSpec = defaultEffectsSpec),
            exit = fadeOut(animationSpec = defaultEffectsSpec),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp),
                    )
                }
                Text(
                    text = "No question selected",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Select a question to begin or return to the question bank.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(8.dp))
                FilledTonalButton(onClick = onNavigateHome) {
                    Text(text = "Return to Bank")
                }
            }
        }
    }
}

@Composable
internal fun QuestionStemCard(
    questionId: Long,
    questionHtml: String,
    highlights: List<TextHighlight>,
    isKeyInfoActive: Boolean,
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit,
    onHighlightRemove: (Long) -> Unit,
    onHighlightColorChange: (Long, HighlightColor) -> Unit,
    linkHandler: (String) -> Unit,
    mediaClick: (String, String) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit,
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 1.dp,
        ),
    ) {
        RichText(
            html = questionHtml,
            showSelectedHighlight = isKeyInfoActive,
            onLinkClick = linkHandler,
            onMediaWithOwnerClick = mediaClick,
            mediaOwnerPrefix = "q$questionId:stem",
            highlightConfig = RichTextHighlightConfig(
                section = HighlightSection.QUESTION,
                highlights = highlights,
                onHighlightAdd = onHighlightAdd,
                onHighlightRemove = onHighlightRemove,
                onHighlightColorChange = onHighlightColorChange,
                onShowSnackbar = onShowSnackbar,
            ),
            modifier = Modifier.padding(16.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun QuizExplanationAndMetadata(
    state: QuizUiState,
    explanationHtml: String,
    metadataSections: List<MetadataSection>,
    onHighlightAdd: (HighlightSection, String, Int, Int, String, HighlightColor) -> Unit,
    onHighlightRemove: (Long) -> Unit,
    onHighlightColorChange: (Long, HighlightColor) -> Unit,
    linkHandler: (String) -> Unit,
    mediaClick: (String, String) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit,
) {
    val defaultEffectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val defaultSpatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()

    AnimatedVisibility(
        visible = state.isResultRevealed && explanationHtml.isNotBlank(),
        enter = fadeIn(
            animationSpec = defaultEffectsSpec,
        ) + expandVertically(
            animationSpec = defaultSpatialSpec,
        ),
        exit = ExitTransition.None,
    ) {
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 1.dp,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Explanation",
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                RichText(
                    html = explanationHtml,
                    showSelectedHighlight = state.isResultRevealed,
                    onLinkClick = linkHandler,
                    onMediaWithOwnerClick = mediaClick,
                    mediaOwnerPrefix = "q${state.currentQuestion?.id ?: 0L}:explanation",
                    highlightConfig = RichTextHighlightConfig(
                        section = HighlightSection.EXPLANATION,
                        highlights = state.explanationHighlights,
                        onHighlightAdd = onHighlightAdd,
                        onHighlightRemove = onHighlightRemove,
                        onHighlightColorChange = onHighlightColorChange,
                        onShowSnackbar = onShowSnackbar,
                    ),
                )
            }
        }
    }

    AnimatedVisibility(
        visible = state.showMetadata && state.isResultRevealed && metadataSections.isNotEmpty(),
        enter = fadeIn(
            animationSpec = defaultEffectsSpec,
        ) + expandVertically(
            animationSpec = defaultSpatialSpec,
        ),
        exit = ExitTransition.None,
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            QuestionMetadataCard(sections = metadataSections)
        }
    }

    AnimatedVisibility(
        visible = state.isResultRevealed && state.currentPerformance != null && state.isLoggingEnabled,
        enter = fadeIn(
            animationSpec = defaultEffectsSpec,
        ) + expandVertically(
            animationSpec = defaultSpatialSpec,
        ),
        exit = ExitTransition.None,
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            PerformanceCard(performance = state.currentPerformance)
        }
    }
}
