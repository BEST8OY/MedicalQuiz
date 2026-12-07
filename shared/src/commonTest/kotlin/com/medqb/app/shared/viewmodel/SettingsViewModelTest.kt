package com.medqb.app.shared.viewmodel

import com.medqb.app.shared.model.SessionMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest {

    private fun createViewModel(fakeRepo: FakeSettingsRepository) = SettingsViewModel(
        settingsRepository = fakeRepo,
    )

    @Test
    fun reflectsDisabledShowMetadataImmediatelyWithoutFlash() {
        val fakeRepo = FakeSettingsRepository(showMetadata = false)
        val viewModel = createViewModel(fakeRepo)

        // Must be false immediately on creation — no flash of default true
        assertFalse(viewModel.showMetadata.value)
    }

    @Test
    fun togglingShowMetadataUpdatesRepositoryAndState() {
        val fakeRepo = FakeSettingsRepository(showMetadata = true)
        val viewModel = createViewModel(fakeRepo)

        assertTrue(viewModel.showMetadata.value)

        viewModel.setShowMetadata(false)
        assertFalse(viewModel.showMetadata.value)
        assertFalse(fakeRepo.showMetadata.value)

        viewModel.setShowMetadata(true)
        assertTrue(viewModel.showMetadata.value)
        assertTrue(fakeRepo.showMetadata.value)
    }

    @Test
    fun fontScalePreferenceReflectsStoredValueAndUpdates() {
        val fakeRepo = FakeSettingsRepository(fontScalePreference = 1.25f)
        val viewModel = createViewModel(fakeRepo)

        assertEquals(1.25f, viewModel.fontScalePreference.value)

        viewModel.setFontScalePreference(1.5f)
        assertEquals(1.5f, viewModel.fontScalePreference.value)
        assertEquals(1.5f, fakeRepo.fontScalePreference.value)

        viewModel.setFontScalePreference(null)
        assertNull(viewModel.fontScalePreference.value)
        assertNull(fakeRepo.fontScalePreference.value)
    }

    @Test
    fun loggingEnabledReflectsStoredValueAndUpdates() {
        val fakeRepo = FakeSettingsRepository(isLoggingEnabled = true)
        val viewModel = createViewModel(fakeRepo)

        assertTrue(viewModel.isLoggingEnabled.value)

        viewModel.setLoggingEnabled(false)
        assertFalse(viewModel.isLoggingEnabled.value)
        assertFalse(fakeRepo.isLoggingEnabled.value)
    }

    @Test
    fun sessionModeReflectsStoredValueAndUpdates() {
        val fakeRepo = FakeSettingsRepository(sessionMode = SessionMode.INSTANT)
        val viewModel = createViewModel(fakeRepo)

        assertEquals(SessionMode.INSTANT, viewModel.sessionMode.value)

        viewModel.setSessionMode(SessionMode.MANUAL)
        assertEquals(SessionMode.MANUAL, viewModel.sessionMode.value)
        assertEquals(SessionMode.MANUAL, fakeRepo.sessionMode.value)

        viewModel.setSessionMode(SessionMode.STUDY)
        assertEquals(SessionMode.STUDY, viewModel.sessionMode.value)
        assertEquals(SessionMode.STUDY, fakeRepo.sessionMode.value)
    }
}
