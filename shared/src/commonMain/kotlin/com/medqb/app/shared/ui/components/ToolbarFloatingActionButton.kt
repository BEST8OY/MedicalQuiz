package com.medqb.app.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingToolbarColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.theme.exitSpatialSpec

/**
 * Detached 56dp M3 Expressive FAB paired alongside a floating toolbar,
 * handling horizontal reveal/dismissal with an 8dp leading gap and animating
 * smoothly between toolbar FAB colors and disabled surface styling.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ToolbarFloatingActionButton(
    visible: Boolean,
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    toolbarColors: FloatingToolbarColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (enabled) toolbarColors.fabContainerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "toolbarFabContainerColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (enabled) toolbarColors.fabContentColor else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "toolbarFabContentColor",
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(motionScheme.defaultEffectsSpec()) +
            expandHorizontally(motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Start),
        exit = fadeOut(motionScheme.fastEffectsSpec()) +
            shrinkHorizontally(exitSpatialSpec(), shrinkTowards = Alignment.Start),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = onClick,
                enabled = enabled,
                shape = FloatingActionButtonDefaults.shape,
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = if (enabled) 6.dp else 0.dp,
                modifier = modifier
                    .size(56.dp)
                    .semantics {
                        this.contentDescription = contentDescription
                        role = Role.Button
                    },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
