package com.medqb.app.shared.domain.settings

import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.model.AppSettings
import com.medqb.app.shared.model.SubmissionMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class ObserveSettingsUseCase(
    private val settingsRepository: SettingsRepository,
) {
    val showMetadata: StateFlow<Boolean> get() = settingsRepository.showMetadata
    val fontScalePreference: StateFlow<Float?> get() = settingsRepository.fontScalePreference
    val isLoggingEnabled: StateFlow<Boolean> get() = settingsRepository.isLoggingEnabled
    val submissionMode: StateFlow<SubmissionMode> get() = settingsRepository.submissionMode

    fun observeAll(): Flow<AppSettings> = combine(
        settingsRepository.showMetadata,
        settingsRepository.fontScalePreference,
        settingsRepository.isLoggingEnabled,
        settingsRepository.submissionMode,
    ) { showMetadata, fontScalePreference, isLoggingEnabled, submissionMode ->
        AppSettings(
            showMetadata = showMetadata,
            fontScalePreference = fontScalePreference,
            isLoggingEnabled = isLoggingEnabled,
            submissionMode = submissionMode,
        )
    }.distinctUntilChanged()

    fun currentSnapshot(): AppSettings = AppSettings(
        showMetadata = settingsRepository.showMetadata.value,
        fontScalePreference = settingsRepository.fontScalePreference.value,
        isLoggingEnabled = settingsRepository.isLoggingEnabled.value,
        submissionMode = settingsRepository.submissionMode.value,
    )
}
