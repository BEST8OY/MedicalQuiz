package com.medqb.app.shared.domain.repository

/**
 * Public lifecycle contract for user-database initialization and permission-grant reinitialization.
 */
interface UserDataLifecycle {
    fun isReinitializingOrClosed(): Boolean
    suspend fun reinitialize()
    suspend fun awaitOpen()
    suspend fun close()
}
