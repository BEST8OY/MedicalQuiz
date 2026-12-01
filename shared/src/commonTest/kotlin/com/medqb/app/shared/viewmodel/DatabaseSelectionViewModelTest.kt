package com.medqb.app.shared.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DatabaseSelectionViewModelTest {

    private val scheduler = TestCoroutineScheduler()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher(scheduler))
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initializationLoadsAvailableDatabasesSuccessfully() = runTest(StandardTestDispatcher(scheduler)) {
        val gateway = FakeDatabaseCatalogGateway(
            availableDatabasesResult = listOf("USMLE_Step1.db", "USMLE_Step2.db")
        )
        val viewModel = DatabaseSelectionViewModel(gateway)

        assertTrue(viewModel.isLoading.value)
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertNull(viewModel.errorMessage.value)
        assertEquals(listOf("USMLE_Step1.db", "USMLE_Step2.db"), viewModel.availableDatabases.value)
        assertEquals(1, gateway.initializedCount)
    }

    @Test
    fun initializationFailureSetsErrorMessage() = runTest(StandardTestDispatcher(scheduler)) {
        val gateway = FakeDatabaseCatalogGateway(shouldFail = true)
        val viewModel = DatabaseSelectionViewModel(gateway)

        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertTrue(viewModel.availableDatabases.value.isEmpty())
        assertNotNull(viewModel.errorMessage.value)
        assertTrue(viewModel.errorMessage.value!!.contains("Failed to scan databases"))
    }

    @Test
    fun refreshDatabasesUpdatesDatabaseList() = runTest(StandardTestDispatcher(scheduler)) {
        val gateway = FakeDatabaseCatalogGateway(
            availableDatabasesResult = listOf("Initial.db")
        )
        val viewModel = DatabaseSelectionViewModel(gateway)
        advanceUntilIdle()
        assertEquals(listOf("Initial.db"), viewModel.availableDatabases.value)

        // Prepare new list and trigger refresh
        gateway.availableDatabasesResult = listOf("Initial.db", "AddedLater.db")
        viewModel.refreshDatabases()
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertEquals(listOf("Initial.db", "AddedLater.db"), viewModel.availableDatabases.value)
        assertEquals(1, gateway.refreshCount)
    }

    @Test
    fun refreshFailurePreservesPreviousStateAndSetsError() = runTest(StandardTestDispatcher(scheduler)) {
        val gateway = FakeDatabaseCatalogGateway(
            availableDatabasesResult = listOf("Initial.db")
        )
        val viewModel = DatabaseSelectionViewModel(gateway)
        advanceUntilIdle()

        gateway.shouldFail = true
        viewModel.refreshDatabases()
        advanceUntilIdle()

        assertFalse(viewModel.isLoading.value)
        assertNotNull(viewModel.errorMessage.value)
        assertTrue(viewModel.errorMessage.value!!.contains("Failed to refresh"))
    }
}
