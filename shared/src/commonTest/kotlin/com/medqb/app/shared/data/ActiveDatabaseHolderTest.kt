package com.medqb.app.shared.data

import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class ActiveDatabaseHolderTest {

    private class TrackingProvider(
        private val delegate: FakeDatabaseProvider,
        private val onClose: () -> Unit = {},
    ) : DatabaseProvider by delegate {
        var closeCount = 0

        override suspend fun closeDatabase() {
            closeCount++
            onClose()
        }
    }

    @Test
    fun setDatabasePublishesProviderBeforeInfoIncrementsInstanceIdAndClosesOld() = runTest {
        val holder = ActiveDatabaseHolder(closeContext = StandardTestDispatcher(testScheduler))
        val observedSnapshots = mutableListOf<Pair<ActiveDatabaseInfo?, ActiveDatabase?>>()

        val collectorJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            holder.activeDatabaseInfo.collect { info ->
                observedSnapshots += info to holder.activeDatabase.value
            }
        }

        try {
            val providerA = TrackingProvider(FakeDatabaseProvider("Cardio.db"))
            holder.setDatabase("Cardio.db", providerA)

            assertEquals(1L, holder.activeDatabaseInfo.value?.instanceId)
            assertEquals("Cardio", holder.activeDatabaseInfo.value?.name)
            assertSame(providerA, holder.activeDatabase.value?.provider)

            val lastSnapshotA = observedSnapshots.last()
            assertEquals("Cardio", lastSnapshotA.first?.name)
            assertSame(providerA, lastSnapshotA.second?.provider)
            assertEquals(0, providerA.closeCount)

            // Re-setting same instance must NOT close it, and still increments instanceId.
            holder.setDatabase("Cardio.db", providerA)
            assertEquals(2L, holder.activeDatabaseInfo.value?.instanceId)
            assertEquals(0, providerA.closeCount)

            // Switching to a new provider closes old provider.
            val providerB = TrackingProvider(FakeDatabaseProvider("Renal.db"))
            holder.setDatabase("Renal.db", providerB)
            assertEquals(3L, holder.activeDatabaseInfo.value?.instanceId)
            assertEquals("Renal", holder.activeDatabaseInfo.value?.name)
            assertSame(providerB, holder.activeDatabase.value?.provider)
            assertEquals(1, providerA.closeCount)
            assertEquals(0, providerB.closeCount)
        } finally {
            collectorJob.cancel()
        }
    }

    @Test
    fun closeDatabaseClearsStateSwallowsProviderErrorsAndReportOpenFailureHandlesBlank() = runTest {
        val holder = ActiveDatabaseHolder(closeContext = StandardTestDispatcher(testScheduler))
        val failingCloseProvider = TrackingProvider(FakeDatabaseProvider("Bank.db")) {
            throw IllegalStateException("close failure")
        }

        holder.reportOpenFailure("Bank.db", IllegalStateException("corrupt"))
        assertEquals("Bank", holder.openFailure.value?.dbName)
        assertEquals("corrupt", holder.openFailure.value?.message)

        holder.clearOpenFailure()
        assertNull(holder.openFailure.value)

        holder.reportOpenFailure("Bank.db", RuntimeException("   "))
        assertEquals("Failed to open database", holder.openFailure.value?.message)

        // Setting database clears any open failure
        holder.setDatabase("Bank.db", failingCloseProvider)
        assertNull(holder.openFailure.value)

        // Close clears both flows and catches provider exceptions
        holder.closeDatabase()
        assertEquals(1, failingCloseProvider.closeCount)
        assertNull(holder.activeDatabase.value)
        assertNull(holder.activeDatabaseInfo.value)
        assertNull(holder.openFailure.value)
        assertNotNull(failingCloseProvider)
        withContext(NonCancellable) { holder.closeDatabase() }
    }
}
