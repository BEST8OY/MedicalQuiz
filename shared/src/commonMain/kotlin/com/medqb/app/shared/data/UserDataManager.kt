package com.medqb.app.shared.data

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.withWriteTransaction
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.medqb.app.shared.data.local.UserDatabase
import com.medqb.app.shared.data.local.dao.RoomLogDao
import com.medqb.app.shared.data.local.dao.RoomMarkedQuestionDao
import com.medqb.app.shared.data.local.dao.RoomSessionHistoryDao
import com.medqb.app.shared.data.local.dao.RoomTextHighlightDao
import com.medqb.app.shared.platform.DefaultStoragePaths
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.platform.StoragePaths
import kotlin.concurrent.Volatile
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Owns the single user database (logs, text highlights, quiz sessions/history) via Room.
 *
 * All multi-statement writes that span DAOs (e.g. log insert + session link) must go
 * through [withTransaction] so they commit atomically — there is only one database now.
 */
internal class UserDataManager(
    private val applicationScope: CoroutineScope,
    private val ioDispatcher: CoroutineDispatcher,
    private val storagePaths: StoragePaths = DefaultStoragePaths,
    private val databaseFactory: suspend () -> UserDatabase = {
        buildDefaultUserDatabase(storagePaths)
    },
) : UserDataStore {
    private val mutex = Mutex()
    private val reinitGuard = Mutex()

    @Volatile
    private var database: UserDatabase? = null

    @Volatile
    private var activeReinit: Deferred<Unit>? = null

    private var currentEpoch = 0L
    private var wasClosed = false
    private var lastOpenFailed = false

    private val _dbState = MutableStateFlow<UserDataStore.DbState>(UserDataStore.DbState.Open(0L))
    override val dbState: StateFlow<UserDataStore.DbState> = _dbState.asStateFlow()

    private fun nextOpenEpoch(): Long = ++currentEpoch

    override fun isReinitializingOrClosed(): Boolean =
        activeReinit?.isActive == true || _dbState.value is UserDataStore.DbState.Closed

    private suspend fun getDatabase(): UserDatabase {
        database?.let { return it }
        return withContext(ioDispatcher) {
            mutex.withLock {
                database?.let { return@withLock it }
                openDatabaseLocked()
            }
        }
    }

    private suspend fun openDatabaseLocked(): UserDatabase {
        try {
            val db = databaseFactory()
            database = db
            if (wasClosed || lastOpenFailed) {
                wasClosed = false
                lastOpenFailed = false
                _dbState.value = UserDataStore.DbState.Open(nextOpenEpoch())
            }
            return db
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            lastOpenFailed = true
            Logger.e("UserDataManager", "Error initializing user data database", e)
            throw e
        }
    }

    override suspend fun init() {
        withContext(ioDispatcher) {
            getDatabase()
        }
    }

    /**
     * Closes any previously open user database and opens a fresh instance on the app scope so
     * caller (Activity) cancellation during a config change cannot leave the singleton closed.
     */
    override suspend fun reinitialize() {
        val job = reinitGuard.withLock {
            val previous = activeReinit
            _dbState.value = UserDataStore.DbState.Closed
            lateinit var created: Deferred<Unit>
            created = applicationScope.async(context = ioDispatcher, start = CoroutineStart.LAZY) {
                try {
                    if (previous != null) {
                        try {
                            previous.await()
                        } catch (e: CancellationException) {
                            if (!coroutineContext.isActive) throw e
                        } catch (_: Exception) {
                            // Previous reinit failed; proceed with fresh reinitialization.
                        }
                    }
                    mutex.withLock {
                        database?.close()
                        database = null
                        wasClosed = true
                        _dbState.value = UserDataStore.DbState.Closed
                        openDatabaseLocked()
                        Unit
                    }
                } finally {
                    withContext(NonCancellable) {
                        reinitGuard.withLock {
                            if (activeReinit === created) {
                                activeReinit = null
                            }
                        }
                    }
                }
            }
            activeReinit = created
            created.start()
            created
        }
        job.await()
    }

    /**
     * Awaits any in-flight [reinitialize] on the app scope and ensures the database is open.
     */
    override suspend fun awaitOpen() {
        val inFlight = reinitGuard.withLock { activeReinit }
        if (inFlight != null) {
            inFlight.await()
        } else if (database == null || _dbState.value is UserDataStore.DbState.Closed) {
            init()
        }
    }

    override suspend fun logDao(): RoomLogDao = getDatabase().logDao()

    override suspend fun sessionHistoryDao(): RoomSessionHistoryDao = getDatabase().sessionHistoryDao()

    override suspend fun textHighlightDao(): RoomTextHighlightDao = getDatabase().textHighlightDao()

    override suspend fun markedQuestionDao(): RoomMarkedQuestionDao = getDatabase().markedQuestionDao()

    /**
     * Runs [block] inside a single write transaction on the user database.
     */
    override suspend fun <R> withTransaction(block: suspend () -> R): R =
        withContext(ioDispatcher) {
            getDatabase().withWriteTransaction { block() }
        }

    override suspend fun close() = withContext(ioDispatcher) {
        mutex.withLock {
            database?.close()
            database = null
            wasClosed = true
            _dbState.value = UserDataStore.DbState.Closed
        }
    }
}

private fun buildDefaultUserDatabase(storagePaths: StoragePaths): UserDatabase {
    val dbDir = storagePaths.getContentDirectory()
    storagePaths.ensureDirectoryExists(dbDir)
    return Room.databaseBuilder<UserDatabase>("$dbDir/user_data.db")
        .setDriver(BundledSQLiteDriver())
        .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
        .build()
}
