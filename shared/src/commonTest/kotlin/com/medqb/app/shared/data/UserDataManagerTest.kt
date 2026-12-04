package com.medqb.app.shared.data

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.medqb.app.shared.data.local.UserDatabase
import com.medqb.app.shared.data.local.UserDatabaseConstructor
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class UserDataManagerTest {

    private fun buildInMemoryDb(): UserDatabase =
        Room.inMemoryDatabaseBuilder<UserDatabase> { UserDatabaseConstructor.initialize() }
            .setDriver(BundledSQLiteDriver())
            .build()

    @Test
    fun callerCancellationMidReinitializeStillOpensDatabaseAndClearsInFlightState() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val buildCalls = AtomicInteger(0)
        val reinitBuildStarted = CompletableDeferred<Unit>()
        val releaseSecondBuild = CompletableDeferred<Unit>()

        val manager = UserDataManager(
            applicationScope = backgroundScope,
            ioDispatcher = testDispatcher,
            databaseFactory = {
                val call = buildCalls.incrementAndGet()
                if (call == 2) {
                    reinitBuildStarted.complete(Unit)
                    releaseSecondBuild.await()
                }
                buildInMemoryDb()
            },
        )

        try {
            manager.init()
            assertEquals(1, buildCalls.get())

            val reinitJob = launch { manager.reinitialize() }
            runCurrent()
            reinitBuildStarted.await()
            assertTrue(manager.isReinitializingOrClosed())

            // Simulate Activity recreation cancelling the caller while reinitialize is in flight.
            reinitJob.cancel()
            runCurrent()
            assertTrue(manager.isReinitializingOrClosed())

            val awaiter = async { manager.awaitOpen() }
            runCurrent()
            releaseSecondBuild.complete(Unit)
            awaiter.await()

            assertFalse(manager.isReinitializingOrClosed())
            assertTrue(manager.dbState.value is UserDataStore.DbState.Open)
            assertEquals(2, buildCalls.get())
        } finally {
            releaseSecondBuild.complete(Unit)
            manager.close()
        }
    }

    @Test
    fun concurrentReinitializeCallsSerializeWithoutDroppingActiveTracking() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val buildCalls = AtomicInteger(0)
        val firstBuildStarted = CompletableDeferred<Unit>()
        val releaseFirstBuild = CompletableDeferred<Unit>()

        val manager = UserDataManager(
            applicationScope = backgroundScope,
            ioDispatcher = testDispatcher,
            databaseFactory = {
                val call = buildCalls.incrementAndGet()
                if (call == 1) {
                    firstBuildStarted.complete(Unit)
                    releaseFirstBuild.await()
                }
                buildInMemoryDb()
            },
        )

        try {
            val first = async { manager.reinitialize() }
            runCurrent()
            firstBuildStarted.await()

            val second = async { manager.reinitialize() }
            runCurrent()
            releaseFirstBuild.complete(Unit)

            first.await()
            second.await()

            assertFalse(manager.isReinitializingOrClosed())
            assertTrue(manager.dbState.value is UserDataStore.DbState.Open)
            assertEquals(2, buildCalls.get())
        } finally {
            releaseFirstBuild.complete(Unit)
            manager.close()
        }
    }

    @Test
    fun cancellingCallerWhileReinitializeWaitsDoesNotPreventCompletion() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val buildCalls = AtomicInteger(0)

        val manager = UserDataManager(
            applicationScope = backgroundScope,
            ioDispatcher = testDispatcher,
            databaseFactory = {
                buildCalls.incrementAndGet()
                started.complete(Unit)
                release.await()
                buildInMemoryDb()
            },
        )

        try {
            val job = launch {
                manager.reinitialize()
                gate.complete(Unit)
            }
            runCurrent()
            started.await()
            job.cancelAndJoin()
            assertFalse(gate.isCompleted)

            release.complete(Unit)
            manager.awaitOpen()

            assertFalse(manager.isReinitializingOrClosed())
            assertTrue(manager.dbState.value is UserDataStore.DbState.Open)
            assertEquals(1, buildCalls.get())
        } finally {
            release.complete(Unit)
            manager.close()
        }
    }

    @Test
    fun cancellingApplicationScopeWhileAwaitingPreviousReinitPropagatesCancellationAndDoesNotReopen() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        val appScope = CoroutineScope(SupervisorJob() + testDispatcher)
        val firstStarted = CompletableDeferred<Unit>()
        val releaseFirst = CompletableDeferred<Unit>()
        val buildCalls = AtomicInteger(0)

        val manager = UserDataManager(
            applicationScope = appScope,
            ioDispatcher = testDispatcher,
            databaseFactory = {
                val call = buildCalls.incrementAndGet()
                if (call == 1) {
                    firstStarted.complete(Unit)
                    releaseFirst.await()
                }
                buildInMemoryDb()
            },
        )

        try {
            val first = async { manager.reinitialize() }
            runCurrent()
            firstStarted.await()

            val second = async { manager.reinitialize() }
            runCurrent()

            // Cancelling applicationScope while second awaits first must propagate CancellationException
            // without running openDatabaseLocked() a second time.
            appScope.cancel()
            releaseFirst.complete(Unit)

            assertFailsWith<CancellationException> { second.await() }
            try {
                first.await()
            } catch (_: CancellationException) {
            }

            assertEquals(1, buildCalls.get())
            assertTrue(manager.dbState.value is UserDataStore.DbState.Closed)
        } finally {
            appScope.cancel()
            releaseFirst.complete(Unit)
            manager.close()
        }
    }
}
