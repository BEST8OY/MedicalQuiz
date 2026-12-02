package com.medqb.app.shared.viewmodel.filter

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.domain.filter.ApplyFiltersUseCase
import com.medqb.app.shared.domain.filter.NormalizeSystemSelectionUseCase
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.System
import com.medqb.app.shared.viewmodel.FakeActiveDatabaseState
import com.medqb.app.shared.viewmodel.FakeQuestionBankRepository
import com.medqb.app.shared.viewmodel.state.FilterPane
import com.medqb.app.shared.viewmodel.state.FilterUiState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FilterSelectionControllerTest {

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
    fun restoresPaneAndFiltersSynchronouslyAndSeedsDifficultyWhenMatchingDbOpen() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bank-saved", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bank-saved").apply {
            difficultyAvailableOverride = true
        }
        val filterRepo = FilterStateHolder()
        val handle = SavedStateHandle(
            mapOf(
                FilterSelectionController.KEY_DATABASE_NAME to "bank-saved",
                FilterSelectionController.KEY_ACTIVE_PANE to FilterPane.History.name,
                FilterSelectionController.KEY_SELECTED_SUBJECT_IDS to listOf(5L),
                FilterSelectionController.KEY_SELECTED_DIFFICULTY_TIERS to listOf("EASY"),
            ),
        )
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterSelectionController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            filterStateRepository = filterRepo,
            savedStateHandle = handle,
            applyFiltersUseCase = ApplyFiltersUseCase(bankRepo),
            normalizeSystemSelectionUseCase = NormalizeSystemSelectionUseCase(bankRepo),
            ioDispatcher = dispatcher,
        )

        controller.restoreInitialState()

        assertEquals("bank-saved", state.value.databaseName)
        assertEquals(true, state.value.isDifficultyAvailable)
        assertEquals(FilterPane.History, state.value.activePane)
        assertEquals(setOf(5L), filterRepo.filter.value.selectedSubjectIds)
        assertEquals(setOf(DifficultyTier.EASY), filterRepo.filter.value.selectedDifficultyTiers)
        controllerScope.cancel()
    }

    @Test
    fun applySelectedSubjectsPrunesSystemsAndResetsOnlyOnDbChange() = runTest(StandardTestDispatcher(scheduler)) {
        val dispatcher = StandardTestDispatcher(scheduler)
        val controllerScope = CoroutineScope(dispatcher)
        val activeState = FakeActiveDatabaseState(ActiveDatabaseInfo("bankA", instanceId = 1L))
        val bankRepo = FakeQuestionBankRepository("bankA").apply {
            delegate.seededSystems = listOf(System(id = 10L, name = "Cardio", count = 5))
        }
        val filterRepo = FilterStateHolder().apply {
            setSystems(setOf(10L, 99L), setOf(88L))
        }
        val handle = SavedStateHandle()
        val state = MutableStateFlow(FilterUiState.EMPTY)
        val controller = FilterSelectionController(
            scope = controllerScope,
            state = state,
            activeDatabaseState = activeState,
            filterStateRepository = filterRepo,
            savedStateHandle = handle,
            applyFiltersUseCase = ApplyFiltersUseCase(bankRepo),
            normalizeSystemSelectionUseCase = NormalizeSystemSelectionUseCase(bankRepo),
            ioDispatcher = dispatcher,
        )

        controller.restoreInitialState()
        controller.start()
        advanceUntilIdle()

        controller.applySelectedSubjects(setOf(1L))
        advanceUntilIdle()
        assertEquals(setOf(1L), state.value.selectedSubjectIds)
        assertEquals(setOf(10L), state.value.selectedSystemIds)
        assertEquals(emptySet(), state.value.excludedSystemIds)

        // Switching to bankB resets filters
        activeState.activeDatabaseInfo.value = ActiveDatabaseInfo("bankB", instanceId = 2L)
        advanceUntilIdle()
        assertEquals("bankB", state.value.databaseName)
        assertEquals(emptySet(), state.value.selectedSubjectIds)
        assertEquals(emptySet(), filterRepo.filter.value.selectedSubjectIds)
        controllerScope.cancel()
    }
}
