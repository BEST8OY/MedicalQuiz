package com.medqb.app.shared.platform

import uk.co.caprica.vlcj.factory.discovery.NativeDiscovery

internal class VlcDiscoveryCache(
    private val discoverFn: () -> Boolean,
) {
    private val lock = Any()
    private var cachedResult: Boolean? = null
    private var lastError: String? = null

    fun isAvailable(): Boolean = synchronized(lock) {
        cachedResult?.let { return@synchronized it }
        val result = try {
            val available = discoverFn()
            lastError = null
            available
        } catch (e: Exception) {
            lastError = e.message
            false
        }
        cachedResult = result
        result
    }

    fun retry(): Boolean = synchronized(lock) {
        cachedResult = null
        lastError = null
        isAvailable()
    }

    fun getLastError(): String? = synchronized(lock) { lastError }

    fun reset() = synchronized(lock) {
        cachedResult = null
        lastError = null
    }
}

/**
 * Singleton for managing VLC discovery to avoid repeated discovery attempts.
 * Caches the discovery result and provides retry capability.
 */
object VlcDiscovery {
    private val cache = VlcDiscoveryCache { NativeDiscovery().discover() }

    /**
     * Checks if VLC is available, using cached result if available.
     * @return true if VLC is available, false otherwise
     */
    fun isAvailable(): Boolean = cache.isAvailable()

    /**
     * Retries VLC discovery, clearing the cache.
     * @return true if VLC is now available, false otherwise
     */
    fun retry(): Boolean = cache.retry()

    /**
     * Gets the last error message if discovery failed.
     * @return error message or null if no error occurred
     */
    fun getLastError(): String? = cache.getLastError()

    /**
     * Resets the discovery cache.
     */
    fun reset() {
        cache.reset()
    }
}
