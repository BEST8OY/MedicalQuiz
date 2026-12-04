package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuizFloatingToolbar(
    uiState: QuizBottomToolbarUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJumpTo: () -> Unit,
    onSubmit: () -> Unit = {},
    onResetLogClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val isExpanded = LocalAdaptiveLayoutInfo.current.isMediumOrWider
    val currentQuestionNumber = uiState.currentQuestionIndex + 1
    val questionLabel = "$currentQuestionNumber / ${uiState.totalQuestions}"
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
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
                AnimatedVisibility(
                    visible = uiState.isCurrentQuestionMarked,
                    enter = expandHorizontally(animationSpec = motionScheme.fastSpatialSpec()) +
                        fadeIn(animationSpec = motionScheme.fastEffectsSpec()),
                    exit = shrinkHorizontally(animationSpec = exitSpatialSpec()) +
                        fadeOut(animationSpec = motionScheme.fastEffectsSpec())
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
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

            IconButton(onClick = { showResetDialog = true }) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset current question log",
                )
            }
        }
    )

    if (showResetDialog) {
        ResetQuestionLogDialog(
            onConfirm = {
                showResetDialog = false
                onResetLogClick()
            },
            onDismiss = { showResetDialog = false },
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

@Composable
private fun ResetQuestionLogDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.DeleteSweep,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(
                text = "Reset Question Log?",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = "This will clear your previous attempts and statistics for this question. This action cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Reset",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
