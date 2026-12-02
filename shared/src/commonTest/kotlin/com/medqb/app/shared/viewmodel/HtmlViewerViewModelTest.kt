package com.medqb.app.shared.viewmodel

import app.cash.turbine.test
import com.medqb.app.shared.domain.repository.LocalContentRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HtmlViewerViewModelTest {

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
    fun loadsHtmlDocumentForFileNameOnInit() = runTest(StandardTestDispatcher(scheduler)) {
        val expectedDoc = LocalContentRepository.HtmlDocumentResult(
            fileExists = true,
            sanitizedHtml = "<p>Clinical Pearl</p>",
        )
        val localContent = FakeLocalContentRepository(
            htmlDocuments = mapOf("notes.html" to expectedDoc),
        )
        val viewModel = HtmlViewerViewModel(
            fileName = "notes.html",
            localContentRepository = localContent,
            settingsRepository = FakeSettingsRepository(),
        )

        assertEquals("notes.html", viewModel.fileName)
        advanceUntilIdle()
        assertEquals(expectedDoc, viewModel.htmlDocument.value)
    }

    @Test
    fun fontScalePreferenceDefaultsToOneWhenUnsetAndReflectsStoredValueImmediately() = runTest(StandardTestDispatcher(scheduler)) {
        val unsetVm = HtmlViewerViewModel(
            fileName = "a.html",
            localContentRepository = FakeLocalContentRepository(),
            settingsRepository = FakeSettingsRepository(fontScalePreference = null),
        )
        assertEquals(1f, unsetVm.fontScalePreference.value)

        val storedVm = HtmlViewerViewModel(
            fileName = "b.html",
            localContentRepository = FakeLocalContentRepository(),
            settingsRepository = FakeSettingsRepository(fontScalePreference = 1.25f),
        )
        assertEquals(1.25f, storedVm.fontScalePreference.value)
    }

    @Test
    fun fontScalePreferenceReactsToRepositoryUpdatesAndNullReset() = runTest(StandardTestDispatcher(scheduler)) {
        val settingsRepo = FakeSettingsRepository(fontScalePreference = null)
        val viewModel = HtmlViewerViewModel(
            fileName = "notes.html",
            localContentRepository = FakeLocalContentRepository(),
            settingsRepository = settingsRepo,
        )

        viewModel.fontScalePreference.test {
            assertEquals(1f, awaitItem())

            settingsRepo.setFontScalePreference(1.4f)
            assertEquals(1.4f, awaitItem())

            settingsRepo.setFontScalePreference(null)
            assertEquals(1f, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
