package com.medqb.app.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.expandHorizontally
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.theme.exitSpatialSpec
import kotlin.math.roundToInt

/**
 * Padding around the offscreen graphics layer matching Material 3's internal `FabVisibleNode`
 * so the 3dp paired-toolbar FAB spot shadow never clips while fading.
 *
 * Simplification note: if you ever want to remove this custom `GraphicsLayer` / `drawWithContent`
 * block in favor of plain `AnimatedVisibility(fadeIn + scaleIn + expandHorizontally(clip = false))`,
 * gate `shadowElevation` on `visible && enabled` (ramping 0.dp -> 3.dp as it appears) or drop the
 * FAB shadow to 0.dp so no elevation shadow extends beyond 56.dp while `alpha < 1f`.
 */
private val ShadowLayerPadding = 16.dp
private const val FabTargetScale = 0.8f
private val FabRestingElevation = 3.dp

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
    val shadowElevation by animateDpAsState(
        targetValue = if (enabled) FabRestingElevation else 0.dp,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "toolbarFabShadowElevation",
    )

    AnimatedVisibility(
        visible = visible,
        enter = expandHorizontally(
            animationSpec = motionScheme.defaultSpatialSpec(),
            expandFrom = Alignment.Start,
            clip = false,
        ),
        exit = shrinkHorizontally(
            animationSpec = exitSpatialSpec(),
            shrinkTowards = Alignment.Start,
            clip = false,
        ),
    ) {
        val fabAlpha by transition.animateFloat(
            transitionSpec = {
                when {
                    EnterExitState.PreEnter isTransitioningTo EnterExitState.Visible ->
                        motionScheme.defaultEffectsSpec()
                    else ->
                        motionScheme.fastEffectsSpec()
                }
            },
            label = "toolbarFabAlpha",
        ) { state ->
            if (state == EnterExitState.Visible) 1f else 0f
        }
        val fabScale by transition.animateFloat(
            transitionSpec = {
                when {
                    EnterExitState.PreEnter isTransitioningTo EnterExitState.Visible ->
                        motionScheme.defaultSpatialSpec()
                    else ->
                        exitSpatialSpec()
                }
            },
            label = "toolbarFabScale",
        ) { state ->
            if (state == EnterExitState.Visible) 1f else FabTargetScale
        }
        val graphicsLayer = rememberGraphicsLayer()

        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = onClick,
                enabled = enabled,
                shape = FloatingActionButtonDefaults.shape,
                color = containerColor,
                contentColor = contentColor,
                shadowElevation = shadowElevation,
                modifier = modifier
                    .size(56.dp)
                    .drawWithContent {
                        if (fabAlpha >= 1f && fabScale == 1f) {
                            drawContent()
                        } else {
                            val paddingPx = ShadowLayerPadding.roundToPx()
                            val paddedSize = IntSize(
                                width = size.width.roundToInt() + paddingPx * 2,
                                height = size.height.roundToInt() + paddingPx * 2,
                            )
                            graphicsLayer.apply {
                                topLeft = IntOffset(-paddingPx, -paddingPx)
                                pivotOffset = Offset(
                                    x = paddingPx + size.width / 2f,
                                    y = paddingPx + size.height / 2f,
                                )
                                alpha = fabAlpha
                                scaleX = fabScale
                                scaleY = fabScale
                            }
                            graphicsLayer.record(size = paddedSize) {
                                inset(paddingPx.toFloat()) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                            drawLayer(graphicsLayer)
                        }
                    }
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
