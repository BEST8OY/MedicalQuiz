package com.medqb.app.shared.domain.repository

interface DatabaseLifecycleRepository {
    suspend fun initializeUserData()
    suspend fun openDatabase(dbName: String)
    suspend fun closeActiveDatabase()
    fun reportOpenFailure(dbName: String, error: Throwable)
}
