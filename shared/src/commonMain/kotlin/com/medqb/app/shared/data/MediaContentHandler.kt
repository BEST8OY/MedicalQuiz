package com.medqb.app.shared.data

import com.medqb.app.shared.domain.SnackbarSink
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.domain.repository.MediaContentGateway
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class MediaContentHandler(
    private val localContentRepository: LocalContentRepository,
    private val snackbarSink: SnackbarSink,
    private val applicationScope: CoroutineScope,
) : MediaContentGateway {
    override fun resolveMediaFilePath(fileName: String): String =
        localContentRepository.mediaFilePath(fileName)

    override suspend fun mediaFileExists(fileName: String): Boolean =
        localContentRepository.mediaFileExists(fileName)

    override suspend fun resolveOverlayPaths(files: List<String>): Map<String, String?> =
        localContentRepository.resolveOverlayPaths(files)

    override fun saveMediaFileAsync(fileName: String) {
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
        const val TAG = "MediaContentHandler"
    }
}
