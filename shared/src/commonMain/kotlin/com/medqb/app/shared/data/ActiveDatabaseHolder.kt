package com.medqb.app.shared.data

import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.DatabaseOpenFailure
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.Logger
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Identity of the active question bank: canonical name and open connection as ONE
 * immutable value.
 *
 * Publishing them together means consumers can never observe a torn pair (new
 * provider still labeled with the previous name, or vice versa) across a database
 * switch, and staleness checks reduce to comparing one snapshot.
 */
internal data class ActiveDatabase(
    val name: String,
    val provider: DatabaseProvider,
) {
    /** True when [candidateFileName] (e.g. "bank.db") refers to this database. */
    fun matchesFileName(candidateFileName: String): Boolean =
        name == canonicalizeDbName(candidateFileName)
}

/**
 * Thread-safe holder for the active database connection and its identity.
 */
internal class ActiveDatabaseHolder(
    private val closeContext: CoroutineContext = EmptyCoroutineContext,
) : ActiveDatabaseState {
    private val mutex = Mutex()
    private var nextInstanceId = 0L

    private val _activeDatabase = MutableStateFlow<ActiveDatabase?>(null)
    val activeDatabase: StateFlow<ActiveDatabase?> = _activeDatabase.asStateFlow()

    private val _activeDatabaseInfo = MutableStateFlow<ActiveDatabaseInfo?>(null)
    override val activeDatabaseInfo: StateFlow<ActiveDatabaseInfo?> = _activeDatabaseInfo.asStateFlow()

    private val _openFailure = MutableStateFlow<DatabaseOpenFailure?>(null)
    override val openFailure: StateFlow<DatabaseOpenFailure?> = _openFailure.asStateFlow()

    suspend fun setDatabase(name: String, provider: DatabaseProvider) = mutex.withLock {
        val old = _activeDatabase.value
        val canonical = canonicalizeDbName(name)
        val instanceId = ++nextInstanceId
        _openFailure.value = null
        // Ordering invariant: update _activeDatabase BEFORE _activeDatabaseInfo so any
        // collector waking on activeDatabaseInfo observes the matching provider in QuestionBankRepositoryImpl.
        _activeDatabase.value = ActiveDatabase(canonical, provider)
        _activeDatabaseInfo.value = ActiveDatabaseInfo(name = canonical, instanceId = instanceId)
        closeQuietly(old?.provider, unlessSameAs = provider)
    }

    suspend fun closeDatabase() = mutex.withLock {
        withContext(NonCancellable) {
            val old = _activeDatabase.value
            _openFailure.value = null
            _activeDatabase.value = null
            _activeDatabaseInfo.value = null
            closeQuietly(old?.provider)
        }
    }

    fun clearOpenFailure() {
        _openFailure.value = null
    }

    fun reportOpenFailure(name: String, error: Throwable) {
        val canonical = canonicalizeDbName(name)
        val detail = error.message?.takeIf { it.isNotBlank() } ?: "Failed to open database"
        _openFailure.value = DatabaseOpenFailure(
            dbName = canonical,
            message = detail,
        )
    }

    private suspend fun closeQuietly(
        provider: DatabaseProvider?,
        unlessSameAs: DatabaseProvider? = null,
    ) {
        if (provider == null || provider === unlessSameAs) return
        withContext(NonCancellable + closeContext) {
            try {
                provider.closeDatabase()
            } catch (e: Exception) {
                Logger.e("ActiveDatabaseHolder", "Error closing old database connection", e)
            }
        }
    }
}
