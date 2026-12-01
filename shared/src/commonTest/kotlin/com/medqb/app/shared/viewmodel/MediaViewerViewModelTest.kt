package com.medqb.app.shared.viewmodel

import com.medqb.app.shared.domain.media.ResolveMediaDescriptionUseCase
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.model.MediaDescription
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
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
    fun loadsMediaDescriptionsAndDelegatesGatewayOperations() = runTest(StandardTestDispatcher(scheduler)) {
        val gateway = FakeMediaContentGateway(
            pathPrefix = "/cache/",
            existingFiles = setOf("img1.png"),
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
            mediaContentGateway = gateway,
            resolveMediaDescriptionUseCase = ResolveMediaDescriptionUseCase(descRepo),
            observeSettingsUseCase = ObserveSettingsUseCase(settingsRepo),
        )

        val collectedScales = mutableListOf<Float>()
        val collectJob = CoroutineScope(StandardTestDispatcher(scheduler)).launch {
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

        viewModel.saveMedia("img1.png")
        assertEquals(listOf("img1.png"), gateway.savedFiles)

        settingsRepo.setFontScalePreference(null)
        advanceUntilIdle()
        assertEquals(1f, collectedScales.last())
        collectJob.cancel()
    }
}
