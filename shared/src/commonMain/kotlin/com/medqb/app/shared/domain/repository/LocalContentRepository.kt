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

    /**
     * Resolves annotated view images for the given media file names.
     *
     * Returns a map from each input media file name to the resolved path of its
     * annotated view JPG (the original image with annotations flattened in) at
     * `<mediaDir>/overlays/<stem>.jpg`, where `<stem>` is the flat basename
     * (directories stripped) with its extension removed. For example, `.jpg` and
     * `.jpeg` bases both look up `<stem>.jpg` in the overlays folder.
     *
     * Values are null when no overlay file exists, or when the input name is
     * invalid, is not a recognized image (e.g. SVG or video), or escapes the
     * media directory.
     */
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
