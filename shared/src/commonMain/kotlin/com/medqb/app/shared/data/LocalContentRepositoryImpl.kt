package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.model.HtmlSanitizer
import com.medqb.app.shared.platform.FileSystemHelper
import com.medqb.app.shared.platform.StorageProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class LocalContentRepositoryImpl(
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LocalContentRepository {

    override suspend fun listDatabases(): List<String> = withContext(ioDispatcher) {
        FileSystemHelper.listDatabases()
    }

    override fun safeMediaFilePath(fileName: String): String? {
        val trimmed = fileName.trim()
        if (trimmed.isBlank() || trimmed == "." || trimmed == "..") return null
        val mediaDir = StorageProvider.getMediaDirectory()
        val path = "$mediaDir/$trimmed"
        return path.takeIf { FileSystemHelper.isSafePath(mediaDir, it) }
    }

    override fun mediaFilePath(fileName: String): String =
        safeMediaFilePath(fileName).orEmpty()

    override suspend fun loadHtmlDocument(fileName: String): LocalContentRepository.HtmlDocumentResult = withContext(ioDispatcher) {
        val path = safeMediaFilePath(fileName)
        if (path == null || !FileSystemHelper.exists(path)) {
            return@withContext LocalContentRepository.HtmlDocumentResult(
                fileExists = false,
                sanitizedHtml = null,
            )
        }

        val raw = FileSystemHelper.readText(path)
        LocalContentRepository.HtmlDocumentResult(
            fileExists = true,
            sanitizedHtml = raw?.let(HtmlSanitizer::sanitizeForRichText),
        )
    }

    override suspend fun mediaFileExists(fileName: String): Boolean = withContext(ioDispatcher) {
        val path = safeMediaFilePath(fileName) ?: return@withContext false
        FileSystemHelper.exists(path)
    }

    override suspend fun resolveOverlayPaths(mediaFiles: List<String>): Map<String, String?> = withContext(ioDispatcher) {
        mediaFiles.associateWith { fileName ->
            if (!fileName.startsWith("big_", ignoreCase = true) || fileName.endsWith(".svg", ignoreCase = true)) {
                return@associateWith null
            }
            val overlayFile = fileName.substringBeforeLast('.') + ".svg"
            val overlayPath = safeMediaFilePath(overlayFile) ?: return@associateWith null
            if (FileSystemHelper.exists(overlayPath)) overlayPath else null
        }
    }

    override suspend fun saveMediaFile(fileName: String): LocalContentRepository.SaveMediaResult = withContext(ioDispatcher + NonCancellable) {
        val sourcePath = safeMediaFilePath(fileName) ?: return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        val saveDir = StorageProvider.getSavedMediaDirectory()
        val sanitizedName = fileName.substringAfterLast("/").substringAfterLast("\\").trim()
        if (sanitizedName.isBlank() || sanitizedName == "." || sanitizedName == "..") {
            return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        }
        val destPath = "$saveDir/$sanitizedName"
        if (!FileSystemHelper.isSafePath(saveDir, destPath)) {
            return@withContext LocalContentRepository.SaveMediaResult.InvalidFileName
        }
        val success = FileSystemHelper.copyFile(sourcePath, destPath)
        if (success) LocalContentRepository.SaveMediaResult.Success(destPath) else LocalContentRepository.SaveMediaResult.CopyFailed
    }
}
