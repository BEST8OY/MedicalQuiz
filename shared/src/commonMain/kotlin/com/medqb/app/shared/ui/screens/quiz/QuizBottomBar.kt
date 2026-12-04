package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.OutlinedFlag
import androidx.compose.material3.Button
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
import com.medqb.app.shared.ui.theme.exitSpatialSpec

data class QuizBottomToolbarUiState(
    val currentQuestionIndex: Int,
    val totalQuestions: Int,
    val hasPreviousQuestion: Boolean,
    val hasNextQuestion: Boolean,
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

    HorizontalFloatingToolbar(
        expanded = true,
        modifier = modifier.padding(horizontal = if (isExpanded) 24.dp else 16.dp),
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
        contentPadding = FloatingToolbarDefaults.ContentPadding,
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
            AnimatedVisibility(
                visible = uiState.showSubmitButton,
                enter = expandHorizontally(animationSpec = motionScheme.defaultSpatialSpec()) +
                    fadeIn(animationSpec = motionScheme.defaultEffectsSpec()),
                exit = shrinkHorizontally(animationSpec = exitSpatialSpec()) +
                    fadeOut(animationSpec = motionScheme.fastEffectsSpec())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onSubmit,
                        enabled = uiState.canSubmit,
                        contentPadding = if (isExpanded) ButtonDefaults.ContentPadding else PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(text = "Submit")
                    }
                    Spacer(modifier = Modifier.width(itemSpacing))
                }
            }

            val jumpContent: @Composable () -> Unit = {
                Text(
                    text = questionLabel,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
            }

            val jumpModifier = Modifier.semantics {
                val markSuffix = if (uiState.isCurrentQuestionMarked) ", marked" else ""
                contentDescription = "Question $currentQuestionNumber of ${uiState.totalQuestions}$markSuffix. Tap to jump."
            }
            val jumpPadding = if (isExpanded) {
                ButtonDefaults.ContentPadding
            } else {
                PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            }

            // Emphasize at most one action in the toolbar: Submit takes precedence when visible.
            if (uiState.showSubmitButton) {
                TextButton(
                    onClick = onJumpTo,
                    contentPadding = jumpPadding,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = jumpModifier,
                ) {
                    jumpContent()
                }
            } else {
                FilledTonalButton(
                    onClick = onJumpTo,
                    contentPadding = jumpPadding,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = jumpModifier,
                ) {
                    jumpContent()
                }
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
    )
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
