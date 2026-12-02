package com.medqb.app.shared.viewmodel

import com.medqb.app.shared.domain.repository.LocalContentRepository
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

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
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val localContent = FakeLocalContentRepository(
            databases = listOf("USMLE_Step1.db", "USMLE_Step2.db"),
        )
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, localContent)

        assertTrue(viewModel.uiState.value.isLoading)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(listOf("USMLE_Step1.db", "USMLE_Step2.db"), state.availableDatabases)
        assertEquals(1, lifecycleRepo.initializeCount)
        assertEquals(1, localContent.listDatabasesCount)
    }

    @Test
    fun initializationFailureSetsErrorMessage() = runTest(StandardTestDispatcher(scheduler)) {
        val lifecycleRepo = FakeDatabaseLifecycleRepository().apply {
            initializeError = RuntimeException("Failed to scan databases")
        }
        val localContent = FakeLocalContentRepository()
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, localContent)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.availableDatabases.isEmpty())
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage.contains("Failed to scan databases"))
    }

    @Test
    fun refreshDatabasesUpdatesDatabaseList() = runTest(StandardTestDispatcher(scheduler)) {
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val localContent = FakeLocalContentRepository(
            databases = listOf("Initial.db"),
        )
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, localContent)
        advanceUntilIdle()
        assertEquals(listOf("Initial.db"), viewModel.uiState.value.availableDatabases)

        localContent.databases = listOf("Initial.db", "AddedLater.db")
        viewModel.refreshDatabases()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf("Initial.db", "AddedLater.db"), state.availableDatabases)
        assertEquals(2, lifecycleRepo.initializeCount)
        assertEquals(2, localContent.listDatabasesCount)
    }

    @Test
    fun refreshFailurePreservesPreviousStateAndSetsError() = runTest(StandardTestDispatcher(scheduler)) {
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val localContent = FakeLocalContentRepository(
            databases = listOf("Initial.db"),
        )
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, localContent)
        advanceUntilIdle()

        localContent.listDatabasesError = RuntimeException("Failed to refresh")
        viewModel.refreshDatabases()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(listOf("Initial.db"), state.availableDatabases)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage.contains("Failed to refresh"))
    }

    @Test
    fun refreshCancellingInFlightLoadKeepsIsLoadingTrueUntilNewerRefreshCompletes() = runTest(StandardTestDispatcher(scheduler)) {
        val firstGate = CompletableDeferred<Unit>()
        val secondGate = CompletableDeferred<Unit>()
        var callCount = 0
        val lifecycleRepo = FakeDatabaseLifecycleRepository()
        val localContent = object : LocalContentRepository by FakeLocalContentRepository() {
            override suspend fun listDatabases(): List<String> {
                callCount++
                return if (callCount == 1) {
                    firstGate.await()
                    listOf("Stale.db")
                } else {
                    secondGate.await()
                    listOf("Fresh.db")
                }
            }
        }
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, localContent)

        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals(1, callCount)

        // Cancel in-flight init load with a newer refresh.
        viewModel.refreshDatabases()
        runCurrent()
        assertEquals(2, callCount)
        // Cancelled first load must NOT clear isLoading before the second load finishes.
        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.availableDatabases.isEmpty())

        firstGate.complete(Unit)
        runCurrent()
        assertTrue(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.availableDatabases.isEmpty())

        secondGate.complete(Unit)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(listOf("Fresh.db"), viewModel.uiState.value.availableDatabases)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun exceptionWithNullMessageFallsBackToUnknownError() = runTest(StandardTestDispatcher(scheduler)) {
        val lifecycleRepo = FakeDatabaseLifecycleRepository().apply {
            initializeError = IllegalStateException()
        }
        val viewModel = DatabaseSelectionViewModel(lifecycleRepo, FakeLocalContentRepository())

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Couldn't load QBanks: unknown error", viewModel.uiState.value.errorMessage)
    }
}
