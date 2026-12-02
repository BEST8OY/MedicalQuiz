package com.medqb.app.shared.data

import com.medqb.app.shared.viewmodel.FakeDatabaseLifecycleRepository
import com.medqb.app.shared.viewmodel.FakeLocalContentRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class DatabaseCatalogGatewayImplTest {

    @Test
    fun initializeAppAndRefreshDatabasesInitializeUserDataAndListDatabases() = runTest {
        val localContent = FakeLocalContentRepository(databases = listOf("Step1.db", "Step2.db"))
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val gateway = DatabaseCatalogGatewayImpl(localContent, lifecycleRepo)

        val initialized = gateway.initializeApp()
        assertEquals(listOf("Step1.db", "Step2.db"), initialized)
        assertEquals(1, lifecycleRepo.initializeCount)

        localContent.databases = listOf("Step1.db", "Step2.db", "Step3.db")
        val refreshed = gateway.refreshDatabases()
        assertEquals(listOf("Step1.db", "Step2.db", "Step3.db"), refreshed)
        assertEquals(2, lifecycleRepo.initializeCount)
    }
}
