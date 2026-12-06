package com.medqb.app.shared.navigation

import androidx.collection.mutableObjectFloatMapOf
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.util.fastForEach
import androidx.compose.ui.util.fastForEachReversed
import androidx.compose.ui.util.fastMap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.rememberLifecycleOwner
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneDecoratorStrategy
import androidx.navigation3.scene.SceneInfo
import androidx.navigation3.scene.SceneState
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.defaultPopTransitionSpec
import androidx.navigation3.ui.defaultPredictivePopTransitionSpec
import androidx.navigation3.ui.defaultTransitionSpec
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationEventState
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/**
 * Navigation display wrapping Navigation 3's scene and predictive-back primitives while fixing
 * scene z-index tracking and mid-transition cancellation handling present in `navigation3-ui:1.2.0`:
 *
 * 1. Preserves existing scene z-indices in `zIndices` whenever `targetKey` is already tracked
 *    (even when predictive back begins mid-entrance before `SeekableTransitionState` flips its
 *    target state), and computes new scene z-indices relative to active `sceneMap` entries
 *    (matching upstream Navigation 3 `1.3.0`). Previously, `NavDisplay 1.2.0` subtracted `1f` from
 *    an already-present entrance target and then subtracted `1f` again after `seekTo`, driving
 *    `zIndices[source]` to `-2f` and placing subsequent forward destinations behind `source`.
 * 2. Cleans up `sceneMap` and `zIndices` only once `transition` has truly settled at
 *    `currentState == targetState` outside predictive back, rather than on `!transition.isRunning`
 *    (which triggers mid-gesture when `SeekableTransitionState.seekTo` pauses the transition).
 * 3. Reads the latest `transitionSpec` via `rememberUpdatedState` so `AnimatedContent`'s internal
 *    `contentMap` cache never executes a stale `ENTER` spec if predictive back starts while both
 *    scenes are already composed.
 */
@Composable
fun <T : Any> MedQBNavDisplay(
    backStack: List<T>,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    onBack: () -> Unit = {},
    entryDecorators: List<NavEntryDecorator<T>> = listOf(
        rememberSaveableStateHolderNavEntryDecorator(),
    ),
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
    sceneDecoratorStrategies: List<SceneDecoratorStrategy<T>> = emptyList(),
    sharedTransitionScope: SharedTransitionScope? = null,
    sizeTransform: SizeTransform? = null,
    transitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
        defaultTransitionSpec(),
    popTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
        defaultPopTransitionSpec(),
    predictivePopTransitionSpec:
        AnimatedContentTransitionScope<Scene<T>>.(@NavigationEvent.SwipeEdge Int) -> ContentTransform =
        defaultPredictivePopTransitionSpec(),
    entryProvider: (key: T) -> NavEntry<T>,
) {
    require(backStack.isNotEmpty()) { "MedQBNavDisplay backStack cannot be empty" }

    val entries = rememberDecoratedNavEntries(
        backStack = backStack,
        entryDecorators = entryDecorators,
        entryProvider = entryProvider,
    )
    val sceneState = rememberSceneState(
        entries = entries,
        sceneStrategies = sceneStrategies,
        sceneDecoratorStrategies = sceneDecoratorStrategies,
        sharedTransitionScope = sharedTransitionScope,
        onBack = onBack,
    )
    val navigationEventState = rememberNavigationEventState(sceneState)
    NavigationBackHandler(
        sceneState = sceneState,
        state = navigationEventState,
        onBackCompleted = onBack,
    )

    MedQBNavDisplay(
        sceneState = sceneState,
        navigationEventState = navigationEventState,
        modifier = modifier,
        contentAlignment = contentAlignment,
        sizeTransform = sizeTransform,
        transitionSpec = transitionSpec,
        popTransitionSpec = popTransitionSpec,
        predictivePopTransitionSpec = predictivePopTransitionSpec,
    )
}

@Composable
private fun <T : Any> MedQBNavDisplay(
    sceneState: SceneState<T>,
    navigationEventState: NavigationEventState<SceneInfo<T>>,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    sizeTransform: SizeTransform? = null,
    transitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
        defaultTransitionSpec(),
    popTransitionSpec: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
        defaultPopTransitionSpec(),
    predictivePopTransitionSpec:
        AnimatedContentTransitionScope<Scene<T>>.(@NavigationEvent.SwipeEdge Int) -> ContentTransform =
        defaultPredictivePopTransitionSpec(),
) {
    val scene = sceneState.currentScene
    val transitionState = remember { SeekableTransitionState(scene) }
    val transition = rememberTransition(transitionState, label = "scene")

    val previousScene = sceneState.previousScenes.lastOrNull()
    val gestureTransition = navigationEventState.transitionState
    val inPredictiveBack =
        gestureTransition is NavigationEventTransitionState.InProgress && previousScene != null
    val progress = when (gestureTransition) {
        is NavigationEventTransitionState.Idle -> 0f
        is NavigationEventTransitionState.InProgress -> gestureTransition.latestEvent.progress
    }
    val swipeEdge = when (gestureTransition) {
        is NavigationEventTransitionState.Idle -> NavigationEvent.EDGE_NONE
        is NavigationEventTransitionState.InProgress -> gestureTransition.latestEvent.swipeEdge
    }

    val previousEntries = remember { mutableStateOf(sceneState.entries.map { it.contentKey }) }
    val isPop = remember(sceneState.entries) {
        val oldBackStack = previousEntries.value
        val newBackStack = sceneState.entries.map { it.contentKey }
        val result = isPop(oldBackStack, newBackStack)
        previousEntries.value = newBackStack
        result
    }

    val sceneMap = remember { mutableStateMapOf<SceneKey, Scene<T>>() }
    val zIndices = remember { mutableObjectFloatMapOf<SceneKey>() }
    val initialKey = SceneKey(transition.currentState)
    val targetKey = SceneKey(transition.targetState)
    val initialZIndex = zIndices.getOrPut(initialKey) { 0f }
    val targetZIndex = when {
        // Preserve the z-index already assigned to a scene on screen (including during
        // mid-entrance predictive back before SeekableTransitionState updates targetState).
        zIndices.containsKey(targetKey) -> zIndices[targetKey]
        isPop || inPredictiveBack ->
            (sceneMap.keys.minOfOrNull { key -> zIndices.getOrElse(key) { initialZIndex } }
                ?: initialZIndex) - 1f
        else ->
            (sceneMap.keys.maxOfOrNull { key -> zIndices.getOrElse(key) { initialZIndex } }
                ?: initialZIndex) + 1f
    }

    sceneMap[initialKey] = transition.currentState
    sceneMap[targetKey] = transition.targetState
    zIndices[targetKey] = targetZIndex

    val overlayScenes = sceneState.overlayScenes
    val currentOverlayScenes = remember { SnapshotStateList<OverlayScene<T>>() }
    LaunchedEffect(overlayScenes) {
        overlayScenes.fastForEach { overlay ->
            if (!currentOverlayScenes.toList().fastMap { it.key }.contains(overlay.key)) {
                currentOverlayScenes.add(overlay)
            }
        }
    }

    val transitionScene = if (initialZIndex >= targetZIndex) {
        transition.currentState
    } else {
        transition.targetState
    }

    if (inPredictiveBack) {
        LaunchedEffect(previousScene, progress) {
            transitionState.seekTo(fraction = progress, targetState = previousScene)
        }
    } else {
        LaunchedEffect(scene) {
            if (transitionState.currentState != scene) {
                transitionState.animateTo(scene)
            } else {
                val totalDuration = transition.totalDurationNanos / 1_000_000L
                val predictiveBackCompleted = transition.targetState == scene
                val (finalFraction, remainingDuration) = if (predictiveBackCompleted) {
                    1f to ((1f - transitionState.fraction) * totalDuration).toInt()
                } else {
                    0f to (transitionState.fraction * totalDuration).toInt()
                }
                animate(
                    initialValue = transitionState.fraction,
                    targetValue = finalFraction,
                    animationSpec = tween(durationMillis = remainingDuration),
                ) { value, _ ->
                    this@LaunchedEffect.launch {
                        if (value != finalFraction) {
                            transitionState.seekTo(fraction = value)
                        }
                        if (value == finalFraction) {
                            transitionState.snapTo(scene)
                        }
                    }
                }
            }
        }
    }

    val contentTransform: AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform =
        remember(
            inPredictiveBack,
            transitionScene,
            swipeEdge,
            predictivePopTransitionSpec,
            isPop,
            popTransitionSpec,
            transitionSpec,
        ) {
            {
                when {
                    inPredictiveBack -> {
                        transitionScene.predictivePopSpec()?.invoke(this, swipeEdge)
                            ?: predictivePopTransitionSpec(swipeEdge)
                    }
                    isPop -> {
                        transitionScene.contentTransform(NavDisplay.PopTransitionKey)?.invoke(this)
                            ?: popTransitionSpec(this)
                    }
                    else -> {
                        transitionScene.contentTransform(NavDisplay.TransitionKey)?.invoke(this)
                            ?: transitionSpec(this)
                    }
                }
            }
        }

    val currentContentTransform by rememberUpdatedState(contentTransform)
    val currentTargetZIndex by rememberUpdatedState(targetZIndex)
    val currentSizeTransform by rememberUpdatedState(sizeTransform)
    val inPredictiveBackState = rememberUpdatedState(inPredictiveBack)

    lateinit var animatedContentScope: AnimatedContentScope

    transition.AnimatedContent(
        contentKey = { item -> SceneKey(item) },
        contentAlignment = contentAlignment,
        modifier = modifier,
        transitionSpec = {
            val transform = currentContentTransform.invoke(this)
            ContentTransform(
                targetContentEnter = transform.targetContentEnter,
                initialContentExit = transform.initialContentExit,
                targetContentZIndex = currentTargetZIndex,
                sizeTransform = currentSizeTransform,
            )
        },
    ) { targetScene ->
        val isSettled = transition.currentState == transition.targetState && !inPredictiveBack
        val sceneLifecycleOwner = rememberLifecycleOwner(
            maxLifecycle = if (isSettled && currentOverlayScenes.isEmpty()) {
                Lifecycle.State.RESUMED
            } else {
                Lifecycle.State.STARTED
            },
        )
        animatedContentScope = remember { this }
        CompositionLocalProvider(
            LocalLifecycleOwner provides sceneLifecycleOwner,
            LocalNavAnimatedContentScope provides animatedContentScope,
        ) {
            targetScene.content()
        }
    }

    LaunchedEffect(transition) {
        snapshotFlow {
            !transition.isRunning &&
                transition.currentState == transition.targetState &&
                !inPredictiveBackState.value
        }
            .filter { it }
            .collect {
                val settledKey = SceneKey(transition.targetState)
                sceneMap.keys.toList().forEach { key ->
                    if (key != settledKey) {
                        sceneMap.remove(key)
                    }
                }
                zIndices.removeIf { key, _ -> key != settledKey }
            }
    }

    currentOverlayScenes.toList().fastForEachReversed { overlayScene ->
        key(overlayScene) {
            val overlayLifecycleOwner = rememberLifecycleOwner(
                maxLifecycle = if (overlayScenes.firstOrNull() == overlayScene) {
                    Lifecycle.State.RESUMED
                } else {
                    Lifecycle.State.STARTED
                },
            )
            CompositionLocalProvider(
                LocalLifecycleOwner provides overlayLifecycleOwner,
                LocalNavAnimatedContentScope provides animatedContentScope,
            ) {
                overlayScene.content()
            }
        }
        if (overlayScene.key !in overlayScenes.fastMap { it.key }) {
            LaunchedEffect(overlayScene.key) {
                overlayScene.onRemove()
                currentOverlayScenes.remove(overlayScene)
            }
        }
    }
}

private data class SceneKey(val clazz: KClass<*>, val key: Any) {
    constructor(scene: Scene<*>) : this(scene::class, scene.key)
}

private fun <T : Any> isPop(oldBackStack: List<T>, newBackStack: List<T>): Boolean {
    if (oldBackStack.isEmpty() || newBackStack.isEmpty()) return false
    if (oldBackStack.first() != newBackStack.first()) return false
    if (newBackStack.size > oldBackStack.size) return false

    val divergingIndex =
        newBackStack.indices.firstOrNull { index -> newBackStack[index] != oldBackStack[index] }
    return divergingIndex == null && newBackStack.size != oldBackStack.size
}

@Suppress("UNCHECKED_CAST")
private fun <T : Any> Scene<T>.contentTransform(
    key: NavMetadataKey<AnimatedContentTransitionScope<Scene<*>>.() -> ContentTransform>,
): (AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform)? {
    return metadata[key] as? AnimatedContentTransitionScope<Scene<T>>.() -> ContentTransform
}

@Suppress("UNCHECKED_CAST")
private fun <T : Any> Scene<T>.predictivePopSpec():
    (AnimatedContentTransitionScope<Scene<T>>.(@NavigationEvent.SwipeEdge Int) -> ContentTransform)? {
    return metadata[NavDisplay.PredictivePopTransitionKey]
        as? AnimatedContentTransitionScope<Scene<T>>.(@NavigationEvent.SwipeEdge Int) -> ContentTransform
}
