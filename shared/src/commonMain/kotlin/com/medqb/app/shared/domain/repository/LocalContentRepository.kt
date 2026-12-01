package com.medqb.app.shared.domain.repository

/**
 * Read/write access to the app's local content directory: question-bank
 * databases, media files, and HTML documents.
 *
 * All filesystem work is confined to a configurable I/O dispatcher so tests can
 * keep it on their own scheduler.
 */
interface LocalContentRepository {

    suspend fun listDatabases(): List<String>

    fun safeMediaFilePath(fileName: String): String?

    fun mediaFilePath(fileName: String): String

    suspend fun loadHtmlDocument(fileName: String): HtmlDocumentResult

    suspend fun mediaFileExists(fileName: String): Boolean

    suspend fun resolveOverlayPaths(mediaFiles: List<String>): Map<String, String?>

    suspend fun saveMediaFile(fileName: String): SaveMediaResult

    data class HtmlDocumentResult(
        val fileExists: Boolean,
        val sanitizedHtml: String?,
    )

    sealed class SaveMediaResult {
        data class Success(val destPath: String) : SaveMediaResult()
        data object InvalidFileName : SaveMediaResult()
        data object CopyFailed : SaveMediaResult()
    }
}
