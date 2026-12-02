package com.medqb.app.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MediaDescriptionRepository
import com.medqb.app.shared.domain.repository.SettingsRepository
import com.medqb.app.shared.model.MediaDescription
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MediaViewerViewModel(
    private val localContentRepository: LocalContentRepository,
    private val mediaDescriptionRepository: MediaDescriptionRepository,
    settingsRepository: SettingsRepository,
    private val snackbarSink: SnackbarSink,
    private val applicationScope: CoroutineScope,
) : ViewModel() {

    private val _mediaDescriptions = MutableStateFlow<Map<String, MediaDescription>>(emptyMap())
    val mediaDescriptions: StateFlow<Map<String, MediaDescription>> = _mediaDescriptions.asStateFlow()

    val fontScalePreference: StateFlow<Float> = settingsRepository.fontScalePreference
        .map { it ?: 1f }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = settingsRepository.fontScalePreference.value ?: 1f,
        )

    init {
        viewModelScope.launch {
            _mediaDescriptions.value = mediaDescriptionRepository.load()
        }
    }

    fun resolveMediaFilePath(fileName: String): String =
        localContentRepository.mediaFilePath(fileName)

    suspend fun mediaFileExists(fileName: String): Boolean =
        localContentRepository.mediaFileExists(fileName)

    suspend fun resolveOverlayPaths(files: List<String>): Map<String, String?> =
        localContentRepository.resolveOverlayPaths(files)

    fun saveMedia(fileName: String) {
        applicationScope.launch {
            val message = try {
                when (val result = localContentRepository.saveMediaFile(fileName)) {
                    is LocalContentRepository.SaveMediaResult.Success ->
                        "Media saved to: ${result.destPath}"
                    LocalContentRepository.SaveMediaResult.InvalidFileName ->
                        "Invalid file name"
                    LocalContentRepository.SaveMediaResult.CopyFailed ->
                        "Failed to save media"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(TAG, "Failed to save media file: $fileName", e)
                "Failed to save media"
            }
            snackbarSink.emitSnackbar(SnackbarMessage.Simple(message))
        }
    }

    private companion object {
        const val TAG = "MediaViewerViewModel"
    }
}
