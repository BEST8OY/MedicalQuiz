package com.medqb.app.shared.orchestration

import com.medqb.app.shared.domain.repository.DatabaseCatalogGateway
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Coordinates app startup routines: listing available DBs and serializing DB open/close lifecycle.
 */
open class AppStartupCoordinator(
    private val localContentRepository: LocalContentRepository,
    private val databaseLifecycleRepository: DatabaseLifecycleRepository,
) : DatabaseCatalogGateway {
    private val dbLifecycleMutex = Mutex()

    override suspend fun initializeApp(): List<String> {
        databaseLifecycleRepository.initializeUserData()
        return localContentRepository.listDatabases()
    }

    override suspend fun refreshDatabases(): List<String> {
        databaseLifecycleRepository.initializeUserData()
        return localContentRepository.listDatabases()
    }

    open suspend fun closeActiveDatabase() {
        dbLifecycleMutex.withLock {
            withContext(NonCancellable) {
                databaseLifecycleRepository.closeActiveDatabase()
            }
        }
    }

    open suspend fun handleDatabaseSelection(
        selectedDatabase: String?,
    ): DatabaseSelectionDecision? {
        val dbName = selectedDatabase ?: return null
        return try {
            dbLifecycleMutex.withLock {
                databaseLifecycleRepository.openDatabase(dbName)
            }
            DatabaseSelectionDecision(
                initializedDatabase = dbName,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AppStartupCoordinator", "Failed to open database $dbName", e)
            databaseLifecycleRepository.reportOpenFailure(dbName, e)
            null
        }
    }
}

data class DatabaseSelectionDecision(
    val initializedDatabase: String,
)
