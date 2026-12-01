package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.FileSystemHelper
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

open class DatabaseLifecycleRepositoryImpl(
    private val activeDatabaseHolder: ActiveDatabaseHolder,
    private val userDataManager: UserDataManager,
) : DatabaseLifecycleRepository {

    override suspend fun initializeUserData() {
        userDataManager.init()
    }

    override suspend fun openDatabase(dbName: String) {
        activeDatabaseHolder.clearOpenFailure()
        val current = activeDatabaseHolder.activeDatabase.value
        // Single atomic snapshot — name and connection can never disagree here.
        if (current != null && current.matchesFileName(dbName)) return

        if (current != null) {
            withContext(NonCancellable) {
                activeDatabaseHolder.closeDatabase()
            }
        }

        val dbPath = FileSystemHelper.getDatabasePath(dbName)
        val databaseManager = createDatabaseManager(dbPath, canonicalizeDbName(dbName))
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

    override suspend fun closeActiveDatabase() {
        withContext(NonCancellable) {
            activeDatabaseHolder.closeDatabase()
        }
    }

    override fun reportOpenFailure(dbName: String, error: Throwable) {
        activeDatabaseHolder.reportOpenFailure(dbName, error)
    }

    internal open fun createDatabaseManager(
        dbPath: String,
        canonicalDbName: String,
    ): ManagedDatabaseProvider = DatabaseManager(dbPath, canonicalDbName, userDataManager)
}
