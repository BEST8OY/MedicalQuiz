package com.medqb.app.shared.data

import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.platform.FileSystemClient
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeUserDataManager
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class DatabaseLifecycleRepositoryImplTest {

    private class FakeManagedDb(
        private val canonicalDbName: String,
        delegate: FakeDatabaseProvider,
        private val events: MutableList<String>,
        private val failInitWith: Throwable? = null,
    ) : ManagedDatabaseProvider, DatabaseProvider by delegate {
        var initCount = 0
        var closeCount = 0

        override suspend fun init() {
            initCount++
            events += "init:$canonicalDbName"
            failInitWith?.let { throw it }
        }

        override suspend fun closeDatabase() {
            closeCount++
            events += "close"
        }
    }

    private fun fakeFs(): FileSystemClient = object : FileSystemClient {
        override fun exists(path: String): Boolean = false
        override fun getMediaFile(fileName: String): String? = null
        override fun readText(path: String): String? = null
        override fun writeText(path: String, content: String) = Unit
        override fun copyFile(source: String, destination: String): Boolean = false
        override fun delete(path: String): Boolean = false
        override fun getDatabasePath(dbName: String): String = "/virtual/databases/$dbName"
        override fun listDatabases(): List<String> = emptyList()
        override fun isSafePath(parentDir: String, childPath: String): Boolean = false
    }

    @Test
    fun openDatabaseShortCircuitsSameNameSwitchesCleanlyAndHandlesFailure() = runTest {
        val holder = ActiveDatabaseHolder(closeContext = StandardTestDispatcher(testScheduler))
        var userDataInitCount = 0
        val userDataStore = object : FakeUserDataManager() {
            override suspend fun init() {
                userDataInitCount++
                super.init()
            }
        }
        val events = mutableListOf<String>()
        val created = mutableListOf<Pair<String, FakeManagedDb>>()
        var nextInitError: Throwable? = null

        val repository = DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = holder,
            userDataStore = userDataStore,
            fileSystemClient = fakeFs(),
            databaseManagerFactory = { dbPath, canonicalDbName ->
                events += "factory:$canonicalDbName@$dbPath"
                FakeManagedDb(
                    canonicalDbName = canonicalDbName,
                    delegate = FakeDatabaseProvider(canonicalDbName),
                    events = events,
                    failInitWith = nextInitError,
                ).also { created += canonicalDbName to it }
            },
        )

        repository.initializeUserData()
        assertEquals(1, userDataInitCount)

        // First open
        repository.openDatabase("Cardio.db")
        assertEquals(1, created.size)
        assertEquals("Cardio", holder.activeDatabase.value?.name)
        assertEquals(listOf("factory:Cardio@/virtual/databases/Cardio.db", "init:Cardio"), events)

        // Canonical short-circuit avoids closing or recreating factory
        repository.openDatabase("Cardio")
        assertEquals(1, created.size)
        assertEquals(0, created[0].second.closeCount)

        // Switching DB closes active DB before creating & initializing next DB
        events.clear()
        repository.openDatabase("Renal.db")
        assertEquals(2, created.size)
        assertEquals(1, created[0].second.closeCount)
        assertEquals("Renal", holder.activeDatabase.value?.name)
        assertEquals(listOf("close", "factory:Renal@/virtual/databases/Renal.db", "init:Renal"), events)

        // Failed init closes aborted manager, preserves holder closed state, and rethrows
        events.clear()
        nextInitError = IllegalStateException("corrupt header")
        assertFailsWith<IllegalStateException> {
            repository.openDatabase("Broken.db")
        }
        assertEquals(3, created.size)
        assertEquals(1, created[2].second.closeCount)
        assertNull(holder.activeDatabase.value)

        repository.reportOpenFailure("Broken.db", IllegalStateException("corrupt header"))
        assertEquals("Broken", holder.openFailure.value?.dbName)
        assertEquals("corrupt header", holder.openFailure.value?.message)

        repository.closeActiveDatabase()
        assertNull(holder.activeDatabase.value)
        assertNull(holder.openFailure.value)
    }
}
