package com.medqb.app.shared.ui.media

import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class MediaViewerRouteResolverTest {

    @Test
    fun resolveMediaViewerRouteFiltersDedupesSupportsAudioAndPreservesTargetIndex() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val localContent = FakeLocalContentRepository(
            existingMediaFiles = setOf("a.png", "b.mp4", "c.mp3"),
        )
        val resolver = MediaViewerRouteResolver(
            mediaFileExists = localContent::mediaFileExists,
            ioDispatcher = dispatcher,
        )

        val files = listOf("doc.html", "missing.png", "a.png", "a.png", "b.mp4", "c.mp3")

        val videoRoute = resolver.resolveMediaViewerRoute(files = files, startIndex = 4)
        assertEquals(
            MedQBRoutes.MediaViewer(files = listOf("a.png", "b.mp4", "c.mp3"), startIndex = 1),
            videoRoute,
        )

        val audioRoute = resolver.resolveMediaViewerRoute(files = files, startIndex = 5)
        assertEquals(
            MedQBRoutes.MediaViewer(files = listOf("a.png", "b.mp4", "c.mp3"), startIndex = 2),
            audioRoute,
        )
    }

    @Test
    fun resolveMediaViewerRouteFallsBackToZeroForOutOfBoundsOrFilteredStartIndex() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val localContent = FakeLocalContentRepository(
            existingMediaFiles = setOf("a.png", "b.mp4", "c.mp3"),
        )
        val resolver = MediaViewerRouteResolver(
            mediaFileExists = localContent::mediaFileExists,
            ioDispatcher = dispatcher,
        )

        val files = listOf("doc.html", "missing.png", "a.png", "a.png", "b.mp4", "c.mp3")

        assertEquals(0, resolver.resolveMediaViewerRoute(files = files, startIndex = -1)?.startIndex)
        assertEquals(0, resolver.resolveMediaViewerRoute(files = files, startIndex = 99)?.startIndex)
        assertEquals(0, resolver.resolveMediaViewerRoute(files = files, startIndex = 0)?.startIndex)
        assertEquals(0, resolver.resolveMediaViewerRoute(files = files, startIndex = 1)?.startIndex)
    }

    @Test
    fun resolveMediaViewerRouteReturnsNullWhenNoPlayableFilesExist() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val localContent = FakeLocalContentRepository(
            existingMediaFiles = setOf("a.png"),
        )
        val resolver = MediaViewerRouteResolver(
            mediaFileExists = localContent::mediaFileExists,
            ioDispatcher = dispatcher,
        )

        val emptyRoute = resolver.resolveMediaViewerRoute(
            files = listOf("doc.html", "missing.png"),
            startIndex = 0,
        )
        assertNull(emptyRoute)
    }
}
