package com.medqb.app.shared.data

import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.platform.DefaultFileSystemClient
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeUserDataManager
import java.util.Collections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DatabaseLifecycleSerializationTest {

    private class FakeManagedDatabase(
        private val delegate: FakeDatabaseProvider,
        private val onInit: suspend () -> Unit = {},
        private val onClose: () -> Unit = {},
    ) : ManagedDatabaseProvider, DatabaseProvider by delegate {
        var initStarted = false
        var closeCount = 0

        override suspend fun init() {
            initStarted = true
            onInit()
        }

        override suspend fun closeDatabase() {
            closeCount++
            onClose()
        }
    }

    @Test
    fun closeActiveDatabaseAndOpenDatabaseAreStrictlySerialized() = runTest {
        val holder = ActiveDatabaseHolder()
        val closeStarted = CompletableDeferred<Unit>()
        val closeGate = CompletableDeferred<Unit>()
        val events = Collections.synchronizedList(mutableListOf<String>())

        try {
            val slowCloseDelegate = object : DatabaseProvider by FakeDatabaseProvider("Cardio.db") {
                override suspend fun closeDatabase() {
                    events += "close:await"
                    closeStarted.complete(Unit)
                    closeGate.await()
                    events += "close:done"
                }
            }
            holder.setDatabase("Cardio.db", slowCloseDelegate)

            val nextDb = FakeManagedDatabase(
                delegate = FakeDatabaseProvider("Renal.db"),
                onInit = { events += "open:Renal.db" },
            )
            val lifecycleRepository = DatabaseLifecycleRepositoryImpl(
                activeDatabaseHolder = holder,
                userDataStore = FakeUserDataManager(),
                fileSystemClient = DefaultFileSystemClient(),
                databaseManagerFactory = { _, _ -> nextDb },
            )

            val closeJob = async { lifecycleRepository.closeActiveDatabase() }
            closeStarted.await()
            assertEquals(listOf("close:await"), events.toList())

            val openJob = async { lifecycleRepository.openDatabase("Renal.db") }
            runCurrent()
            // Open must wait until close completes before initializing Renal.db.
            assertEquals(listOf("close:await"), events.toList())

            closeGate.complete(Unit)
            closeJob.await()
            openJob.await()

            assertEquals(listOf("close:await", "close:done", "open:Renal.db"), events.toList())
            assertEquals("Renal", holder.activeDatabase.value?.name)
        } finally {
            closeStarted.complete(Unit)
            closeGate.complete(Unit)
        }
    }

    @Test
    fun cancellingOpenDatabaseMidInitClosesDatabaseWithoutLeakingAndReleasesMutex() = runTest {
        val holder = ActiveDatabaseHolder()
        val initGate = CompletableDeferred<Unit>()
        val createdDbs = mutableListOf<FakeManagedDatabase>()

        try {
            val lifecycleRepository = DatabaseLifecycleRepositoryImpl(
                activeDatabaseHolder = holder,
                userDataStore = FakeUserDataManager(),
                fileSystemClient = DefaultFileSystemClient(),
                databaseManagerFactory = { _, canonicalDbName ->
                    FakeManagedDatabase(
                        delegate = FakeDatabaseProvider(canonicalDbName),
                        onInit = {
                            if (canonicalDbName == "Cardio") {
                                initGate.await()
                            }
                        },
                    ).also { createdDbs += it }
                },
            )

            val openJob = async { lifecycleRepository.openDatabase("Cardio.db") }
            runCurrent()
            val abortedDb = createdDbs.single()
            assertTrue(abortedDb.initStarted)

            openJob.cancelAndJoin()

            assertEquals(1, abortedDb.closeCount, "Aborted DB open must close its SQLite connection under NonCancellable")
            assertNull(holder.activeDatabase.value, "Cancelled DB open must not publish into ActiveDatabaseHolder")

            // Subsequent open must succeed, proving dbLifecycleMutex was released cleanly.
            lifecycleRepository.openDatabase("Renal.db")
            assertEquals("Renal", holder.activeDatabase.value?.name)
            assertEquals(2, createdDbs.size)
        } finally {
            initGate.complete(Unit)
        }
    }

    @Test
    fun openDatabaseSkipsReopenWhenMatchingDbAlreadyActiveAndClosesPreviousOnSwitch() = runTest {
        val holder = ActiveDatabaseHolder()
        val createdDbs = mutableListOf<FakeManagedDatabase>()
        val lifecycleRepository = DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = holder,
            userDataStore = FakeUserDataManager(),
            fileSystemClient = DefaultFileSystemClient(),
            databaseManagerFactory = { _, canonicalDbName ->
                FakeManagedDatabase(
                    delegate = FakeDatabaseProvider(canonicalDbName),
                ).also { createdDbs += it }
            },
        )

        lifecycleRepository.openDatabase("Cardio.db")
        assertEquals(1, createdDbs.size)
        assertEquals("Cardio", holder.activeDatabase.value?.name)

        // Same database (canonical match) is a no-op
        lifecycleRepository.openDatabase("Cardio")
        assertEquals(1, createdDbs.size)
        assertEquals(0, createdDbs[0].closeCount)

        // Different database closes previous via closeActiveDatabaseLocked() without deadlocking non-reentrant Mutex
        lifecycleRepository.openDatabase("Renal.db")
        assertEquals(2, createdDbs.size)
        assertEquals(1, createdDbs[0].closeCount)
        assertEquals("Renal", holder.activeDatabase.value?.name)
    }

    @Test
    fun closeActiveDatabaseCompletesUnderNonCancellableWhenCancelledMidCloseWhileOpenWaits() = runTest {
        val holder = ActiveDatabaseHolder()
        val closeStarted = CompletableDeferred<Unit>()
        val closeGate = CompletableDeferred<Unit>()
        val events = Collections.synchronizedList(mutableListOf<String>())

        try {
            val slowCloseDelegate = object : DatabaseProvider by FakeDatabaseProvider("Cardio.db") {
                override suspend fun closeDatabase() {
                    events += "close:await"
                    closeStarted.complete(Unit)
                    closeGate.await()
                    events += "close:done"
                }
            }
            holder.setDatabase("Cardio.db", slowCloseDelegate)

            val nextDb = FakeManagedDatabase(
                delegate = FakeDatabaseProvider("Renal.db"),
                onInit = { events += "open:Renal.db" },
            )
            val lifecycleRepository = DatabaseLifecycleRepositoryImpl(
                activeDatabaseHolder = holder,
                userDataStore = FakeUserDataManager(),
                fileSystemClient = DefaultFileSystemClient(),
                databaseManagerFactory = { _, _ -> nextDb },
            )

            val closeJob = launch { lifecycleRepository.closeActiveDatabase() }
            closeStarted.await()

            val openJob = async { lifecycleRepository.openDatabase("Renal.db") }
            runCurrent()

            // Cancel the caller of closeActiveDatabase() mid-close.
            closeJob.cancel()
            runCurrent()

            // NonCancellable keeps close alive until closeGate completes, and open still waits.
            assertEquals(listOf("close:await"), events.toList())
            assertNull(holder.activeDatabase.value)

            closeGate.complete(Unit)
            closeJob.join()
            openJob.await()

            assertEquals(listOf("close:await", "close:done", "open:Renal.db"), events.toList())
            assertEquals("Renal", holder.activeDatabase.value?.name)
        } finally {
            closeStarted.complete(Unit)
            closeGate.complete(Unit)
        }
    }
}
