package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import com.medqb.app.shared.viewmodel.FakeSnackbarSink
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MediaContentHandlerTest {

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
    fun delegatesMediaPathExistenceAndOverlayLookups() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(SupervisorJob() + dispatcher)
        val localContent = FakeLocalContentRepository(
            existingMediaFiles = setOf("a.png"),
            overlayPaths = mapOf("a.png" to "/overlays/a.png"),
        )
        val handler = MediaContentHandler(
            localContentRepository = localContent,
            snackbarSink = FakeSnackbarSink(),
            applicationScope = appScope,
        )

        assertEquals("/media/a.png", handler.resolveMediaFilePath("a.png"))
        assertTrue(handler.mediaFileExists("a.png"))
        assertFalse(handler.mediaFileExists("missing.png"))
        assertEquals(mapOf("a.png" to "/overlays/a.png"), handler.resolveOverlayPaths(listOf("a.png")))
        appScope.cancel()
    }

    @Test
    fun saveMediaFileAsyncEmitsExpectedSnackbarsForAllOutcomes() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(SupervisorJob() + dispatcher)
        val localContent = FakeLocalContentRepository()
        val snackbarSink = FakeSnackbarSink()
        val handler = MediaContentHandler(
            localContentRepository = localContent,
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        localContent.saveResult = LocalContentRepository.SaveMediaResult.Success("/exports/a.png")
        handler.saveMediaFileAsync("a.png")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.InvalidFileName
        handler.saveMediaFileAsync("../bad")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.CopyFailed
        handler.saveMediaFileAsync("b.png")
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

    @Test
    fun saveMediaFileAsyncCatchesExceptionShowsFallbackSnackbarAndKeepsScopeAlive() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val uncaught = mutableListOf<Throwable>()
        val ceh = CoroutineExceptionHandler { _, throwable -> uncaught += throwable }
        val appScope = CoroutineScope(SupervisorJob() + dispatcher + ceh)
        val localContent = FakeLocalContentRepository().apply {
            saveError = IllegalStateException("disk full")
        }
        val snackbarSink = FakeSnackbarSink()
        val handler = MediaContentHandler(
            localContentRepository = localContent,
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        handler.saveMediaFileAsync("a.png")
        advanceUntilIdle()

        assertTrue(uncaught.isEmpty(), "Expected no uncaught exceptions on applicationScope, got $uncaught")
        assertEquals<List<SnackbarMessage>>(
            listOf(SnackbarMessage.Simple("Failed to save media")),
            snackbarSink.messages,
        )
        assertTrue(appScope.isActive)

        // Subsequent valid save still runs on the same applicationScope.
        localContent.saveError = null
        localContent.saveResult = LocalContentRepository.SaveMediaResult.Success("/exports/b.png")
        handler.saveMediaFileAsync("b.png")
        advanceUntilIdle()

        assertEquals<List<SnackbarMessage>>(
            listOf(
                SnackbarMessage.Simple("Failed to save media"),
                SnackbarMessage.Simple("Media saved to: /exports/b.png"),
            ),
            snackbarSink.messages,
        )
        appScope.cancel()
    }

    @Test
    fun saveMediaFileAsyncRethrowsCancellationExceptionWithoutErrorSnackbar() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val uncaught = mutableListOf<Throwable>()
        val ceh = CoroutineExceptionHandler { _, throwable -> uncaught += throwable }
        val appScope = CoroutineScope(SupervisorJob() + dispatcher + ceh)
        val localContent = FakeLocalContentRepository().apply {
            saveError = CancellationException("cancelled")
        }
        val snackbarSink = FakeSnackbarSink()
        val handler = MediaContentHandler(
            localContentRepository = localContent,
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        handler.saveMediaFileAsync("a.png")
        advanceUntilIdle()

        assertTrue(uncaught.isEmpty(), "CancellationException must not trigger CoroutineExceptionHandler")
        assertTrue(snackbarSink.messages.isEmpty(), "CancellationException must not emit an error snackbar")
        assertTrue(appScope.isActive)
        appScope.cancel()
    }
}
