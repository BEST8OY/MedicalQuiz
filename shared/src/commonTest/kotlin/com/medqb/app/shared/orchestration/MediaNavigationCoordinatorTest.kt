package com.medqb.app.shared.orchestration

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import com.medqb.app.shared.viewmodel.FakeSnackbarSink
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MediaNavigationCoordinatorTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun resolveMediaViewerRouteFiltersDedupesPreservesIndexAndHandlesEmpty() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(dispatcher)
        val localContent = FakeLocalContentRepository(
            existingMediaFiles = setOf("a.png", "b.mp4"),
            overlayPaths = mapOf("a.png" to "/overlays/a.png"),
        )
        val coordinator = MediaNavigationCoordinator(
            localContentRepository = localContent,
            snackbarSink = FakeSnackbarSink(),
            applicationScope = appScope,
            ioDispatcher = dispatcher,
        )

        val route = coordinator.resolveMediaViewerRoute(
            files = listOf("doc.html", "missing.png", "a.png", "a.png", "b.mp4"),
            startIndex = 4, // points to "b.mp4"
        )
        assertEquals(MedQBRoutes.MediaViewer(files = listOf("a.png", "b.mp4"), startIndex = 1), route)

        val emptyRoute = coordinator.resolveMediaViewerRoute(
            files = listOf("doc.html", "missing.png"),
            startIndex = 0,
        )
        assertNull(emptyRoute)

        assertEquals("/media/a.png", coordinator.resolveMediaFilePath("a.png"))
        assertTrue(coordinator.mediaFileExists("a.png"))
        assertFalse(coordinator.mediaFileExists("missing.png"))
        assertEquals(mapOf("a.png" to "/overlays/a.png"), coordinator.resolveOverlayPaths(listOf("a.png")))
        appScope.cancel()
    }

    @Test
    fun saveMediaFileAsyncEmitsExpectedSnackbarsForAllOutcomes() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(dispatcher)
        val localContent = FakeLocalContentRepository()
        val snackbarSink = FakeSnackbarSink()
        val coordinator = MediaNavigationCoordinator(
            localContentRepository = localContent,
            snackbarSink = snackbarSink,
            applicationScope = appScope,
            ioDispatcher = dispatcher,
        )

        localContent.saveResult = LocalContentRepository.SaveMediaResult.Success("/exports/a.png")
        coordinator.saveMediaFileAsync("a.png")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.InvalidFileName
        coordinator.saveMediaFileAsync("../bad")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.CopyFailed
        coordinator.saveMediaFileAsync("b.png")
        advanceUntilIdle()

        assertEquals<List<SnackbarMessage>>(
            listOf(
                SnackbarMessage.Simple("Media saved to: /exports/a.png"),
                SnackbarMessage.Simple("Invalid file name"),
                SnackbarMessage.Simple("Failed to save media"),
            ),
            snackbarSink.messages,
        )
        appScope.cancel()
    }
}
