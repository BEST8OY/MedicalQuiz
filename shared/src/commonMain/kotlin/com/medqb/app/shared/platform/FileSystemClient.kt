package com.medqb.app.shared.platform

/**
 * Injectable abstraction over [FileSystemHelper] operations for hermetic testing.
 */
interface FileSystemClient {
    fun exists(path: String): Boolean
    fun getMediaFile(fileName: String): String?
    fun readText(path: String): String?
    fun writeText(path: String, content: String)
    fun copyFile(source: String, destination: String): Boolean
    fun delete(path: String): Boolean
    fun getDatabasePath(dbName: String): String
    fun listDatabases(): List<String>
    fun isSafePath(parentDir: String, childPath: String): Boolean
}

/**
 * Default [FileSystemClient] delegating to [FileSystemHelper] using the configured [storagePaths].
 */
class DefaultFileSystemClient(
    private val storagePaths: StoragePaths = DefaultStoragePaths,
) : FileSystemClient {
    override fun exists(path: String): Boolean = FileSystemHelper.exists(path)

    override fun getMediaFile(fileName: String): String? {
        return FileSystemHelper.resolveSafeFile(storagePaths.getMediaDirectory(), fileName)
    }

    override fun readText(path: String): String? = FileSystemHelper.readText(path)

    override fun writeText(path: String, content: String) {
        FileSystemHelper.writeText(path, content)
    }

    override fun copyFile(source: String, destination: String): Boolean {
        return FileSystemHelper.copyFile(source, destination)
    }

    override fun delete(path: String): Boolean = FileSystemHelper.delete(path)

    override fun getDatabasePath(dbName: String): String {
        return "${storagePaths.getDatabaseDirectory()}/$dbName"
    }

    override fun listDatabases(): List<String> {
        return FileSystemHelper.listDatabasesIn(storagePaths.getDatabaseDirectory())
    }

    override fun isSafePath(parentDir: String, childPath: String): Boolean {
        return FileSystemHelper.isSafePath(parentDir, childPath)
    }
}
