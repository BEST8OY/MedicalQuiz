package com.medqb.app.shared.viewmodel

import androidx.lifecycle.ViewModel
import com.medqb.app.shared.domain.settings.ObserveSettingsUseCase
import com.medqb.app.shared.domain.settings.UpdateSettingUseCase
import com.medqb.app.shared.model.SubmissionMode
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.StateFlow

@Inject
class SettingsViewModel(
    observeSettingsUseCase: ObserveSettingsUseCase,
    private val updateSettingUseCase: UpdateSettingUseCase,
) : ViewModel() {

    val showMetadata: StateFlow<Boolean> = observeSettingsUseCase.showMetadata
    val fontScalePreference: StateFlow<Float?> = observeSettingsUseCase.fontScalePreference
    val isLoggingEnabled: StateFlow<Boolean> = observeSettingsUseCase.isLoggingEnabled
    val submissionMode: StateFlow<SubmissionMode> = observeSettingsUseCase.submissionMode

    fun setShowMetadata(enabled: Boolean) {
        updateSettingUseCase.setShowMetadata(enabled)
    }

    fun setFontScalePreference(scale: Float?) {
        updateSettingUseCase.setFontScalePreference(scale)
    }

    fun setLoggingEnabled(enabled: Boolean) {
        updateSettingUseCase.setLoggingEnabled(enabled)
    }

    fun setSubmissionMode(mode: SubmissionMode) {
        updateSettingUseCase.setSubmissionMode(mode)
    }
}
