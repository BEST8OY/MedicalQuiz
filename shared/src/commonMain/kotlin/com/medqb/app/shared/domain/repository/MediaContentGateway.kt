package com.medqb.app.shared.domain.repository

interface MediaContentGateway {
    fun resolveMediaFilePath(fileName: String): String
    suspend fun mediaFileExists(fileName: String): Boolean
    suspend fun resolveOverlayPaths(files: List<String>): Map<String, String?>
    fun saveMediaFileAsync(fileName: String)
}
