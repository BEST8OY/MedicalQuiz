package com.medqb.app.shared.platform

expect object FileSystemHelper {
    fun exists(path: String): Boolean
    fun getMediaFile(fileName: String): String?
    fun readText(path: String): String?
    fun writeText(path: String, content: String)
    fun copyFile(source: String, destination: String): Boolean
    fun delete(path: String): Boolean
    fun getDatabasePath(dbName: String): String
    fun listDatabases(): List<String>
    fun listDatabasesIn(directory: String): List<String>
    fun resolveSafeFile(parentDir: String, relativePath: String): String?
    fun isSafePath(parentDir: String, childPath: String): Boolean
}

internal fun isPathWithinDirectory(
    parentCanonical: String,
    childCanonical: String,
    separator: Char,
): Boolean {
    if (parentCanonical.isEmpty() || childCanonical.isEmpty()) return false
    if (childCanonical == parentCanonical) return true
    val prefix = if (parentCanonical.endsWith(separator)) parentCanonical else "$parentCanonical$separator"
    return childCanonical.startsWith(prefix)
}
