package com.medqb.app.shared.ui.screens.media

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import com.medqb.app.shared.navigation.MedQBNavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import coil3.ColorImage
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.decode.DataSource
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.ui.LocalActiveSharedElementKey
import com.medqb.app.shared.ui.LocalSharedTransitionScope
import com.medqb.app.shared.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.medqb.app.shared.ui.media.MediaAspectRatioCache
import com.medqb.app.shared.ui.media.MediaHandler
import com.medqb.app.shared.ui.media.MediaMemoryCacheKeys
import com.medqb.app.shared.ui.media.mediaSharedElementKey
import com.medqb.app.shared.ui.richtext.RichMedia
import com.medqb.app.shared.ui.richtext.RichText
import com.medqb.app.shared.ui.richtext.RichTextBlock
import com.medqb.app.shared.ui.screens.quiz.PreparedQuestionContentCache
import com.medqb.app.shared.ui.screens.quiz.QuizRoot
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlin.math.abs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.serialization.Serializable
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class, ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
class MediaSharedElementTransitionUiTest {

    @BeforeTest
    fun setUp() {
        MediaAspectRatioCache.clear()
        MediaMemoryCacheKeys.clear()
        PreparedQuestionContentCache.clear()
    }

    @AfterTest
    fun tearDown() {
        MediaAspectRatioCache.clear()
        MediaMemoryCacheKeys.clear()
        PreparedQuestionContentCache.clear()
    }

    private sealed interface TestRoute : NavKey {
        @Serializable
        data object Source : TestRoute

        @Serializable
        data class Viewer(val file: String) : TestRoute
    }

    @OptIn(DelicateCoilApi::class)
    private inline fun withFakeColorImageLoader(
        crossinline onFetch: (Any) -> Unit = {},
        block: () -> Unit,
    ) {
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { data, _, _ ->
                        Fetcher {
                            onFetch(data)
                            ImageFetchResult(
                                image = ColorImage(color = 0xFF336699.toInt(), width = 400, height = 225),
                                isSampled = false,
                                dataSource = DataSource.MEMORY,
                            )
                        }
                    },
                )
            }
            .build()
        SingletonImageLoader.setUnsafe(loader)
        try {
            block()
        } finally {
            SingletonImageLoader.reset()
        }
    }

    @Composable
    private fun rememberTestMediaHandler(
        backStack: MutableList<NavKey>,
        initialMedia: List<String> = emptyList(),
    ): MediaHandler {
        val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
        return remember(activeKey, backStack) {
            MediaHandler(
                onOpenMedia = { files, index ->
                    backStack.add(TestRoute.Viewer(files[index.coerceIn(files.indices)]))
                },
                onOpenHtml = {},
                activeSharedElementKey = activeKey,
            ).apply {
                if (initialMedia.isNotEmpty()) {
                    updateMedia(1L, initialMedia)
                }
            }
        }
    }

    @Composable
    private fun TestSharedElementNavHost(
        backStack: MutableList<NavKey>,
        sourceContainerModifier: Modifier,
        thumbDescription: String?,
        thumbWidth: Int?,
        onScopeReady: (SharedTransitionScope) -> Unit = {},
        onDensityReady: (Density) -> Unit = {},
    ) {
        onDensityReady(LocalDensity.current)
        MaterialExpressiveTheme {
            SharedTransitionLayout {
                onScopeReady(this)
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                    NavDisplay(
                        backStack = backStack,
                        onBack = { if (backStack.size > 1) backStack.removeLast() },
                        entryDecorators = listOf(saveableDecorator),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                        entryProvider = entryProvider {
                            entry<TestRoute.Source> {
                                val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                CompositionLocalProvider(LocalActiveSharedElementKey provides handler.activeSharedElementKey) {
                                    Box(
                                        modifier = sourceContainerModifier,
                                        contentAlignment = Alignment.TopStart,
                                    ) {
                                        RichMedia(
                                            block = RichTextBlock.Media(
                                                source = "media://test.png",
                                                mediaRef = "test.png",
                                                description = thumbDescription,
                                                width = thumbWidth,
                                                alignment = TextAlign.Start,
                                            ),
                                            onMediaClick = { ref, ownerKey -> handler.handleMediaLink(ref, ownerKey) },
                                        )
                                    }
                                }
                            }
                            entry<TestRoute.Viewer> { key ->
                                MediaContent(
                                    fileName = key.file,
                                    isActivePage = true,
                                    isSharedElementPage = true,
                                    resolveMediaFilePath = { it },
                                    mediaFileExists = { true },
                                    onZoomChanged = {},
                                    onSingleTap = {},
                                    sharedTransitionScope = LocalSharedTransitionScope.current,
                                    animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        },
                    )
                }
            }
        }
    }

    @Test
    fun returningAfterEntranceSettlesStillActivatesSharedElementTransition() = runComposeUiTest {
        val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
        var scopeRef: SharedTransitionScope? = null
        var observedTransitionActiveDuringPop = false

        setContent {
            TestSharedElementNavHost(
                backStack = backStack,
                sourceContainerModifier = Modifier.size(120.dp),
                thumbDescription = "thumb",
                thumbWidth = null,
                onScopeReady = { scopeRef = it },
            )
        }

        waitForIdle()
        onNodeWithContentDescription("thumb").performClick()

        mainClock.autoAdvance = false
        repeat(40) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }

        // Now pop back after the entrance transition has fully settled.
        runOnUiThread {
            backStack.removeLast()
        }
        repeat(15) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
            if (scopeRef?.isTransitionActive == true) {
                observedTransitionActiveDuringPop = true
            }
        }

        assertTrue(
            observedTransitionActiveDuringPop,
            "Expected SharedTransitionScope to activate shared element shrink-back transition on pop after entrance settled",
        )
    }

    @Test
    fun popTransitionStartsAtCenteredImageBoundsInsteadOfTopOfScreen() = runComposeUiTest {
        withFakeColorImageLoader {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            lateinit var density: Density

            setContent {
                Box(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                    TestSharedElementNavHost(
                        backStack = backStack,
                        sourceContainerModifier = Modifier
                            .fillMaxSize()
                            .padding(top = 400.dp),
                        thumbDescription = "thumb",
                        thumbWidth = 200,
                        onDensityReady = { density = it },
                    )
                }
            }

            waitForIdle()
            onNodeWithContentDescription("thumb").performClick()
            waitForIdle()

            mainClock.autoAdvance = false
            repeat(40) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }

            // In a 400x600 viewport, a 400x225 (16:9) image is centered vertically at ~187.5.dp.
            val viewerTopBeforePop = onNodeWithContentDescription("test.png").getUnclippedBoundsInRoot().top
            assertTrue(
                viewerTopBeforePop > 150.dp,
                "Expected MediaContent fitted shared element to be centered vertically, but top was $viewerTopBeforePop",
            )

            val minCenteredTopPx = with(density) { 150.dp.toPx() }
            val maxCenteredTopPx = with(density) { 250.dp.toPx() }
            val minViewerWidthPx = with(density) { 300.dp.toPx() }

            runOnUiThread { backStack.removeLast() }
            waitForIdle()
            var observedThumbDuringPop = false
            repeat(8) { frame ->
                mainClock.advanceTimeByFrame()
                waitForIdle()
                val nodes = onAllNodesWithContentDescription("thumb", useUnmergedTree = true).fetchSemanticsNodes()
                if (nodes.isNotEmpty()) {
                    observedThumbDuringPop = true
                    val bounds = nodes.first().boundsInRoot
                    val thumbTopPx = bounds.top
                    val viewerTopPx = onAllNodesWithContentDescription("test.png", useUnmergedTree = true)
                        .fetchSemanticsNodes().firstOrNull()?.boundsInRoot?.top
                    assertTrue(
                        thumbTopPx > minCenteredTopPx,
                        "Expected returning shared element on frame $frame to stay centered/animating toward thumbnail (> $minCenteredTopPx, viewer=$viewerTopPx), not jump to top ($thumbTopPx)",
                    )
                    if (frame <= 1) {
                        assertTrue(
                            bounds.width > minViewerWidthPx && bounds.top < maxCenteredTopPx,
                            "Expected returning shared element on frame $frame to start at centered viewer bounds (~0,187.5dp,400dp,412.5dp), not jump to $bounds",
                        )
                    }
                }
            }
            assertTrue(observedThumbDuringPop, "Expected returning thumb node to be observed during pop transition")
        }
    }

    @Test
    fun duplicateImagesRespectTappedOwnerOnReturnPopTransition() = runComposeUiTest {
        withFakeColorImageLoader {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            lateinit var density: Density

            setContent {
                density = LocalDensity.current
                Box(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                    MaterialExpressiveTheme {
                        SharedTransitionLayout {
                            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                NavDisplay(
                                    backStack = backStack,
                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                    entryDecorators = listOf(saveableDecorator),
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                                    entryProvider = entryProvider {
                                        entry<TestRoute.Source> {
                                            val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                            CompositionLocalProvider(
                                                LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                            ) {
                                                RichText(
                                                    blocks = listOf(
                                                        RichTextBlock.Media(
                                                            source = "media://test.png",
                                                            mediaRef = "test.png",
                                                            description = "thumb_first",
                                                            width = 200,
                                                            alignment = TextAlign.Start,
                                                        ),
                                                        RichTextBlock.Media(
                                                            source = "media://test.png",
                                                            mediaRef = "test.png",
                                                            description = "thumb_second",
                                                            width = 200,
                                                            alignment = TextAlign.Start,
                                                        ),
                                                    ),
                                                    mediaOwnerPrefix = "stem",
                                                    modifier = Modifier.fillMaxSize(),
                                                    onMediaWithOwnerClick = { ref, ownerKey ->
                                                        handler.handleMediaLink(ref, ownerKey)
                                                    },
                                                )
                                            }
                                        }
                                        entry<TestRoute.Viewer> { key ->
                                            MediaContent(
                                                fileName = key.file,
                                                isActivePage = true,
                                                isSharedElementPage = true,
                                                resolveMediaFilePath = { it },
                                                mediaFileExists = { true },
                                                onZoomChanged = {},
                                                onSingleTap = {},
                                                sharedTransitionScope = LocalSharedTransitionScope.current,
                                                animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            waitForIdle()
            onNodeWithContentDescription("thumb_second").performClick()
            waitForIdle()

            mainClock.autoAdvance = false
            repeat(40) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }

            val minCenteredTopPx = with(density) { 150.dp.toPx() }
            val maxCenteredTopPx = with(density) { 250.dp.toPx() }
            val minViewerWidthPx = with(density) { 300.dp.toPx() }
            val maxThumbWidthPx = with(density) { 220.dp.toPx() }

            runOnUiThread { backStack.removeLast() }
            waitForIdle()

            var observedSecondAtViewerStart = false
            repeat(8) { frame ->
                mainClock.advanceTimeByFrame()
                waitForIdle()
                val secondNodes = onAllNodesWithContentDescription("thumb_second", useUnmergedTree = true)
                    .fetchSemanticsNodes()
                val firstNodes = onAllNodesWithContentDescription("thumb_first", useUnmergedTree = true)
                    .fetchSemanticsNodes()
                if (secondNodes.isNotEmpty() && frame <= 1) {
                    val secondBounds = secondNodes.first().boundsInRoot
                    observedSecondAtViewerStart = secondBounds.width > minViewerWidthPx &&
                        secondBounds.top in minCenteredTopPx..maxCenteredTopPx
                    assertTrue(
                        observedSecondAtViewerStart,
                        "Expected tapped second duplicate image to own frame $frame return bounds, got $secondBounds",
                    )
                    if (firstNodes.isNotEmpty()) {
                        val firstBounds = firstNodes.first().boundsInRoot
                        assertTrue(
                            firstBounds.width <= maxThumbWidthPx && firstBounds.top < minCenteredTopPx,
                            "Expected first duplicate image to stay in its rest slot, got $firstBounds",
                        )
                    }
                }
            }
            assertTrue(
                observedSecondAtViewerStart,
                "Expected tapped second duplicate image to start return transition from centered viewer bounds",
            )
        }
    }

    @Test
    fun layoutBranchSwitchWhileViewingMediaPreservesReturnSharedElement() = runComposeUiTest {
        val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
        var scopeRef: SharedTransitionScope? = null
        var useTwoPane by mutableStateOf(false)
        var observedTransitionActiveDuringPop = false

        setContent {
            MaterialExpressiveTheme {
                SharedTransitionLayout {
                    scopeRef = this
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                        val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                        NavDisplay(
                            backStack = backStack,
                            onBack = { if (backStack.size > 1) backStack.removeLast() },
                            entryDecorators = listOf(saveableDecorator),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                            entryProvider = entryProvider {
                                entry<TestRoute.Source> {
                                    val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                    CompositionLocalProvider(
                                        LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                    ) {
                                        val content = @Composable {
                                            RichText(
                                                blocks = listOf(
                                                    RichTextBlock.Media(
                                                        source = "media://test.png",
                                                        mediaRef = "test.png",
                                                        description = "thumb",
                                                        width = 160,
                                                        alignment = TextAlign.Start,
                                                    ),
                                                ),
                                                mediaOwnerPrefix = "stem",
                                                onMediaWithOwnerClick = { ref, ownerKey ->
                                                    handler.handleMediaLink(ref, ownerKey)
                                                },
                                            )
                                        }
                                        if (useTwoPane) {
                                            Row(modifier = Modifier.fillMaxSize()) {
                                                Box(modifier = Modifier.weight(1f)) { content() }
                                                Box(modifier = Modifier.weight(1f))
                                            }
                                        } else {
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                content()
                                            }
                                        }
                                    }
                                }
                                entry<TestRoute.Viewer> { key ->
                                    MediaContent(
                                        fileName = key.file,
                                        isActivePage = true,
                                        isSharedElementPage = true,
                                        resolveMediaFilePath = { it },
                                        mediaFileExists = { true },
                                        onZoomChanged = {},
                                        onSingleTap = {},
                                        sharedTransitionScope = LocalSharedTransitionScope.current,
                                        animatedVisibilityScope = LocalNavAnimatedContentScope.current,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }

        waitForIdle()
        onNodeWithContentDescription("thumb").performClick()

        mainClock.autoAdvance = false
        repeat(40) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }

        // Simulate portrait -> landscape orientation change while viewing MediaViewer.
        runOnUiThread {
            useTwoPane = true
            backStack.removeLast()
        }
        repeat(15) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
            if (scopeRef?.isTransitionActive == true) {
                observedTransitionActiveDuringPop = true
            }
        }

        assertTrue(
            observedTransitionActiveDuringPop,
            "Expected semantic owner key to preserve return shared-element transition across layout branch switch",
        )
    }

    @Test
    fun quizScreenPopFromMediaViewerRendersContentOnFrameZeroWithoutLoadingIndicator() = runComposeUiTest {
        withFakeColorImageLoader {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            var scopeRef: SharedTransitionScope? = null

            val quizQuestion = Question(
                id = 901L,
                question = "<p>Question stem with image</p><img src=\"media://pop_test.png\" alt=\"thumb\">",
                explanation = "<p>Explanation</p>",
                corrAns = 1,
                title = "Imaging",
                mediaName = "pop_test.png",
                otherMedias = null,
                pplTaken = 10.0,
                corrTaken = 8.0,
                subId = "1",
                sysId = "1",
            )
            val quizState = QuizUiState(
                databaseName = "Step 1",
                questionIds = listOf(901L),
                currentQuestionIndex = 0,
                currentQuestion = quizQuestion,
                currentAnswers = listOf(
                    Answer(answerId = 1L, answerText = "<p>Choice A</p>", correctPercentage = 80, qId = 901L),
                ),
                correctAnswerId = 1,
            )

            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        SharedTransitionLayout {
                            scopeRef = this
                            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                NavDisplay(
                                    backStack = backStack,
                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                    entryDecorators = listOf(saveableDecorator),
                                    transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                    popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                    entryProvider = entryProvider {
                                        entry<TestRoute.Source> {
                                            QuizRoot(
                                                state = quizState,
                                                mediaHandler = rememberTestMediaHandler(backStack),
                                            )
                                        }
                                        entry<TestRoute.Viewer> { key ->
                                            MediaViewerScreen(
                                                mediaFiles = listOf(key.file),
                                                resolveMediaFilePath = { it },
                                                mediaFileExists = { true },
                                                resolveOverlayPaths = { emptyMap() },
                                                onBack = { if (backStack.size > 1) backStack.removeLast() },
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            waitForIdle()
            onNodeWithText("Question stem with image").assertIsDisplayed()
            onNodeWithContentDescription("thumb").performClick()

            mainClock.autoAdvance = false
            repeat(40) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }

            runOnUiThread { backStack.removeLast() }
            mainClock.advanceTimeByFrame()
            waitForIdle()

            // Immediately on frame 0/1 of the pop back into QuizScreen, question content and
            // shared element are present with zero loading indicator flash.
            onNodeWithTag("quiz_loading_indicator").assertDoesNotExist()
            onNodeWithText("Question stem with image").assertIsDisplayed()
            assertTrue(
                onAllNodesWithContentDescription("thumb", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(),
                "Expected returning inline thumbnail node to be composed immediately on pop",
            )
            assertTrue(
                scopeRef?.isTransitionActive == true,
                "Expected shared element transition to be active immediately on pop",
            )
        }
    }

    @Test
    fun mediaSharedElementKeyNormalizesCaseAndPaths() {
        assertEquals(
            mediaSharedElementKey("Media/Chest_XRay.PNG"),
            mediaSharedElementKey("chest_xray.png"),
        )
        assertNotEquals(
            mediaSharedElementKey("a.png"),
            mediaSharedElementKey("b.png"),
        )
    }

    @Test
    fun cancelledPredictiveBackRestoresOverlayOnMediaViewer() = runComposeUiTest {
        var overlayFetchCount = 0
        withFakeColorImageLoader(
            onFetch = { data ->
                if (data.toString() == "overlay.jpg") {
                    overlayFetchCount++
                }
            },
        ) {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            val dispatcher = NavigationEventDispatcher()
            val owner = object : NavigationEventDispatcherOwner {
                override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
            }
            val input = DirectNavigationEventInput()
            dispatcher.addInput(input)
            var scopeRef: SharedTransitionScope? = null

            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                            SharedTransitionLayout {
                                scopeRef = this
                                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                    val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                    MedQBNavDisplay(
                                        backStack = backStack,
                                        onBack = { if (backStack.size > 1) backStack.removeLast() },
                                        entryDecorators = listOf(saveableDecorator),
                                        transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                        popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        entryProvider = entryProvider {
                                            entry<TestRoute.Source> {
                                                val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                                CompositionLocalProvider(
                                                    LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                                ) {
                                                    RichMedia(
                                                        block = RichTextBlock.Media(
                                                            source = "media://test.png",
                                                            mediaRef = "test.png",
                                                            description = "thumb",
                                                            width = 200,
                                                            alignment = TextAlign.Start,
                                                        ),
                                                        onMediaClick = { ref, ownerKey ->
                                                            handler.handleMediaLink(ref, ownerKey)
                                                        },
                                                    )
                                                }
                                            }
                                            entry<TestRoute.Viewer> { key ->
                                                MediaViewerScreen(
                                                    mediaFiles = listOf(key.file),
                                                    resolveMediaFilePath = { it },
                                                    mediaFileExists = { true },
                                                    resolveOverlayPaths = { files -> files.associateWith { "overlay.jpg" } },
                                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            waitForIdle()
            // Coil decodes the fake thumbnail on a background dispatcher. Wait until the
            // thumbnail is laid out so the click lands inside its clickable bounds.
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithContentDescription("thumb").fetchSemanticsNodes().any { it.size.height > 0 }
            }
            onNodeWithContentDescription("thumb").performClick()
            var initialOverlayVisible = false
            for (frame in 0 until 240) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isNotEmpty()) {
                    initialOverlayVisible = true
                    break
                }
            }
            assertTrue(initialOverlayVisible, "Expected the overlay JPG to be displayed once the entrance settles")
            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            assertEquals(1, overlayFetchCount)

            // Start predictive back gesture and progress partially, then cancel.
            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.35f))
            }
            waitForIdle()
            mainClock.advanceTimeBy(300)
            waitForIdle()

            onNodeWithContentDescription("Overlay").assertDoesNotExist()

            runOnUiThread {
                input.backCancelled()
            }
            waitForIdle()
            // Wait for the reversed shared-element bounds animation to settle and for the
            // in-place overlay JPG to be restored.
            var overlayRestored = false
            for (frame in 0 until 240) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (
                    scopeRef?.isTransitionActive != true &&
                    onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isNotEmpty()
                ) {
                    overlayRestored = true
                    break
                }
            }
            assertTrue(overlayRestored, "Expected the overlay JPG to be restored after cancelled predictive back")

            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            assertEquals(1, overlayFetchCount, "Expected overlay JPG not to reload after cancelled predictive back")

            // A subsequent back navigation after cancelling predictive back still runs the
            // shared-element shrink transition cleanly.
            mainClock.autoAdvance = false
            runOnUiThread { backStack.removeLast() }
            var observedTransitionActive = false
            repeat(15) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (scopeRef?.isTransitionActive == true) {
                    observedTransitionActive = true
                }
            }
            assertTrue(
                observedTransitionActive,
                "Expected shared-element pop transition to still activate after cancelled predictive back",
            )
        }
    }

    @Test
    fun cancelledPredictiveBackMidEntranceRestoresOverlayOnMediaViewer() = runComposeUiTest {
        var overlayFetchCount = 0
        withFakeColorImageLoader(
            onFetch = { data ->
                if (data.toString() == "overlay.jpg") {
                    overlayFetchCount++
                }
            },
        ) {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            val dispatcher = NavigationEventDispatcher()
            val owner = object : NavigationEventDispatcherOwner {
                override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
            }
            val input = DirectNavigationEventInput()
            dispatcher.addInput(input)
            var scopeRef: SharedTransitionScope? = null

            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                            SharedTransitionLayout {
                                scopeRef = this
                                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                    val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                    MedQBNavDisplay(
                                        backStack = backStack,
                                        onBack = { if (backStack.size > 1) backStack.removeLast() },
                                        entryDecorators = listOf(saveableDecorator),
                                        transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                        popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        entryProvider = entryProvider {
                                            entry<TestRoute.Source> {
                                                val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                                CompositionLocalProvider(
                                                    LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                                ) {
                                                    RichMedia(
                                                        block = RichTextBlock.Media(
                                                            source = "media://test.png",
                                                            mediaRef = "test.png",
                                                            description = "thumb",
                                                            width = 200,
                                                            alignment = TextAlign.Start,
                                                        ),
                                                        onMediaClick = { ref, ownerKey ->
                                                            handler.handleMediaLink(ref, ownerKey)
                                                        },
                                                    )
                                                }
                                            }
                                            entry<TestRoute.Viewer> { key ->
                                                MediaViewerScreen(
                                                    mediaFiles = listOf(key.file),
                                                    resolveMediaFilePath = { it },
                                                    mediaFileExists = { true },
                                                    resolveOverlayPaths = { files -> files.associateWith { "overlay.jpg" } },
                                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            waitForIdle()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithContentDescription("thumb").fetchSemanticsNodes().any { it.size.height > 0 }
            }
            mainClock.autoAdvance = false
            onNodeWithContentDescription("thumb").performSemanticsAction(SemanticsActions.OnClick)
            var entranceHeroActive = false
            for (frame in 0 until 10) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (scopeRef?.isTransitionActive == true) {
                    entranceHeroActive = true
                    break
                }
            }
            assertTrue(entranceHeroActive, "Expected the entrance hero transition to be running")

            // Cancel a predictive-back gesture while the entrance (and its hero) is still running.
            // The in-place overlay JPG stays hidden while the shared element is drawn in the
            // transition overlay, and must fade back in once the hero settles.
            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.35f))
            }
            repeat(3) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
            onNodeWithContentDescription("Overlay").assertDoesNotExist()
            runOnUiThread { input.backCancelled() }
            var overlayRestored = false
            for (frame in 0 until 240) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (
                    scopeRef?.isTransitionActive != true &&
                    onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isNotEmpty()
                ) {
                    overlayRestored = true
                    break
                }
            }
            assertTrue(overlayRestored, "Expected the overlay JPG to be restored after cancelled predictive back")

            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            onNodeWithContentDescription("Back").assertIsDisplayed()
            assertEquals(1, overlayFetchCount, "Expected overlay JPG not to reload after cancelled predictive back")

            // A subsequent pop after the cancelled mid-entrance gesture must still run the
            // shared-element shrink transition cleanly.
            runOnUiThread { backStack.removeLast() }
            var popTransitionActive = false
            repeat(60) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (scopeRef?.isTransitionActive == true) popTransitionActive = true
            }
            assertTrue(popTransitionActive, "Expected shared-element pop transition after mid-entrance cancel")
            onNodeWithContentDescription("thumb").assertIsDisplayed()
            onNodeWithContentDescription("Back").assertDoesNotExist()
        }
    }

    @Test
    fun midEntranceCancelThenReopenAnotherImageRendersViewerAboveSourceAndRestoresOverlay() = runComposeUiTest {
        var overlayFetchCount = 0
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { data, _, _ ->
                        Fetcher {
                            val isOverlay = data.toString().contains("overlay")
                            if (isOverlay) overlayFetchCount++
                            val color = if (isOverlay) {
                                0xFF00FF00.toInt()
                            } else {
                                0xFF336699.toInt()
                            }
                            ImageFetchResult(
                                image = ColorImage(color = color, width = 400, height = 225),
                                isSampled = false,
                                dataSource = DataSource.MEMORY,
                            )
                        }
                    },
                )
            }
            .build()
        @OptIn(DelicateCoilApi::class)
        SingletonImageLoader.setUnsafe(loader)
        try {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            val dispatcher = NavigationEventDispatcher()
            val owner = object : NavigationEventDispatcherOwner {
                override val navigationEventDispatcher: NavigationEventDispatcher = dispatcher
            }
            val input = DirectNavigationEventInput()
            dispatcher.addInput(input)
            var scopeRef: SharedTransitionScope? = null

            val motionScheme = androidx.compose.material3.MotionScheme.expressive()
            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
                            SharedTransitionLayout {
                                scopeRef = this
                                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                    val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                    MedQBNavDisplay(
                                        backStack = backStack,
                                        onBack = { if (backStack.size > 1) backStack.removeLast() },
                                        entryDecorators = listOf(saveableDecorator),
                                        transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                        popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        entryProvider = entryProvider {
                                            entry<TestRoute.Source> {
                                                val handler = rememberTestMediaHandler(backStack, listOf("test1.png", "test2.png"))
                                                CompositionLocalProvider(
                                                    LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(top = 100.dp)
                                                            .background(androidx.compose.ui.graphics.Color.Red),
                                                    ) {
                                                        RichText(
                                                            blocks = listOf(
                                                                RichTextBlock.Media(
                                                                    source = "media://test1.png",
                                                                    mediaRef = "test1.png",
                                                                    description = "thumb1",
                                                                    width = 120,
                                                                    alignment = TextAlign.Start,
                                                                ),
                                                                RichTextBlock.Media(
                                                                    source = "media://test2.png",
                                                                    mediaRef = "test2.png",
                                                                    description = "thumb2",
                                                                    width = 120,
                                                                    alignment = TextAlign.Start,
                                                                ),
                                                            ),
                                                            mediaOwnerPrefix = "stem",
                                                            onMediaWithOwnerClick = { ref, ownerKey ->
                                                                handler.handleMediaLink(ref, ownerKey)
                                                            },
                                                        )
                                                    }
                                                }
                                            }
                                            entry<TestRoute.Viewer>(
                                                metadata = com.medqb.app.shared.navigation.modalNavMetadata(
                                                    enterTransition = {
                                                        fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) togetherWith
                                                            ExitTransition.None
                                                    },
                                                    popTransition = {
                                                        EnterTransition.None togetherWith
                                                            fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
                                                    },
                                                    predictivePopTransition = {
                                                        EnterTransition.None togetherWith
                                                            fadeOut(animationSpec = com.medqb.app.shared.navigation.PredictivePopFloatSpec)
                                                    },
                                                ),
                                            ) { key ->
                                                MediaViewerScreen(
                                                    mediaFiles = listOf(key.file),
                                                    resolveMediaFilePath = { it },
                                                    mediaFileExists = { true },
                                                    resolveOverlayPaths = { files -> files.associateWith { "overlay_${it}.jpg" } },
                                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            waitForIdle()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithContentDescription("thumb1").fetchSemanticsNodes().any { it.size.height > 0 } &&
                    onAllNodesWithContentDescription("thumb2").fetchSemanticsNodes().any { it.size.height > 0 }
            }
            mainClock.autoAdvance = false

            // 1. Open thumb1, interrupt mid-entrance with predictive back, and complete back.
            onNodeWithContentDescription("thumb1").performSemanticsAction(SemanticsActions.OnClick)
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.35f))
            }
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread { input.backCompleted() }
            repeat(60) { mainClock.advanceTimeByFrame(); waitForIdle() }
            assertEquals(listOf<NavKey>(TestRoute.Source), backStack.toList())

            // 2. Open thumb2: Viewer must animate IN ON TOP OF Source (not occluded by Source's red body).
            onNodeWithContentDescription("thumb2").performSemanticsAction(SemanticsActions.OnClick)
            var sawViewerBodyAboveSourceMidTransition = false
            repeat(15) { frame ->
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (frame >= 2 && scopeRef?.isTransitionActive == true) {
                    val bodyPx = onRoot().captureToImage().toPixelMap()[10, 200]
                    // Source body is pure red (1, 0, 0). When Viewer fades in on top, green/blue rise.
                    if (bodyPx.green > 0.2f && bodyPx.blue > 0.2f) {
                        sawViewerBodyAboveSourceMidTransition = true
                    }
                }
            }
            assertTrue(
                sawViewerBodyAboveSourceMidTransition,
                "Expected MediaViewer background to render above Source during entrance after mid-entrance cancel",
            )

            repeat(90) { mainClock.advanceTimeByFrame(); waitForIdle() }
            onNodeWithContentDescription("Back").assertIsDisplayed()
            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            val settledCenter = onRoot().captureToImage().toPixelMap()[200, 300]
            assertTrue(
                settledCenter.green > 0.9f && settledCenter.red < 0.1f && settledCenter.blue < 0.1f,
                "Expected overlay JPG pixels to be visible once settled, got $settledCenter",
            )

            // 3. Reopen mid-pop after another mid-entrance cancel must also keep Viewer above Source and exiting Viewer1.
            runOnUiThread { backStack.removeLast() }
            repeat(60) { mainClock.advanceTimeByFrame(); waitForIdle() }
            onNodeWithContentDescription("thumb1").performSemanticsAction(SemanticsActions.OnClick)
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.35f))
            }
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread { input.backCompleted() }
            repeat(8) { mainClock.advanceTimeByFrame(); waitForIdle() }

            onNodeWithContentDescription("thumb2").performSemanticsAction(SemanticsActions.OnClick)
            repeat(90) { frame ->
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (frame == 1) {
                    assertTrue(
                        onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isEmpty(),
                        "Expected no frame-1 overlay JPG flash while reopening mid-pop",
                    )
                }
            }
            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            val midPopSettledCenter = onRoot().captureToImage().toPixelMap()[200, 300]
            assertTrue(
                midPopSettledCenter.green > 0.9f && midPopSettledCenter.red < 0.1f && midPopSettledCenter.blue < 0.1f,
                "Expected overlay JPG after mid-pop reopen, got $midPopSettledCenter",
            )

            // 4. Predictive back cancel challenge cases: zero-progress cancel and double rapid cancel.
            val fetchCountBeforeChallenges = overlayFetchCount
            runOnUiThread { input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f)) }
            repeat(2) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread { input.backCancelled() }
            repeat(90) { mainClock.advanceTimeByFrame(); waitForIdle() }
            onNodeWithContentDescription("Overlay").assertIsDisplayed()

            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.35f))
            }
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread { input.backCancelled() }
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread {
                input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
                input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, 0.50f))
            }
            repeat(3) { mainClock.advanceTimeByFrame(); waitForIdle() }
            runOnUiThread { input.backCancelled() }
            repeat(120) { mainClock.advanceTimeByFrame(); waitForIdle() }

            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            val challengeSettledCenter = onRoot().captureToImage().toPixelMap()[200, 300]
            assertTrue(
                challengeSettledCenter.green > 0.9f && challengeSettledCenter.red < 0.1f && challengeSettledCenter.blue < 0.1f,
                "Expected overlay JPG restored after rapid double cancel, got $challengeSettledCenter",
            )
            assertEquals(fetchCountBeforeChallenges, overlayFetchCount, "Expected overlay JPG not to reload across cancel challenges")
        } finally {
            @OptIn(DelicateCoilApi::class)
            SingletonImageLoader.reset()
        }
    }

    @Test
    fun lateOverlayDecodeFadesInSmoothlyAfterEntranceSettles() = runComposeUiTest {
        val overlayFetchStarted = CompletableDeferred<Unit>()
        val overlayGate = CompletableDeferred<Unit>()
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { data, _, _ ->
                        Fetcher {
                            if (data.toString().contains("overlay")) {
                                overlayFetchStarted.complete(Unit)
                                overlayGate.await()
                                ImageFetchResult(
                                    image = ColorImage(color = 0xFF00FF00.toInt(), width = 400, height = 225),
                                    isSampled = false,
                                    dataSource = DataSource.DISK,
                                )
                            } else {
                                ImageFetchResult(
                                    image = ColorImage(color = 0xFF0000FF.toInt(), width = 400, height = 225),
                                    isSampled = false,
                                    dataSource = DataSource.MEMORY,
                                )
                            }
                        }
                    },
                )
            }
            .build()
        @OptIn(DelicateCoilApi::class)
        SingletonImageLoader.setUnsafe(loader)
        try {
            val backStack = mutableStateListOf<NavKey>(TestRoute.Source)
            var scopeRef: SharedTransitionScope? = null

            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        SharedTransitionLayout {
                            scopeRef = this
                            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                val saveableDecorator = rememberSaveableStateHolderNavEntryDecorator<NavKey>()
                                MedQBNavDisplay(
                                    backStack = backStack,
                                    onBack = { if (backStack.size > 1) backStack.removeLast() },
                                    entryDecorators = listOf(saveableDecorator),
                                    transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                    popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                    predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                    entryProvider = entryProvider {
                                        entry<TestRoute.Source> {
                                            val handler = rememberTestMediaHandler(backStack, listOf("test.png"))
                                            CompositionLocalProvider(
                                                LocalActiveSharedElementKey provides handler.activeSharedElementKey,
                                            ) {
                                                RichMedia(
                                                    block = RichTextBlock.Media(
                                                        source = "media://test.png",
                                                        mediaRef = "test.png",
                                                        description = "thumb",
                                                        width = 200,
                                                        alignment = TextAlign.Start,
                                                    ),
                                                    onMediaClick = { ref, ownerKey ->
                                                        handler.handleMediaLink(ref, ownerKey)
                                                    },
                                                )
                                            }
                                        }
                                        entry<TestRoute.Viewer> { key ->
                                            MediaViewerScreen(
                                                mediaFiles = listOf(key.file),
                                                resolveMediaFilePath = { it },
                                                mediaFileExists = { true },
                                                resolveOverlayPaths = { files -> files.associateWith { "overlay_${it}.jpg" } },
                                                onBack = { if (backStack.size > 1) backStack.removeLast() },
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            waitForIdle()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithContentDescription("thumb").fetchSemanticsNodes().any { it.size.height > 0 }
            }
            mainClock.autoAdvance = false

            onNodeWithContentDescription("thumb").performSemanticsAction(SemanticsActions.OnClick)
            repeat(90) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
            assertTrue(scopeRef?.isTransitionActive != true, "Expected hero entrance to be settled")
            waitUntil(timeoutMillis = 5_000) { overlayFetchStarted.isCompleted }

            // Hero has settled, but the overlay JPG is still decoding: overlay must remain hidden (base blue visible).
            assertTrue(
                onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isEmpty(),
                "Expected overlay semantics to stay hidden before overlay JPG decode completes",
            )
            val beforeDecodeCenter = onRoot().captureToImage().toPixelMap()[200, 300]
            assertTrue(
                beforeDecodeCenter.blue > 0.9f && beforeDecodeCenter.green < 0.1f,
                "Expected base blue image while overlay JPG is still decoding, got $beforeDecodeCenter",
            )

            // Finish overlay JPG decoding after entrance settled: alpha must start low and fade in smoothly.
            overlayGate.complete(Unit)
            var appeared = false
            for (frame in 0 until 240) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
                if (onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isNotEmpty()) {
                    val firstVisibleCenter = onRoot().captureToImage().toPixelMap()[200, 300]
                    assertTrue(
                        firstVisibleCenter.green < 0.5f,
                        "Expected overlay to fade in from 0 rather than snapping to full opacity, got $firstVisibleCenter",
                    )
                    appeared = true
                    break
                }
            }
            assertTrue(appeared, "Expected overlay JPG to appear after decode completes")

            repeat(90) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            val settledCenter = onRoot().captureToImage().toPixelMap()[200, 300]
            assertTrue(
                settledCenter.green > 0.9f && settledCenter.blue < 0.1f,
                "Expected overlay JPG to reach full opacity after fade-in settles, got $settledCenter",
            )
        } finally {
            @OptIn(DelicateCoilApi::class)
            SingletonImageLoader.reset()
        }
    }

    @Test
    fun overlayRendersWithOwnAspectRatio() = runComposeUiTest {
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { data, _, _ ->
                        Fetcher {
                            val isOverlay = data.toString().contains("overlay")
                            ImageFetchResult(
                                image = ColorImage(
                                    color = if (isOverlay) 0xFF00FF00.toInt() else 0xFF0000FF.toInt(),
                                    width = if (isOverlay) 300 else 400,
                                    height = 225,
                                ),
                                isSampled = false,
                                dataSource = DataSource.MEMORY,
                            )
                        }
                    },
                )
            }
            .build()
        @OptIn(DelicateCoilApi::class)
        SingletonImageLoader.setUnsafe(loader)
        try {
            setContent {
                MaterialExpressiveTheme {
                    ProvideAdaptiveLayoutInfo(modifier = Modifier.requiredSize(400.dp, 600.dp)) {
                        MediaViewerScreen(
                            mediaFiles = listOf("base.jpg"),
                            resolveMediaFilePath = { it },
                            mediaFileExists = { true },
                            resolveOverlayPaths = { mapOf("base.jpg" to "overlay.jpg") },
                            onBack = {},
                        )
                    }
                }
            }

            waitForIdle()
            waitUntil(timeoutMillis = 5_000) {
                onAllNodesWithContentDescription("Overlay").fetchSemanticsNodes().isNotEmpty()
            }
            mainClock.autoAdvance = false
            repeat(120) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }

            // Overlay JPG is 300x225 (4:3), base image is 400x225 (16:9); the fitted box must
            // settle on the overlay's own aspect ratio rather than the base image's.
            val overlayBounds = onNodeWithContentDescription("Overlay").getUnclippedBoundsInRoot()
            val overlayRatio = (overlayBounds.right - overlayBounds.left).value /
                (overlayBounds.bottom - overlayBounds.top).value
            assertTrue(
                abs(overlayRatio - 300f / 225f) < 0.05f,
                "Expected overlay JPG to render at its own 300x225 aspect ratio (~1.333), " +
                    "got $overlayRatio with bounds $overlayBounds",
            )

            // Hiding the overlay should animate the fitted box back to the base image's aspect.
            onNodeWithText("Overlay").assertIsDisplayed().performSemanticsAction(SemanticsActions.OnClick)
            repeat(120) {
                mainClock.advanceTimeByFrame()
                waitForIdle()
            }
            onNodeWithContentDescription("Overlay").assertDoesNotExist()
            val baseBounds = onNodeWithContentDescription("base.jpg").getUnclippedBoundsInRoot()
            val baseRatio = (baseBounds.right - baseBounds.left).value /
                (baseBounds.bottom - baseBounds.top).value
            assertTrue(
                abs(baseRatio - 400f / 225f) < 0.05f,
                "Expected fitted box to return to base 400x225 aspect ratio (~1.778) after hiding " +
                    "overlay, got $baseRatio with bounds $baseBounds",
            )
        } finally {
            @OptIn(DelicateCoilApi::class)
            SingletonImageLoader.reset()
        }
    }
}
