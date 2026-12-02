package com.medqb.app.shared.ui.entry

import com.medqb.app.shared.viewmodel.FakeDatabaseLifecycleRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest

class OpenDatabaseSafelyTest {

    @Test
    fun openDatabaseSafelyReturnsTrueAndOpensDatabaseOnSuccess() = runTest {
        val lifecycleRepo = FakeDatabaseLifecycleRepository()

        assertTrue(openDatabaseSafely(lifecycleRepo, "Cardio.db"))
        assertEquals(listOf("Cardio.db"), lifecycleRepo.openedDatabases)
        assertTrue(lifecycleRepo.reportedFailures.isEmpty())
    }

    @Test
    fun openDatabaseSafelyReportsFailureAndReturnsFalseOnException() = runTest {
        val lifecycleRepo = FakeDatabaseLifecycleRepository().apply {
            openError = IllegalStateException("Corrupt DB")
        }

        assertFalse(openDatabaseSafely(lifecycleRepo, "Broken.db"))
        assertEquals(1, lifecycleRepo.reportedFailures.size)
        assertEquals("Broken.db", lifecycleRepo.reportedFailures.single().first)
    }

    @Test
    fun openDatabaseSafelyRethrowsCancellationWithoutReportingFailure() = runTest {
        val lifecycleRepo = FakeDatabaseLifecycleRepository().apply {
            openError = CancellationException("cancelled")
        }

        assertFailsWith<CancellationException> {
            openDatabaseSafely(lifecycleRepo, "Cancelled.db")
        }
        assertTrue(lifecycleRepo.reportedFailures.isEmpty())
    }
}
