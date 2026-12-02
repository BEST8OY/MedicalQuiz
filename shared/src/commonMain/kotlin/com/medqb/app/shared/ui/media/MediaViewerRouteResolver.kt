package com.medqb.app.shared.ui.media

import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.platform.MediaType
import com.medqb.app.shared.platform.MediaTypeUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Resolves a list of media file names into a [MedQBRoutes.MediaViewer] navigation route.
 */
class MediaViewerRouteResolver(
    private val mediaFileExists: suspend (String) -> Boolean,
    private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * Resolves [files] into a [MedQBRoutes.MediaViewer] route ready for navigation,
     * or `null` when no playable media files exist locally.
     */
    suspend fun resolveMediaViewerRoute(
        files: List<String>,
        startIndex: Int,
    ): MedQBRoutes.MediaViewer? = withContext(ioDispatcher) {
        val availableFiles = mutableListOf<String>()
        val seen = mutableSetOf<String>()
        for (fileName in files) {
            val isPlayableType = when (MediaTypeUtils.fromFileName(fileName)) {
                MediaType.IMAGE,
                MediaType.VIDEO,
                MediaType.AUDIO -> true
                else -> false
            }
            if (!isPlayableType) continue

            if (seen.add(fileName) && mediaFileExists(fileName)) {
                availableFiles.add(fileName)
            }
        }

        if (availableFiles.isEmpty()) return@withContext null

        val originalFile = files.getOrNull(startIndex)
        val safeIndex = if (originalFile != null) {
            availableFiles.indexOf(originalFile).coerceAtLeast(0)
        } else 0

        MedQBRoutes.MediaViewer(
            files = availableFiles,
            startIndex = safeIndex,
        )
    }
}
