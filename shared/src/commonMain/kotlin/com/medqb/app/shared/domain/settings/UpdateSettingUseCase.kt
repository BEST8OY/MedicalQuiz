package com.medqb.app.shared.domain.settings

import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.model.SubmissionMode

class UpdateSettingUseCase(
    private val settingsRepository: SettingsRepository,
) {
    fun setShowMetadata(enabled: Boolean) {
        settingsRepository.setShowMetadata(enabled)
    }

    fun setFontScalePreference(scale: Float?) {
        settingsRepository.setFontScalePreference(scale)
    }

    fun setLoggingEnabled(enabled: Boolean) {
        settingsRepository.setLoggingEnabled(enabled)
    }

    fun setSubmissionMode(mode: SubmissionMode) {
        settingsRepository.setSubmissionMode(mode)
    }
}
