package com.medqb.app.shared.ui.screens.media

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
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
                                val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
                                val handler = remember(activeKey) {
                                    MediaHandler(
                                        onOpenMedia = { files, _ ->
                                            backStack.add(TestRoute.Viewer(files.first()))
                                        },
                                        onOpenHtml = {},
                                        activeSharedElementKey = activeKey,
                                    ).apply {
                                        updateMedia(1L, listOf("test.png"))
                                    }
                                }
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

    @OptIn(DelicateCoilApi::class)
    @Test
    fun popTransitionStartsAtCenteredImageBoundsInsteadOfTopOfScreen() = runComposeUiTest {
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { _, _, _ ->
                        Fetcher {
                            ImageFetchResult(
                                image = ColorImage(color = 0xFF336699.toInt(), width = 400, height = 225),
                                isSampled = false,
                                dataSource = DataSource.MEMORY,
                            )
                        }
                    }
                )
            }
            .build()
        SingletonImageLoader.setUnsafe(loader)
        try {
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
        } finally {
            SingletonImageLoader.reset()
        }
    }

    @OptIn(DelicateCoilApi::class)
    @Test
    fun duplicateImagesRespectTappedOwnerOnReturnPopTransition() = runComposeUiTest {
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { _, _, _ ->
                        Fetcher {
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
                                            val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
                                            val handler = remember(activeKey) {
                                                MediaHandler(
                                                    onOpenMedia = { files, _ ->
                                                        backStack.add(TestRoute.Viewer(files.first()))
                                                    },
                                                    onOpenHtml = {},
                                                    activeSharedElementKey = activeKey,
                                                ).apply {
                                                    updateMedia(1L, listOf("test.png"))
                                                }
                                            }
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
        } finally {
            SingletonImageLoader.reset()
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
                                    val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
                                    val handler = remember(activeKey) {
                                        MediaHandler(
                                            onOpenMedia = { files, _ ->
                                                backStack.add(TestRoute.Viewer(files.first()))
                                            },
                                            onOpenHtml = {},
                                            activeSharedElementKey = activeKey,
                                        ).apply {
                                            updateMedia(1L, listOf("test.png"))
                                        }
                                    }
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

    @OptIn(DelicateCoilApi::class)
    @Test
    fun quizScreenPopFromMediaViewerRendersContentOnFrameZeroWithoutLoadingIndicator() = runComposeUiTest {
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { _, _, _ ->
                        Fetcher {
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
                                            val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
                                            val handler = remember(activeKey) {
                                                MediaHandler(
                                                    onOpenMedia = { files, _ ->
                                                        backStack.add(TestRoute.Viewer(files.first()))
                                                    },
                                                    onOpenHtml = {},
                                                    activeSharedElementKey = activeKey,
                                                )
                                            }
                                            QuizRoot(
                                                state = quizState,
                                                mediaHandler = handler,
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
        } finally {
            SingletonImageLoader.reset()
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

    @OptIn(DelicateCoilApi::class)
    @Test
    fun cancelledPredictiveBackRestoresSvgOverlayOnMediaViewer() = runComposeUiTest {
        var overlayFetchCount = 0
        val loader = ImageLoader.Builder(PlatformContext.INSTANCE)
            .components {
                add(
                    Fetcher.Factory<Any> { data, _, _ ->
                        Fetcher {
                            if (data.toString() == "overlay.svg") {
                                overlayFetchCount++
                            }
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
                                    NavDisplay(
                                        backStack = backStack,
                                        onBack = { if (backStack.size > 1) backStack.removeLast() },
                                        entryDecorators = listOf(saveableDecorator),
                                        transitionSpec = { fadeIn() togetherWith ExitTransition.None },
                                        popTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        predictivePopTransitionSpec = { EnterTransition.None togetherWith fadeOut() },
                                        entryProvider = entryProvider {
                                            entry<TestRoute.Source> {
                                                val activeKey = rememberSaveable { mutableStateOf<String?>(null) }
                                                val handler = remember(activeKey) {
                                                    MediaHandler(
                                                        onOpenMedia = { files, _ ->
                                                            backStack.add(TestRoute.Viewer(files.first()))
                                                        },
                                                        onOpenHtml = {},
                                                        activeSharedElementKey = activeKey,
                                                    ).apply {
                                                        updateMedia(1L, listOf("test.png"))
                                                    }
                                                }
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
                                                    resolveOverlayPaths = { files -> files.associateWith { "overlay.svg" } },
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
            onNodeWithContentDescription("thumb").performClick()
            waitForIdle()
            mainClock.advanceTimeBy(1000)
            waitForIdle()

            // Initial overlay should be visible and accessible once settled.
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
            mainClock.advanceTimeBy(1000)
            waitForIdle()

            onNodeWithContentDescription("Overlay").assertIsDisplayed()
            assertEquals(1, overlayFetchCount, "Expected SVG overlay not to reload after cancelled predictive back")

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
        } finally {
            SingletonImageLoader.reset()
        }
    }
}
