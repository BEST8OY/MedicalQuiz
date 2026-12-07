package com.medqb.app.shared.viewmodel

import androidx.lifecycle.ViewModel
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.model.SessionMode
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val showMetadata: StateFlow<Boolean> = settingsRepository.showMetadata
    val fontScalePreference: StateFlow<Float?> = settingsRepository.fontScalePreference
    val isLoggingEnabled: StateFlow<Boolean> = settingsRepository.isLoggingEnabled
    val sessionMode: StateFlow<SessionMode> = settingsRepository.sessionMode

    fun setShowMetadata(enabled: Boolean) {
        settingsRepository.setShowMetadata(enabled)
    }

    fun setFontScalePreference(scale: Float?) {
        settingsRepository.setFontScalePreference(scale)
    }

    fun setLoggingEnabled(enabled: Boolean) {
        settingsRepository.setLoggingEnabled(enabled)
    }

    fun setSessionMode(mode: SessionMode) {
        settingsRepository.setSessionMode(mode)
    }
}
