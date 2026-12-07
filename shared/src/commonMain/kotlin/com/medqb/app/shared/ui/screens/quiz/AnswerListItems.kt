package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.toPath
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.ui.richtext.RichText
import com.medqb.app.shared.ui.richtext.RichTextPalette
import com.medqb.app.shared.ui.richtext.rememberRichTextPalette
import kotlin.math.min

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnswerListItem(
    questionId: Long,
    answerId: Long,
    label: String,
    html: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    showResult: Boolean,
    percentage: Int?,
    enabled: Boolean,
    onClick: () -> Unit,
    onLinkClick: (String) -> Unit,
    onMediaClick: (String, String) -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }

    // Note: in "Instant Feedback" mode, the isSelected (primaryContainer) color is 
    // effectively skipped as showResult triggers simultaneously. It is preserved 
    // for potential "Select then Submit" modes and to drive other UI traits 
    // like elevation and badge shape morphing.
    val containerColor by animateColorAsState(
        targetValue = when {
            showResult && isCorrect -> MaterialTheme.colorScheme.secondaryContainer
            showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
            isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "containerColor"
    )

    val contentColor by animateColorAsState(
        targetValue = when {
            showResult && isCorrect -> MaterialTheme.colorScheme.onSecondaryContainer
            showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.onErrorContainer
            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "contentColor"
    )

    val leadingContent: @Composable () -> Unit = {
        val labelContainerColor by animateColorAsState(
            targetValue = when {
                showResult && isCorrect -> MaterialTheme.colorScheme.secondary
                showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                isSelected -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
            },
            animationSpec = motionScheme.defaultEffectsSpec()
        )
        val labelContentColor by animateColorAsState(
            targetValue = when {
                showResult && isCorrect -> MaterialTheme.colorScheme.onSecondary
                showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.onError
                isSelected -> MaterialTheme.colorScheme.onPrimary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            animationSpec = motionScheme.defaultEffectsSpec()
        )

        val targetShape = when {
            showResult && isCorrect -> MaterialShapes.Gem
            isSelected && !showResult -> MaterialShapes.Sunny
            else -> MaterialShapes.Pill
        }

        MorphingMaterialShapeBadge(
            targetShape = targetShape,
            backgroundColor = labelContainerColor,
            size = 40.dp,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            AnimatedContent(
                targetState = label,
                transitionSpec = {
                    fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) togetherWith
                        fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                },
                label = "label"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = labelContentColor
                )
            }
        }
    }

    val trailingTextColor by animateColorAsState(
        targetValue = when {
            showResult && isCorrect -> MaterialTheme.colorScheme.onSecondaryContainer
            showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.onErrorContainer
            isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "trailingTextColor"
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            showResult && isSelected && isCorrect -> MaterialTheme.colorScheme.secondary
            showResult && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
            isSelected && !showResult -> MaterialTheme.colorScheme.primary
            else -> Color.Transparent
        },
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "borderColor"
    )

    val answerPalette = rememberAnswerRichTextPalette(
        showResult = showResult,
        isSelected = isSelected,
        isCorrect = isCorrect,
    )

    val trailingContent: @Composable () -> Unit = {
        AnimatedContent(
            targetState = showResult to percentage,
            transitionSpec = {
                fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) togetherWith
                    fadeOut(animationSpec = motionScheme.fastEffectsSpec())
            },
            label = "trailingContent"
        ) { (show, pct) ->
            when {
                show && pct != null -> {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = trailingTextColor,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                else -> Spacer(modifier = Modifier.size(4.dp))
            }
        }
    }

    val stateDescription = when {
        showResult && isSelected && isCorrect -> "Your choice, correct"
        showResult && isCorrect -> "Correct answer"
        showResult && isSelected && !isCorrect -> "Your choice, incorrect"
        isSelected -> "Selected"
        else -> "Not selected"
    }

    val itemShapes = ListItemDefaults.segmentedShapes(index = 0, count = 1)
    val borderModifier = if (borderColor != Color.Transparent) {
        Modifier.border(width = 1.5.dp, color = borderColor, shape = itemShapes.shape)
    } else {
        Modifier
    }

    SegmentedListItem(
        selected = isSelected,
        onClick = onClick,
        shapes = itemShapes,
        colors = ListItemDefaults.segmentedColors(
            containerColor = containerColor,
            selectedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            contentColor = contentColor,
            selectedContentColor = contentColor,
            disabledContentColor = contentColor,
            leadingContentColor = contentColor,
            selectedLeadingContentColor = contentColor,
            disabledLeadingContentColor = contentColor,
            trailingContentColor = trailingTextColor,
            selectedTrailingContentColor = trailingTextColor,
            disabledTrailingContentColor = trailingTextColor
        ),
        elevation = ListItemDefaults.elevation(),
        enabled = enabled,
        interactionSource = interactionSource,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        modifier = Modifier
            .fillMaxWidth()
            .then(borderModifier)
            .semantics {
                this.stateDescription = stateDescription
            },
        content = {
            RichText(
                html = html,
                onLinkClick = onLinkClick,
                onMediaWithOwnerClick = onMediaClick,
                mediaOwnerPrefix = "q$questionId:answer:$answerId",
                showSelectedHighlight = showResult,
                palette = answerPalette,
            )
        }
    )
}

@Composable
private fun rememberAnswerRichTextPalette(
    showResult: Boolean,
    isSelected: Boolean,
    isCorrect: Boolean,
): RichTextPalette {
    val colors = MaterialTheme.colorScheme
    val linkAndDictionaryColor: Color
    val abstractColor: Color
    val selectedBg: Color
    val selectedFg: Color

    when {
        showResult && isCorrect -> {
            linkAndDictionaryColor = colors.onSecondaryContainer
            abstractColor = colors.onSecondaryContainer
            selectedBg = colors.secondary
            selectedFg = colors.onSecondary
        }
        showResult && isSelected && !isCorrect -> {
            linkAndDictionaryColor = colors.onErrorContainer
            abstractColor = colors.onErrorContainer
            selectedBg = colors.error
            selectedFg = colors.onError
        }
        isSelected -> {
            linkAndDictionaryColor = colors.onPrimaryContainer
            abstractColor = colors.onPrimaryContainer
            selectedBg = colors.primary
            selectedFg = colors.onPrimary
        }
        else -> {
            linkAndDictionaryColor = colors.primary
            abstractColor = colors.onSurfaceVariant
            selectedBg = colors.primaryContainer
            selectedFg = colors.onPrimaryContainer
        }
    }

    return rememberRichTextPalette(
        dictionaryText = linkAndDictionaryColor,
        linkText = linkAndDictionaryColor,
        abstractText = abstractColor,
        selectedBackground = selectedBg,
        selectedText = selectedFg,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MorphingMaterialShapeBadge(
    targetShape: RoundedPolygon,
    backgroundColor: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val morphSpatialSpec = motionScheme.defaultSpatialSpec<Float>()

    var previousShape by remember { mutableStateOf(targetShape) }
    var currentShape by remember { mutableStateOf(targetShape) }
    val progress = remember { Animatable(1f) }
    val cachedPath = remember { Path() }
    val matrix = remember { Matrix() }

    LaunchedEffect(targetShape) {
        if (targetShape != currentShape) {
            previousShape = currentShape
            currentShape = targetShape
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = morphSpatialSpec)
        }
    }

    val morph = remember(previousShape, currentShape) { Morph(previousShape, currentShape) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .drawWithCache {
                val minDimension = min(this@drawWithCache.size.width, this@drawWithCache.size.height)
                cachedPath.rewind()
                val shapePath = morph.toPath(
                    progress = progress.value,
                    path = cachedPath,
                    startAngle = 0
                )
                shapePath.transform(
                    matrix.apply {
                        resetToPivotedTransform(
                            pivotX = 0.5f,
                            pivotY = 0.5f,
                            translationX = this@drawWithCache.size.width / 2f,
                            translationY = this@drawWithCache.size.height / 2f,
                            scaleX = minDimension,
                            scaleY = minDimension
                        )
                    }
                )
                onDrawBehind {
                    drawPath(path = shapePath, color = backgroundColor, style = Fill)
                }
            }
    ) {
        content()
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnswerOptions(
    answers: List<Answer>,
    sanitizedAnswers: Map<Long, String>,
    selectedAnswerId: Int?,
    correctAnswerId: Int?,
    answerSubmitted: Boolean,
    answerPercentages: Map<Long, Int?>,
    onAnswerSelected: (Long) -> Unit,
    onLinkClick: (String) -> Unit,
    onMediaClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    questionId: Long = 0L,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        answers.forEachIndexed { index, answer ->
            val label = ('A'.code + index).toChar().toString()
            val html = sanitizedAnswers[answer.answerId].orEmpty()
            val isSelected = answer.answerId.toInt() == selectedAnswerId
            val isCorrect = answer.answerId.toInt() == correctAnswerId
            val percentage = answerPercentages[answer.answerId]

            key(questionId, answer.answerId) {
                AnswerListItem(
                    questionId = questionId,
                    answerId = answer.answerId,
                    label = label,
                    html = html,
                    isSelected = isSelected,
                    isCorrect = isCorrect,
                    showResult = answerSubmitted,
                    percentage = percentage,
                    enabled = true,
                    onClick = {
                        if (!answerSubmitted) {
                            onAnswerSelected(answer.answerId)
                        }
                    },
                    onLinkClick = onLinkClick,
                    onMediaClick = onMediaClick
                )
            }
        }
    }
}
