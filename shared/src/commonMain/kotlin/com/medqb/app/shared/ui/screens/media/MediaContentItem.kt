package com.medqb.app.shared.ui.screens.media

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.medqb.app.shared.platform.MediaType
import com.medqb.app.shared.platform.MediaTypeUtils
import com.medqb.app.shared.platform.PlatformBackHandler
import com.medqb.app.shared.ui.media.MediaAspectRatioCache
import com.medqb.app.shared.ui.media.MediaMemoryCacheKeys
import com.medqb.app.shared.ui.media.mediaSharedElement
import com.medqb.app.shared.ui.media.mediaSharedElementKey
import kotlinx.coroutines.launch
import net.engawapg.lib.zoomable.rememberZoomState
import net.engawapg.lib.zoomable.zoomable

private const val DOUBLE_TAP_ZOOM = 2.5f
private const val MIN_SCALE = 1f

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MediaContent(
    fileName: String,
    isActivePage: Boolean,
    isSharedElementPage: Boolean = false,
    resetZoomTrigger: Int = 0,
    resolveMediaFilePath: (String) -> String,
    mediaFileExists: suspend (String) -> Boolean,
    onZoomChanged: (Boolean) -> Unit,
    onSingleTap: () -> Unit,
    overlayPath: String? = null,
    showOverlay: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val mediaType = remember(fileName) { MediaTypeUtils.fromFileName(fileName) }
    val filePath = remember(fileName, resolveMediaFilePath) { resolveMediaFilePath(fileName) }

    val fileExists by produceState(initialValue = true, fileName) {
        value = mediaFileExists(fileName)
    }

    Box(modifier = modifier) {
        when {
            !fileExists -> UnsupportedContent(fileName = fileName)
            mediaType == MediaType.IMAGE -> ImageContent(
                fileName = fileName,
                mediaFilePath = filePath,
                isActivePage = isActivePage,
                resetZoomTrigger = resetZoomTrigger,
                onZoomChanged = onZoomChanged,
                onSingleTap = onSingleTap,
                overlayPath = overlayPath,
                showOverlay = showOverlay,
                sharedTransitionScope = if (isSharedElementPage) sharedTransitionScope else null,
                animatedVisibilityScope = if (isSharedElementPage) animatedVisibilityScope else null,
            )
            mediaType == MediaType.VIDEO -> VideoContent(
                filePath = filePath,
                isActivePage = isActivePage,
            )
            mediaType == MediaType.AUDIO -> AudioContent(
                filePath = filePath,
                isActivePage = isActivePage,
            )
            else -> UnsupportedContent(fileName = fileName)
        }
    }
}

@Composable
private fun VideoContent(
    filePath: String,
    isActivePage: Boolean,
) {
    VideoPlayer(
        filePath = filePath,
        modifier = Modifier.fillMaxSize(),
        isActivePage = isActivePage,
    )
}

@Composable
private fun AudioContent(
    filePath: String,
    isActivePage: Boolean,
) {
    AudioPlayer(
        filePath = filePath,
        modifier = Modifier.fillMaxSize(),
        isActivePage = isActivePage,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun ImageContent(
    fileName: String,
    mediaFilePath: String,
    isActivePage: Boolean,
    resetZoomTrigger: Int = 0,
    onZoomChanged: (Boolean) -> Unit,
    onSingleTap: () -> Unit,
    overlayPath: String? = null,
    showOverlay: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    val coroutineScope = rememberCoroutineScope()
    val zoomState = rememberZoomState()
    val isZoomed by remember { derivedStateOf { zoomState.scale > MIN_SCALE + 0.01f } }

    // The in-place overlay must only be hidden while SharedTransitionScope is actually drawing
    // this element's content in the transition overlay, during the initial PreEnter frame before
    // SharedBoundsNode starts its bounds animation, or while the scene is exiting (PostExit
    // target). Relying on EnterExitState.Visible for settled state is unreliable because
    // SeekableTransitionState can leave the child transition at `PostExit -> Visible` after a
    // cancelled predictive-back gesture; checking `isTransitionActive` guarantees restoration once
    // the hero settles, while PreEnter and non-Visible targetState prevent frame-0/handoff flashes.
    val isSharedTransitionActive by remember(sharedTransitionScope) {
        derivedStateOf { sharedTransitionScope?.isTransitionActive == true }
    }
    val isOverlayTransitionActive by remember(sharedTransitionScope, animatedVisibilityScope) {
        derivedStateOf {
            val boundsActive = sharedTransitionScope?.isTransitionActive == true
            val transition = animatedVisibilityScope?.transition
            val isEntering = transition?.currentState == EnterExitState.PreEnter
            val isExiting = transition != null && transition.targetState != EnterExitState.Visible
            boundsActive || (sharedTransitionScope != null && (isEntering || isExiting))
        }
    }

    LaunchedEffect(isZoomed) {
        onZoomChanged(isZoomed)
    }

    val motionScheme = MaterialTheme.motionScheme
    val defaultSpatialFloatSpec = motionScheme.defaultSpatialSpec<Float>()

    // Uses sharedElement with Material 3 Expressive motionScheme for pure single-element
    // hero transition without duplicate image crossfade artifacts.
    val sharedElementKey = remember(fileName) { mediaSharedElementKey(fileName) }
    val sharedElementModifier = if (
        sharedTransitionScope != null &&
        animatedVisibilityScope != null
    ) {
        Modifier.mediaSharedElement(
            sharedElementKey = sharedElementKey,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
        )
    } else {
        Modifier
    }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val center = remember(containerSize) {
        if (containerSize.width > 0 && containerSize.height > 0) {
            Offset(containerSize.width / 2f, containerSize.height / 2f)
        } else {
            Offset.Zero
        }
    }

    // ── Back Gesture Strategy: Two-Stage Zoom Reset ────────────────────────────
    //
    // When the user is zoomed into an image (inspection mode), the system back gesture is
    // intercepted to smoothly reset the zoom to MIN_SCALE (1.0x) instead of immediately popping
    // the screen. Once reset, isZoomed becomes false, this handler disables itself, and the
    // next back gesture pops the screen normally — running the 1.0x → thumbnail shared element
    // transition cleanly without visual snapping.
    //
    // Why two stages instead of a single drag-to-dismiss gesture (Telegram / Google Photos)?
    //
    // A single-gesture zoomed dismiss would require an in-place fullscreen overlay within the
    // same composable hierarchy (not a separate navigation route) so that one persistent image
    // surface and its transform matrix can be continuously interpolated from an arbitrary
    // (scale, offset) back to the thumbnail bounds. This approach was considered and rejected
    // for this app for several reasons:
    //
    //   1. Compose's Modifier.sharedElement hardcodes renderOnlyWhenVisible = true, which
    //      renders the *target* composable (the unzoomed thumbnail) the instant the exit
    //      transition begins. If the user is at 2.5× zoom, the image visually snaps to 1.0×
    //      before the bounds animation even starts.
    //
    //   2. Modifier.sharedBounds renders both source and target simultaneously with a crossfade,
    //      producing duplicate image ghosting when the two surfaces have different scales.
    //
    //   3. An overlay-based media viewer would lose Navigation 3 integration: saved state
    //      survival across configuration changes, automatic backstack management, predictive
    //      back animation support, and the SharedTransitionLayout coordination with NavDisplay.
    //      Re-implementing all of this (plus the pager, bottom sheet, and save controls) inside
    //      a manual overlay adds significant architectural complexity.
    //
    //   4. The two-stage approach is a standard UX pattern that keeps the media viewer as a
    //      navigation destination with full lifecycle, saved state, and backstack support.
    //
    PlatformBackHandler(enabled = isActivePage && isZoomed && !isSharedTransitionActive) {
        coroutineScope.launch {
            zoomState.changeScale(
                targetScale = MIN_SCALE,
                position = center,
                animationSpec = defaultSpatialFloatSpec,
            )
        }
    }

    LaunchedEffect(resetZoomTrigger) {
        if (resetZoomTrigger > 0 && isActivePage && isZoomed) {
            zoomState.changeScale(
                targetScale = MIN_SCALE,
                position = center,
                animationSpec = defaultSpatialFloatSpec,
            )
        }
    }

    val platformContext = LocalPlatformContext.current
    val imageRequest = remember(mediaFilePath, platformContext) {
        buildNoCrossfadeImageRequest(
            context = platformContext,
            data = mediaFilePath,
            placeholderMemoryCacheKey = MediaMemoryCacheKeys.get(mediaFilePath),
        )
    }
    val overlayRequest = remember(overlayPath, platformContext) {
        overlayPath?.let { path ->
            buildNoCrossfadeImageRequest(context = platformContext, data = path)
        }
    }

    var imageAspectRatio by remember(mediaFilePath) {
        mutableStateOf(MediaAspectRatioCache.get(mediaFilePath))
    }
    var baseContentSize by remember(mediaFilePath) { mutableStateOf<Size?>(null) }
    var isOverlayLoaded by remember(overlayRequest) { mutableStateOf(false) }
    var overlayContentSize by remember(overlayRequest) { mutableStateOf<Size?>(null) }
    var overlayAspectRatio by remember(overlayRequest) { mutableStateOf<Float?>(null) }

    val showOverlayContent = overlayRequest != null &&
        showOverlay && !isOverlayTransitionActive && isOverlayLoaded
    val overlayAlpha = animateFloatAsState(
        targetValue = if (showOverlayContent) 1f else 0f,
        animationSpec = if (showOverlayContent) {
            motionScheme.defaultEffectsSpec()
        } else {
            motionScheme.fastEffectsSpec()
        },
        label = "overlayAlpha",
    )

    // The fitted box tracks the active image's own aspect ratio: the annotated view JPG when
    // visible, otherwise the base media image. Animating between them avoids distortion or base
    // edges peeking around the fully opaque annotated image when their aspect ratios differ slightly.
    val targetAspectRatio = if (showOverlayContent) {
        overlayAspectRatio ?: imageAspectRatio
    } else {
        imageAspectRatio
    }
    val animatedAspectRatio = remember(mediaFilePath) { Animatable(0f) }
    var hasAnimatedAspectRatio by remember(mediaFilePath) { mutableStateOf(false) }
    LaunchedEffect(targetAspectRatio, mediaFilePath) {
        val target = targetAspectRatio?.takeIf { it.isFinite() && it > 0f } ?: return@LaunchedEffect
        if (!hasAnimatedAspectRatio) {
            animatedAspectRatio.snapTo(target)
            hasAnimatedAspectRatio = true
        } else if (animatedAspectRatio.value != target) {
            // Critically damped so toggling between base and annotated aspect ratios stays
            // monotonic without rebounding or overshooting <= 0f.
            animatedAspectRatio.animateTo(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
    }
    val activeAspectRatio = (if (hasAnimatedAspectRatio) {
        animatedAspectRatio.value
    } else {
        targetAspectRatio
    })?.takeIf { it.isFinite() && it > 0f }
    val fittedImageModifier = activeAspectRatio?.let { Modifier.aspectRatio(it) } ?: Modifier.fillMaxSize()

    val activeContentSize = if (showOverlayContent) {
        overlayContentSize ?: baseContentSize
    } else {
        baseContentSize
    }
    LaunchedEffect(activeContentSize) {
        activeContentSize?.let { zoomState.setContentSize(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .clipToBounds()
            .zoomable(
                zoomState = zoomState,
                onDoubleTap = { position ->
                    val targetScale = if (zoomState.scale < 2f) DOUBLE_TAP_ZOOM else MIN_SCALE
                    zoomState.changeScale(targetScale, position, defaultSpatialFloatSpec)
                },
                onTap = { onSingleTap() },
            ),
        contentAlignment = Alignment.Center,
    ) {
        // Scope sharedElement inside fittedImageModifier so settled bounds match the centered image
        // proportions while SharedBoundsNode forwards fixed transition constraints unobstructed.
        Box(
            modifier = Modifier
                .then(fittedImageModifier)
                .then(sharedElementModifier),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = imageRequest,
                contentDescription = fileName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                onState = { state ->
                    if (state is AsyncImagePainter.State.Success) {
                        val size = state.painter.intrinsicSize
                        if (size.isSpecified && size.width > 0f && size.height > 0f) {
                            baseContentSize = size
                            imageAspectRatio = size.width / size.height
                            MediaAspectRatioCache.record(mediaFilePath, size)
                        }
                        state.result.memoryCacheKey?.let { key ->
                            MediaMemoryCacheKeys.record(mediaFilePath, key)
                        }
                    }
                },
            )

            // Keep the annotated view JPG mounted while overlayPath is present so toggles and
            // cancelled predictive-back gestures fade via alpha without tearing down or
            // reloading the overlay.
            if (overlayRequest != null) {
                AsyncImage(
                    model = overlayRequest,
                    contentDescription = if (showOverlayContent) "Overlay" else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = overlayAlpha.value },
                    contentScale = ContentScale.Fit,
                    onState = { state ->
                        isOverlayLoaded = state is AsyncImagePainter.State.Success
                        if (state is AsyncImagePainter.State.Success) {
                            val size = state.painter.intrinsicSize
                            if (size.isSpecified && size.width > 0f && size.height > 0f) {
                                overlayContentSize = size
                                overlayAspectRatio = size.width / size.height
                            }
                        }
                    },
                )
            }
        }
    }
}

private fun buildNoCrossfadeImageRequest(
    context: coil3.PlatformContext,
    data: String,
    placeholderMemoryCacheKey: coil3.memory.MemoryCache.Key? = null,
): ImageRequest = ImageRequest.Builder(context)
    .data(data)
    .crossfade(false)
    .placeholderMemoryCacheKey(placeholderMemoryCacheKey)
    .build()

@Composable
internal fun UnsupportedContent(
    fileName: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Unsupported Media",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = fileName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

