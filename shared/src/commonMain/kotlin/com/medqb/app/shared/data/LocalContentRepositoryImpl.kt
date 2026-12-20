package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.model.HtmlSanitizer
import com.medqb.app.shared.platform.FileSystemClient
import com.medqb.app.shared.platform.MediaType
import com.medqb.app.shared.platform.MediaTypeUtils
import com.medqb.app.shared.platform.StoragePaths
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal class LocalContentRepositoryImpl(
    private val ioDispatcher: CoroutineDispatcher,
    private val storagePaths: StoragePaths,
    private val fileSystemClient: FileSystemClient,
) : LocalContentRepository {

    override suspend fun listDatabases(): List<String> = withContext(ioDispatcher) {
        fileSystemClient.listDatabases()
    }

    private fun safeMediaFilePath(mediaDir: String, fileName: String): String? {
        val trimmed = fileName.trim()
        if (trimmed.isBlank() || trimmed == "." || trimmed == "..") return null
        val path = "$mediaDir/$trimmed"
        return path.takeIf { fileSystemClient.isSafePath(mediaDir, it) }
    }

    override fun safeMediaFilePath(fileName: String): String? =
        safeMediaFilePath(storagePaths.getMediaDirectory(), fileName)

    override fun mediaFilePath(fileName: String): String =
        safeMediaFilePath(fileName).orEmpty()

    override suspend fun loadHtmlDocument(fileName: String): LocalContentRepository.HtmlDocumentResult = withContext(ioDispatcher) {
        val path = safeMediaFilePath(fileName)
        if (path == null || !fileSystemClient.exists(path)) {
            return@withContext LocalContentRepository.HtmlDocumentResult(
                fileExists = false,
                sanitizedHtml = null,
            )
        }

        val raw = fileSystemClient.readText(path)
        LocalContentRepository.HtmlDocumentResult(
            fileExists = true,
            sanitizedHtml = raw?.let(HtmlSanitizer::sanitizeForRichText),
        )
    }

    override suspend fun mediaFileExists(fileName: String): Boolean = withContext(ioDispatcher) {
        val path = safeMediaFilePath(fileName) ?: return@withContext false
        fileSystemClient.exists(path)
    }

    override suspend fun resolveOverlayPaths(mediaFiles: List<String>): Map<String, String?> = withContext(ioDispatcher) {
        val mediaDir = storagePaths.getMediaDirectory()
        val overlayDir = "$mediaDir/overlays"
        mediaFiles.associateWith { rawName ->
            val trimmed = rawName.trim()
            if (trimmed.isBlank() || safeMediaFilePath(mediaDir, trimmed) == null) {
                return@associateWith null
            }
            if (MediaTypeUtils.fromFileName(trimmed) != MediaType.IMAGE) {
                return@associateWith null
            }
            val baseName = trimmed.substringAfterLast('/').substringAfterLast('\\')
            val stem = baseName.substringBeforeLast('.', baseName)
            if (stem.isBlank()) {
                return@associateWith null
            }
            val overlayPath = "$overlayDir/$stem.jpg"
            if (fileSystemClient.isSafePath(overlayDir, overlayPath) && fileSystemClient.exists(overlayPath)) {
                overlayPath
            } else {
                null
            }
        }
    }

    override suspend fun saveMediaFile(fileName: String): LocalContentRepository.SaveMediaResult = withContext(ioDispatcher + NonCancellable) {
        val sourcePath = safeMediaFilePath(fileName) ?: return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        val saveDir = storagePaths.getSavedMediaDirectory()
        val sanitizedName = fileName.substringAfterLast("/").substringAfterLast("\\").trim()
        if (sanitizedName.isBlank() || sanitizedName == "." || sanitizedName == "..") {
            return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        }
        val destPath = "$saveDir/$sanitizedName"
        if (!fileSystemClient.isSafePath(saveDir, destPath)) {
            return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        }
        val success = fileSystemClient.copyFile(sourcePath, destPath)
        if (success) LocalContentRepository.SaveMediaResult.Success(destPath) else LocalContentRepository.SaveMediaResult.CopyFailed
    }
}
