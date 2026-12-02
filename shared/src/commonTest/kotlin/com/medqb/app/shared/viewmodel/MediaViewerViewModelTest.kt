package com.medqb.app.shared.viewmodel

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.model.MediaDescription
import com.medqb.app.shared.model.SnackbarMessage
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class MediaViewerViewModelTest {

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
    fun loadsMediaDescriptionsAndDelegatesRepositoryOperations() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(SupervisorJob() + dispatcher)
        val localContent = FakeLocalContentRepository(
            pathPrefix = "/cache/",
            existingMediaFiles = setOf("img1.png"),
            overlayPaths = mapOf("img1.png" to "/cache/overlay1.png"),
        )
        val descRepo = FakeMediaDescriptionRepository(
            descriptions = mapOf(
                "img1.png" to MediaDescription(
                    imageName = "img1.png",
                    title = "CXR",
                    description = "Chest X-ray",
                ),
            ),
        )
        val settingsRepo = FakeSettingsRepository(fontScalePreference = 1.25f)
        val viewModel = MediaViewerViewModel(
            localContentRepository = localContent,
            mediaDescriptionRepository = descRepo,
            settingsRepository = settingsRepo,
            snackbarSink = FakeSnackbarSink(),
            applicationScope = appScope,
        )

        val collectedScales = mutableListOf<Float>()
        val collectJob = CoroutineScope(dispatcher).launch {
            viewModel.fontScalePreference.collect { collectedScales += it }
        }
        advanceUntilIdle()

        assertEquals("Chest X-ray", viewModel.mediaDescriptions.value["img1.png"]?.description)
        assertEquals(1.25f, viewModel.fontScalePreference.first())
        assertEquals("/cache/img1.png", viewModel.resolveMediaFilePath("img1.png"))
        assertTrue(viewModel.mediaFileExists("img1.png"))
        assertFalse(viewModel.mediaFileExists("missing.png"))
        assertEquals(
            mapOf("img1.png" to "/cache/overlay1.png"),
            viewModel.resolveOverlayPaths(listOf("img1.png")),
        )

        settingsRepo.setFontScalePreference(null)
        advanceUntilIdle()
        assertEquals(1f, collectedScales.last())
        collectJob.cancel()
        appScope.cancel()
    }

    @Test
    fun saveMediaEmitsExpectedSnackbarsForAllOutcomes() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val appScope = CoroutineScope(SupervisorJob() + dispatcher)
        val localContent = FakeLocalContentRepository()
        val snackbarSink = FakeSnackbarSink()
        val viewModel = MediaViewerViewModel(
            localContentRepository = localContent,
            mediaDescriptionRepository = FakeMediaDescriptionRepository(),
            settingsRepository = FakeSettingsRepository(),
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        localContent.saveResult = LocalContentRepository.SaveMediaResult.Success("/exports/a.png")
        viewModel.saveMedia("a.png")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.InvalidFileName
        viewModel.saveMedia("../bad")
        advanceUntilIdle()

        localContent.saveResult = LocalContentRepository.SaveMediaResult.CopyFailed
        viewModel.saveMedia("b.png")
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
    fun saveMediaCatchesExceptionShowsFallbackSnackbarAndKeepsScopeAlive() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val uncaught = mutableListOf<Throwable>()
        val ceh = CoroutineExceptionHandler { _, throwable -> uncaught += throwable }
        val appScope = CoroutineScope(SupervisorJob() + dispatcher + ceh)
        val localContent = FakeLocalContentRepository().apply {
            saveError = IllegalStateException("disk full")
        }
        val snackbarSink = FakeSnackbarSink()
        val viewModel = MediaViewerViewModel(
            localContentRepository = localContent,
            mediaDescriptionRepository = FakeMediaDescriptionRepository(),
            settingsRepository = FakeSettingsRepository(),
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        viewModel.saveMedia("a.png")
        advanceUntilIdle()

        assertTrue(uncaught.isEmpty(), "Expected no uncaught exceptions on applicationScope, got $uncaught")
        assertEquals<List<SnackbarMessage>>(
            listOf(SnackbarMessage.Simple("Failed to save media")),
            snackbarSink.messages,
        )
        assertTrue(appScope.isActive)

        localContent.saveError = null
        localContent.saveResult = LocalContentRepository.SaveMediaResult.Success("/exports/b.png")
        viewModel.saveMedia("b.png")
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
    fun saveMediaRethrowsCancellationExceptionWithoutErrorSnackbar() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val uncaught = mutableListOf<Throwable>()
        val ceh = CoroutineExceptionHandler { _, throwable -> uncaught += throwable }
        val appScope = CoroutineScope(SupervisorJob() + dispatcher + ceh)
        val localContent = FakeLocalContentRepository().apply {
            saveError = CancellationException("cancelled")
        }
        val snackbarSink = FakeSnackbarSink()
        val viewModel = MediaViewerViewModel(
            localContentRepository = localContent,
            mediaDescriptionRepository = FakeMediaDescriptionRepository(),
            settingsRepository = FakeSettingsRepository(),
            snackbarSink = snackbarSink,
            applicationScope = appScope,
        )

        viewModel.saveMedia("a.png")
        advanceUntilIdle()

        assertTrue(uncaught.isEmpty(), "CancellationException must not trigger CoroutineExceptionHandler")
        assertTrue(snackbarSink.messages.isEmpty(), "CancellationException must not emit an error snackbar")
        assertTrue(appScope.isActive)
        appScope.cancel()
    }
}
