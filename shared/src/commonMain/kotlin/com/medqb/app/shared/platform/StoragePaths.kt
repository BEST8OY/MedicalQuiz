package com.medqb.app.shared.platform

/**
 * Injectable abstraction over platform storage directories for hermetic testing.
 */
interface StoragePaths {
    fun getInternalDataDirectory(): String
    fun getContentDirectory(): String
    fun getMediaDirectory(): String
    fun getDatabaseDirectory(): String
    fun getSavedMediaDirectory(): String
    fun getImageCacheDirectory(): String
    fun hasDatabaseFolder(): Boolean
    fun ensureDirectoryExists(path: String)
}

/**
 * Default [StoragePaths] implementation delegating to [StorageProvider].
 */
object DefaultStoragePaths : StoragePaths {
    override fun getInternalDataDirectory(): String = StorageProvider.getInternalDataDirectory()
    override fun getContentDirectory(): String = StorageProvider.getContentDirectory()
    override fun getMediaDirectory(): String = StorageProvider.getMediaDirectory()
    override fun getDatabaseDirectory(): String = StorageProvider.getDatabaseDirectory()
    override fun getSavedMediaDirectory(): String = StorageProvider.getSavedMediaDirectory()
    override fun getImageCacheDirectory(): String = StorageProvider.getImageCacheDirectory()
    override fun hasDatabaseFolder(): Boolean = StorageProvider.hasDatabaseFolder()
    override fun ensureDirectoryExists(path: String) = StorageProvider.ensureDirectoryExists(path)
}
