package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.adaptive.LocalAdaptiveLayoutInfo
import com.medqb.app.shared.ui.components.ToolbarFloatingActionButton

data class QuizBottomToolbarUiState(
    val currentQuestionIndex: Int,
    val totalQuestions: Int,
    val hasPreviousQuestion: Boolean,
    val hasNextQuestion: Boolean,
    val questionId: Long = 0L,
    val showSubmitButton: Boolean = false,
    val canSubmit: Boolean = false,
    val isCurrentQuestionMarked: Boolean = false,
    val canMark: Boolean = true,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuizFloatingToolbar(
    uiState: QuizBottomToolbarUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJumpTo: () -> Unit,
    onSubmit: () -> Unit = {},
    onToggleMark: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val motionScheme = MaterialTheme.motionScheme
    val isExpanded = LocalAdaptiveLayoutInfo.current.isMediumOrWider
    val currentQuestionNumber = uiState.currentQuestionIndex + 1
    val questionLabel = "$currentQuestionNumber / ${uiState.totalQuestions}"
    val itemSpacing = if (isExpanded) 8.dp else 4.dp
    val toolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors()

    Row(
        modifier = modifier.padding(horizontal = if (isExpanded) 24.dp else 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            colors = toolbarColors,
            contentPadding = FloatingToolbarDefaults.ContentPadding,
            expandedShadowElevation = if (uiState.showSubmitButton) {
                FloatingToolbarDefaults.ContainerExpandedElevationWithFab
            } else {
                FloatingToolbarDefaults.ContainerExpandedElevation
            },
            leadingContent = {
                QuizToolbarDirectionalButton(
                    isExpanded = isExpanded,
                    label = "Prev",
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Previous question",
                    iconLeading = true,
                    enabled = uiState.hasPreviousQuestion,
                    onClick = onPrevious,
                )
            },
            trailingContent = {
                QuizToolbarDirectionalButton(
                    isExpanded = isExpanded,
                    label = "Next",
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Next question",
                    iconLeading = false,
                    enabled = uiState.hasNextQuestion,
                    onClick = onNext,
                )
            },
            content = {
                val jumpPadding = if (isExpanded) {
                    ButtonDefaults.ContentPadding
                } else {
                    PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                }

                FilledTonalButton(
                    onClick = onJumpTo,
                    contentPadding = jumpPadding,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.semantics {
                        val markSuffix = if (uiState.isCurrentQuestionMarked) ", marked" else ""
                        contentDescription = "Question $currentQuestionNumber of ${uiState.totalQuestions}$markSuffix. Tap to jump."
                    },
                ) {
                    Text(
                        text = questionLabel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }

                Spacer(modifier = Modifier.width(itemSpacing))

                IconToggleButton(
                    checked = uiState.isCurrentQuestionMarked,
                    onCheckedChange = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleMark()
                    },
                    enabled = uiState.canMark,
                    colors = IconButtonDefaults.iconToggleButtonColors(
                        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.testTag("quiz_mark_button"),
                ) {
                    key(uiState.questionId, uiState.currentQuestionIndex) {
                        AnimatedContent(
                            targetState = uiState.isCurrentQuestionMarked,
                            transitionSpec = {
                                val enter = if (targetState) {
                                    fadeIn(animationSpec = motionScheme.fastEffectsSpec()) +
                                        scaleIn(initialScale = 0.85f, animationSpec = motionScheme.fastSpatialSpec())
                                } else {
                                    fadeIn(animationSpec = motionScheme.fastEffectsSpec())
                                }
                                enter.togetherWith(fadeOut(animationSpec = motionScheme.fastEffectsSpec()))
                            },
                            label = "QuizMarkAnimation",
                        ) { marked ->
                            Icon(
                                imageVector = if (marked) Icons.Rounded.Flag else Icons.Rounded.OutlinedFlag,
                                contentDescription = if (marked) "Unmark question" else "Mark question",
                            )
                        }
                    }
                }
            },
        )

        ToolbarFloatingActionButton(
            visible = uiState.showSubmitButton,
            icon = Icons.Rounded.Check,
            contentDescription = "Submit",
            enabled = uiState.canSubmit,
            toolbarColors = toolbarColors,
            onClick = onSubmit,
            modifier = Modifier.testTag("quiz_submit_fab"),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QuizToolbarDirectionalButton(
    isExpanded: Boolean,
    label: String,
    icon: ImageVector,
    contentDescription: String,
    iconLeading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    if (isExpanded) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
        ) {
            if (iconLeading) {
                Icon(imageVector = icon, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLargeEmphasized,
            )
            if (!iconLeading) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(imageVector = icon, contentDescription = null)
            }
        }
    } else {
        IconButton(
            onClick = onClick,
            enabled = enabled,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
            )
        }
    }
}
