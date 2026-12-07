package com.medqb.app.shared.ui.screens.filter

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.medqb.app.shared.ui.components.SnackbarBottomClearanceEffect
import com.medqb.app.shared.ui.theme.exitSpatialSpec
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.medqb.app.shared.viewmodel.state.FilterPane

private val FilterPane.icon: ImageVector
    get() = when (this) {
        FilterPane.Filters -> Icons.Filled.FilterAlt
        FilterPane.History -> Icons.Filled.History
    }

private val FilterPane.label: String
    get() = when (this) {
        FilterPane.Filters -> "Filter"
        FilterPane.History -> "History"
    }

@Composable
internal fun FilterPaneScaffold(
    selectedPane: FilterPane,
    onPaneSelected: (FilterPane) -> Unit,
    showPaneToolbar: Boolean,
    showStartAction: Boolean = false,
    canStartQuiz: Boolean = false,
    onStartQuiz: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    SnackbarBottomClearanceEffect(clearance = 80.dp, active = showPaneToolbar)

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        ) {
            content()
        }

        if (showPaneToolbar) {
            FilterPaneFloatingToolbar(
                selectedPane = selectedPane,
                onPaneSelected = onPaneSelected,
                showStartAction = showStartAction,
                canStartQuiz = canStartQuiz,
                onStartQuiz = onStartQuiz,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .navigationBarsPadding()
                    .zIndex(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FilterPaneFloatingToolbar(
    selectedPane: FilterPane,
    onPaneSelected: (FilterPane) -> Unit,
    showStartAction: Boolean,
    canStartQuiz: Boolean,
    onStartQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val toolbarColors = FloatingToolbarDefaults.standardFloatingToolbarColors()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            colors = toolbarColors,
        ) {
            val panes = FilterPane.entries
            Row(
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                panes.forEachIndexed { index, pane ->
                    FilterPaneItem(
                        pane = pane,
                        selected = selectedPane == pane,
                        shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            panes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        },
                        onClick = { onPaneSelected(pane) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showStartAction,
            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                expandHorizontally(motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Start),
            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                shrinkHorizontally(exitSpatialSpec(), shrinkTowards = Alignment.Start),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(8.dp))
                StartQuizFloatingActionButton(
                    enabled = canStartQuiz,
                    toolbarColors = toolbarColors,
                    onClick = onStartQuiz,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StartQuizFloatingActionButton(
    enabled: Boolean,
    toolbarColors: FloatingToolbarColors,
    onClick: () -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (enabled) toolbarColors.fabContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "startQuizFabContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (enabled) toolbarColors.fabContentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "startQuizFabContentColor",
    )

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = FloatingActionButtonDefaults.shape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = if (enabled) 6.dp else 0.dp,
        modifier = Modifier
            .size(56.dp)
            .semantics {
                contentDescription = "Start Quiz"
                role = Role.Button
            }
            .testTag("filter_start_quiz_fab"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FilterPaneItem(
    pane: FilterPane,
    selected: Boolean,
    shapes: ToggleButtonShapes,
    onClick: () -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme

    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        shapes = shapes,
        colors = ToggleButtonDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(motionScheme.defaultEffectsSpec()) +
                expandHorizontally(motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Start),
            exit = fadeOut(motionScheme.fastEffectsSpec()) +
                shrinkHorizontally(
                    animationSpec = exitSpatialSpec(),
                    shrinkTowards = Alignment.Start
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = pane.icon,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.size(ToggleButtonDefaults.IconSpacing))
            }
        }
        Text(
            text = pane.label,
            maxLines = 1,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
