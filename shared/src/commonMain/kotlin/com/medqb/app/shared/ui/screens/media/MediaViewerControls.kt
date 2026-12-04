package com.medqb.app.shared.ui.screens.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.theme.exitSpatialSpec

internal enum class MediaControlsLayout {
    None,
    OverlayOnly,
    InfoOnly,
    OverlayAndInfo,
}

internal fun resolveControlsLayout(hasOverlay: Boolean, hasDescription: Boolean): MediaControlsLayout = when {
    hasOverlay && hasDescription -> MediaControlsLayout.OverlayAndInfo
    hasOverlay -> MediaControlsLayout.OverlayOnly
    hasDescription -> MediaControlsLayout.InfoOnly
    else -> MediaControlsLayout.None
}

@Composable
private fun rememberTransitionAlpha(animatedVisibilityScope: AnimatedVisibilityScope?): Float {
    return animatedVisibilityScope?.transition?.animateFloat(
        transitionSpec = { MaterialTheme.motionScheme.defaultEffectsSpec() },
        label = "chromeAlpha"
    ) { state ->
        when (state) {
            androidx.compose.animation.EnterExitState.PreEnter -> 0f
            androidx.compose.animation.EnterExitState.Visible -> 1f
            androidx.compose.animation.EnterExitState.PostExit -> 0f
        }
    }?.value ?: 1f
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MediaViewerTopBar(
    showUI: Boolean,
    mediaFilesCount: Int,
    pagerState: PagerState,
    currentFileName: String,
    onBack: () -> Unit,
    onSaveMedia: ((String) -> Unit)?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    modifier: Modifier = Modifier,
) {
    val transitionAlpha = rememberTransitionAlpha(animatedVisibilityScope)
    val transparentButtonColors = IconButtonDefaults.iconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )

    AnimatedVisibility(
        visible = showUI,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            slideInVertically(
                initialOffsetY = { -it },
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            ),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.fastEffectsSpec()) +
            slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = exitSpatialSpec(),
            ),
        modifier = modifier.graphicsLayer { alpha = transitionAlpha },
    ) {
        CenterAlignedTopAppBar(
            modifier = Modifier.fillMaxWidth(),
            windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
            ),
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    colors = transparentButtonColors,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            },
            title = {
                if (mediaFilesCount > 1) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / $mediaFilesCount",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                    }
                }
            },
            actions = {
                if (onSaveMedia != null) {
                    IconButton(
                        onClick = { onSaveMedia(currentFileName) },
                        colors = transparentButtonColors,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = "Save media",
                        )
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MediaViewerBottomBar(
    showUI: Boolean,
    controlsLayout: MediaControlsLayout,
    showOverlay: Boolean,
    onShowOverlayChange: (Boolean) -> Unit,
    onShowInfo: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    modifier: Modifier = Modifier,
) {
    val transitionAlpha = rememberTransitionAlpha(animatedVisibilityScope)

    val hasControls = controlsLayout != MediaControlsLayout.None
    val controlsEnterEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val controlsExitEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    AnimatedVisibility(
        visible = showUI && hasControls,
        enter = fadeIn(animationSpec = controlsEnterEffects) +
            slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight / 3 },
                animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            ),
        exit = fadeOut(animationSpec = controlsExitEffects) +
            slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight / 3 },
                animationSpec = exitSpatialSpec(),
            ),
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
            .graphicsLayer { alpha = transitionAlpha },
    ) {
        MediaViewerFloatingToolbar(
            type = controlsLayout,
            showOverlay = showOverlay,
            onShowOverlayChange = onShowOverlayChange,
            onShowInfo = onShowInfo,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MediaViewerFloatingToolbar(
    type: MediaControlsLayout,
    showOverlay: Boolean,
    onShowOverlayChange: (Boolean) -> Unit,
    onShowInfo: () -> Unit,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (type == MediaControlsLayout.OverlayOnly || type == MediaControlsLayout.OverlayAndInfo) {
                ToggleButton(
                    checked = showOverlay,
                    onCheckedChange = onShowOverlayChange,
                    colors = ToggleButtonDefaults.colors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                ) {
                    Icon(
                        imageVector = if (showOverlay) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (showOverlay) "Hide overlay" else "Show overlay",
                    )
                    Spacer(modifier = Modifier.size(ToggleButtonDefaults.IconSpacing))
                    Text(
                        text = "Overlay",
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            if (type == MediaControlsLayout.InfoOnly || type == MediaControlsLayout.OverlayAndInfo) {
                TextButton(
                    onClick = onShowInfo,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Show info",
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = "Info",
                        maxLines = 1,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
