package com.medqb.app.shared.viewmodel

import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.model.SubmissionMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SettingsViewModelTest {

    private fun createViewModel(fakeRepo: FakeSettingsRepository) = SettingsViewModel(
        observeSettingsUseCase = ObserveSettingsUseCase(fakeRepo),
        updateSettingUseCase = UpdateSettingUseCase(fakeRepo),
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
    fun submissionModeReflectsStoredValueAndUpdates() {
        val fakeRepo = FakeSettingsRepository(submissionMode = SubmissionMode.INSTANT)
        val viewModel = createViewModel(fakeRepo)

        assertEquals(SubmissionMode.INSTANT, viewModel.submissionMode.value)

        viewModel.setSubmissionMode(SubmissionMode.MANUAL)
        assertEquals(SubmissionMode.MANUAL, viewModel.submissionMode.value)
        assertEquals(SubmissionMode.MANUAL, fakeRepo.submissionMode.value)
    }
}
