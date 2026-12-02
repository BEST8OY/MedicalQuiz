package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.FileSystemClient
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class DatabaseLifecycleRepositoryImpl(
    private val activeDatabaseHolder: ActiveDatabaseHolder,
    private val userDataStore: UserDataStore,
    private val fileSystemClient: FileSystemClient,
    private val databaseManagerFactory: (dbPath: String, canonicalDbName: String) -> ManagedDatabaseProvider,
) : DatabaseLifecycleRepository {
    private val dbLifecycleMutex = Mutex()

    override suspend fun initializeUserData() {
        userDataStore.init()
    }

    override suspend fun openDatabase(dbName: String) {
        dbLifecycleMutex.withLock {
            activeDatabaseHolder.clearOpenFailure()
            val current = activeDatabaseHolder.activeDatabase.value
            // Single atomic snapshot — name and connection can never disagree here.
            if (current != null && current.matchesFileName(dbName)) return@withLock

            if (current != null) {
                closeActiveDatabaseLocked()
            }

            val dbPath = fileSystemClient.getDatabasePath(dbName)
            val databaseManager = databaseManagerFactory(dbPath, canonicalizeDbName(dbName))
            try {
                databaseManager.init()
                activeDatabaseHolder.setDatabase(dbName, databaseManager)
            } catch (e: Throwable) {
                if (activeDatabaseHolder.activeDatabase.value?.provider !== databaseManager) {
                    withContext(NonCancellable) {
                        try {
                            databaseManager.closeDatabase()
                        } catch (closeEx: Exception) {
                            Logger.e("DatabaseLifecycleRepositoryImpl", "Error closing aborted database $dbName", closeEx)
                        }
                    }
                }
                throw e
            }
        }
    }

    override suspend fun closeActiveDatabase() {
        dbLifecycleMutex.withLock {
            closeActiveDatabaseLocked()
        }
    }

    private suspend fun closeActiveDatabaseLocked() {
        withContext(NonCancellable) {
            activeDatabaseHolder.closeDatabase()
        }
    }

    override fun reportOpenFailure(dbName: String, error: Throwable) {
        activeDatabaseHolder.reportOpenFailure(dbName, error)
    }
}
