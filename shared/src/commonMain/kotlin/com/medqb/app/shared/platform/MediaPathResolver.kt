package com.medqb.app.shared.platform

/**
 * Bounded LRU cache for resolving media filenames to local filesystem paths.
 */
object MediaPathResolver {
    private const val MEDIA_PATH_CACHE_SIZE = 100
    private val mediaPathCache = object : LinkedHashMap<String, String?>(MEDIA_PATH_CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, String?>?): Boolean = size > MEDIA_PATH_CACHE_SIZE
    }

    fun getCachedMediaPath(fileName: String?): String? {
        if (fileName.isNullOrBlank()) return null
        synchronized(mediaPathCache) {
            return mediaPathCache[fileName]
        }
    }

    fun getMediaPath(fileName: String?): String? {
        if (fileName.isNullOrBlank()) return null
        synchronized(mediaPathCache) {
            if (mediaPathCache.containsKey(fileName)) {
                return mediaPathCache[fileName]
            }
        }
        val path = FileSystemHelper.getMediaFile(fileName)
        synchronized(mediaPathCache) {
            mediaPathCache[fileName] = path
        }
        return path
    }

    fun clearCache() {
        synchronized(mediaPathCache) {
            mediaPathCache.clear()
        }
    }
}
