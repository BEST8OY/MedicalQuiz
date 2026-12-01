package com.medqb.app.shared.orchestration

import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.DatabaseLifecycleRepositoryImpl
import com.medqb.app.shared.data.ManagedDatabaseProvider
import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.viewmodel.FakeDatabaseLifecycleRepository
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import com.medqb.app.shared.viewmodel.FakeUserDataManager
import java.util.Collections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class AppStartupCoordinatorTest {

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
    fun closeActiveDatabaseAndHandleDatabaseSelectionAreStrictlySerialized() = runTest {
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
            val lifecycleRepository = object : DatabaseLifecycleRepositoryImpl(
                activeDatabaseHolder = holder,
                userDataManager = FakeUserDataManager(),
            ) {
                override fun createDatabaseManager(dbPath: String, canonicalDbName: String): ManagedDatabaseProvider {
                    return nextDb
                }
            }
            val coordinator = AppStartupCoordinator(
                localContentRepository = FakeLocalContentRepository(),
                databaseLifecycleRepository = lifecycleRepository,
            )

            val closeJob = async { coordinator.closeActiveDatabase() }
            closeStarted.await()
            assertEquals(listOf("close:await"), events.toList())

            val openJob = async { coordinator.handleDatabaseSelection("Renal.db") }
            runCurrent()
            // Open must wait until close completes before initializing Renal.db.
            assertEquals(listOf("close:await"), events.toList())

            closeGate.complete(Unit)
            closeJob.await()
            val decision = openJob.await()

            assertEquals("Renal.db", decision?.initializedDatabase)
            assertEquals(listOf("close:await", "close:done", "open:Renal.db"), events.toList())
            assertEquals("Renal", holder.activeDatabase.value?.name)
        } finally {
            closeStarted.complete(Unit)
            closeGate.complete(Unit)
        }
    }

    @Test
    fun cancellingHandleDatabaseSelectionMidInitClosesDatabaseWithoutLeaking() = runTest {
        val holder = ActiveDatabaseHolder()
        val initGate = CompletableDeferred<Unit>()
        lateinit var createdDb: FakeManagedDatabase

        try {
            val lifecycleRepository = object : DatabaseLifecycleRepositoryImpl(
                activeDatabaseHolder = holder,
                userDataManager = FakeUserDataManager(),
            ) {
                override fun createDatabaseManager(dbPath: String, canonicalDbName: String): ManagedDatabaseProvider {
                    return FakeManagedDatabase(
                        delegate = FakeDatabaseProvider(canonicalDbName),
                        onInit = { initGate.await() },
                    ).also { createdDb = it }
                }
            }
            val coordinator = AppStartupCoordinator(
                localContentRepository = FakeLocalContentRepository(),
                databaseLifecycleRepository = lifecycleRepository,
            )

            val openJob = async { coordinator.handleDatabaseSelection("Cardio.db") }
            runCurrent()
            assertTrue(createdDb.initStarted)

            openJob.cancelAndJoin()

            assertEquals(1, createdDb.closeCount, "Aborted DB open must close its SQLite connection under NonCancellable")
            assertNull(holder.activeDatabase.value, "Cancelled DB open must not publish into ActiveDatabaseHolder")
        } finally {
            initGate.complete(Unit)
        }
    }

    @Test
    fun initializeAppAndRefreshDatabasesInitializeUserDataAndListDatabases() = runTest {
        val localContent = FakeLocalContentRepository(databases = listOf("Step1.db", "Step2.db"))
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val coordinator = AppStartupCoordinator(localContent, lifecycleRepo)

        val initialized = coordinator.initializeApp()
        assertEquals(listOf("Step1.db", "Step2.db"), initialized)
        assertEquals(1, lifecycleRepo.initializeCount)

        localContent.databases = listOf("Step1.db", "Step2.db", "Step3.db")
        val refreshed = coordinator.refreshDatabases()
        assertEquals(listOf("Step1.db", "Step2.db", "Step3.db"), refreshed)
        assertEquals(2, lifecycleRepo.initializeCount)
    }

    @Test
    fun handleDatabaseSelectionReportsFailureOnExceptionAndRethrowsCancellation() = runTest {
        val lifecycleRepo = FakeDatabaseLifecycleRepository().apply {
            openError = IllegalStateException("Corrupt DB")
        }
        val coordinator = AppStartupCoordinator(FakeLocalContentRepository(), lifecycleRepo)

        val decision = coordinator.handleDatabaseSelection("Broken.db")
        assertNull(decision)
        assertEquals(1, lifecycleRepo.reportedFailures.size)
        assertEquals("Broken.db", lifecycleRepo.reportedFailures.single().first)

        lifecycleRepo.reportedFailures.clear()
        lifecycleRepo.openError = CancellationException("cancelled")
        assertFailsWith<CancellationException> {
            coordinator.handleDatabaseSelection("Cancelled.db")
        }
        assertTrue(lifecycleRepo.reportedFailures.isEmpty())
    }

    @Test
    fun openDatabaseSkipsReopenWhenMatchingDbAlreadyActiveAndClosesPreviousOnSwitch() = runTest {
        val holder = ActiveDatabaseHolder()
        val createdDbs = mutableListOf<FakeManagedDatabase>()
        val lifecycleRepository = object : DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = holder,
            userDataManager = FakeUserDataManager(),
        ) {
            override fun createDatabaseManager(dbPath: String, canonicalDbName: String): ManagedDatabaseProvider {
                return FakeManagedDatabase(
                    delegate = FakeDatabaseProvider(canonicalDbName),
                ).also { createdDbs += it }
            }
        }

        lifecycleRepository.openDatabase("Cardio.db")
        assertEquals(1, createdDbs.size)
        assertEquals("Cardio", holder.activeDatabase.value?.name)

        // Same database (canonical match) is a no-op
        lifecycleRepository.openDatabase("Cardio")
        assertEquals(1, createdDbs.size)
        assertEquals(0, createdDbs[0].closeCount)

        // Different database closes previous before opening new
        lifecycleRepository.openDatabase("Renal.db")
        assertEquals(2, createdDbs.size)
        assertEquals(1, createdDbs[0].closeCount)
        assertEquals("Renal", holder.activeDatabase.value?.name)
    }
}
