package com.medqb.app.shared.ui.entry

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.medqb.app.shared.data.ActiveDatabaseHolder
import com.medqb.app.shared.data.DatabaseLifecycleRepositoryImpl
import com.medqb.app.shared.data.FilterStateHolder
import com.medqb.app.shared.data.ManagedDatabaseProvider
import com.medqb.app.shared.data.database.DatabaseProvider
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionStatus
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.StatusScope
import com.medqb.app.shared.navigation.AppNavigator
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.platform.DefaultFileSystemClient
import com.medqb.app.shared.viewmodel.FakeDatabaseLifecycleRepository
import com.medqb.app.shared.viewmodel.FakeDatabaseProvider
import com.medqb.app.shared.viewmodel.FakeUserDataManager
import java.util.Collections
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred

@OptIn(ExperimentalTestApi::class)
class AppWorkflowLifecycleUiTest {

    @Test
    fun selectingDatabaseResetsFiltersRunsInitOnceAndStaysOpenUntilPopSettles() = runComposeUiTest {
        val lifecycleRepository = FakeDatabaseLifecycleRepository()
        val filterStateHolder = FilterStateHolder().apply {
            updateSubjectIds(setOf(1L, 2L))
            updateSystemIds(setOf(3L))
        }
        val backStack = mutableStateListOf<NavKey>(MedQBRoutes.DatabaseSelection)
        val navigator = AppNavigator(backStack)
        lateinit var workflow: AppWorkflowHandle

        setContent {
            workflow = rememberAppWorkflow(
                databaseLifecycleRepository = lifecycleRepository,
                filterStateRepository = filterStateHolder,
            )

            NavDisplay(
                backStack = backStack,
                onBack = { navigator.navigateBack() },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                entryProvider = entryProvider {
                    entry<MedQBRoutes.DatabaseSelection> {
                        val currentWorkflow by rememberUpdatedState(workflow)
                        LifecycleResumeEffect(Unit) {
                            currentWorkflow.onDatabaseSelectionRequested()
                            onPauseOrDispose { }
                        }
                        Box(modifier = Modifier.fillMaxSize())
                    }
                    entry<MedQBRoutes.Filter> {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                },
            )
        }

        waitForIdle()
        assertNull(workflow.selectedDatabase.value)
        assertEquals(0, lifecycleRepository.openCount)
        assertEquals(1, lifecycleRepository.closeCount)

        // Select a database and navigate to Filter; filterStateHolder must be reset.
        runOnUiThread {
            workflow.onDatabaseSelected("Cardio.db")
            navigator.navigateTo(MedQBRoutes.Filter)
        }
        waitForIdle()

        assertEquals("Cardio.db", workflow.selectedDatabase.value)
        assertEquals(1, lifecycleRepository.openCount)
        assertEquals("Cardio.db", lifecycleRepository.lastOpenedDb)
        assertEquals(1, lifecycleRepository.closeCount)
        assertTrue(filterStateHolder.filter.value.selectedSubjectIds.isEmpty())
        assertTrue(filterStateHolder.filter.value.selectedSystemIds.isEmpty())

        // Start popping back to DatabaseSelection: mid-transition, DatabaseSelection is not yet RESUMED,
        // so the DB selection must remain active until the pop settles.
        mainClock.autoAdvance = false
        runOnUiThread {
            navigator.navigateBack()
        }
        mainClock.advanceTimeByFrame()
        waitForIdle()
        assertEquals("Cardio.db", workflow.selectedDatabase.value)
        assertEquals(1, lifecycleRepository.closeCount)

        // Advance until the pop animation settles and DatabaseSelection becomes RESUMED.
        repeat(40) {
            mainClock.advanceTimeByFrame()
            waitForIdle()
        }

        assertNull(workflow.selectedDatabase.value)
        assertEquals(1, lifecycleRepository.openCount)
        assertEquals(2, lifecycleRepository.closeCount)
    }

    @Test
    fun quickReselectAfterPopSerializesSlowCloseBeforeOpeningNextDatabase() = runComposeUiTest {
        val holder = ActiveDatabaseHolder()
        val closeGate = CompletableDeferred<Unit>()
        val events = Collections.synchronizedList(mutableListOf<String>())

        val lifecycleRepository = DatabaseLifecycleRepositoryImpl(
            activeDatabaseHolder = holder,
            userDataStore = FakeUserDataManager(),
            fileSystemClient = DefaultFileSystemClient(),
            databaseManagerFactory = { _, canonicalDbName ->
                val delegate = FakeDatabaseProvider(canonicalDbName)
                object : ManagedDatabaseProvider, DatabaseProvider by delegate {
                    override suspend fun init() {
                        events += "init:$canonicalDbName"
                    }

                    override suspend fun closeDatabase() {
                        events += "close:start:$canonicalDbName"
                        if (canonicalDbName == "Cardio") {
                            closeGate.await()
                        }
                        events += "close:done:$canonicalDbName"
                    }
                }
            },
        )

        val filterStateHolder = FilterStateHolder()
        val backStack = mutableStateListOf<NavKey>(MedQBRoutes.DatabaseSelection)
        val navigator = AppNavigator(backStack)
        lateinit var workflow: AppWorkflowHandle

        try {
            setContent {
                workflow = rememberAppWorkflow(
                    databaseLifecycleRepository = lifecycleRepository,
                    filterStateRepository = filterStateHolder,
                )
                NavDisplay(
                    backStack = backStack,
                    onBack = { navigator.navigateBack() },
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                    entryProvider = entryProvider {
                        entry<MedQBRoutes.DatabaseSelection> {
                            val currentWorkflow by rememberUpdatedState(workflow)
                            LifecycleResumeEffect(Unit) {
                                currentWorkflow.onDatabaseSelectionRequested()
                                onPauseOrDispose { }
                            }
                            Box(modifier = Modifier.fillMaxSize())
                        }
                        entry<MedQBRoutes.Filter> {
                            Box(modifier = Modifier.fillMaxSize())
                        }
                    },
                )
            }

            waitForIdle()
            runOnUiThread {
                workflow.onDatabaseSelected("Cardio.db")
                navigator.navigateTo(MedQBRoutes.Filter)
            }
            waitForIdle()
            assertEquals("Cardio", holder.activeDatabase.value?.name)

            // Pop back to DatabaseSelection, triggering slow async close of Cardio.db.
            mainClock.autoAdvance = false
            runOnUiThread { navigator.navigateBack() }
            waitUntil(timeoutMillis = 5_000) {
                mainClock.advanceTimeByFrame()
                "close:start:Cardio" in events
            }

            // Immediately select Renal.db while Cardio.db close is still awaiting closeGate.
            runOnUiThread {
                workflow.onDatabaseSelected("Renal.db")
                navigator.navigateTo(MedQBRoutes.Filter)
            }
            repeat(5) { mainClock.advanceTimeByFrame() }

            // Renal must NOT have initialized while Cardio is still closing.
            assertEquals(false, "init:Renal" in events, "Renal must wait for Cardio close to complete, events=$events")

            // Complete the pending close and settle.
            closeGate.complete(Unit)
            mainClock.autoAdvance = true
            waitForIdle()

            val renalIdx = events.indexOf("init:Renal")
            val closeDoneIdx = events.indexOf("close:done:Cardio")
            assertNotNull(holder.activeDatabase.value)
            assertEquals("Renal", holder.activeDatabase.value?.name)
            assertEquals(true, closeDoneIdx in 0 until renalIdx, "Expected Cardio close to finish before Renal init, events=$events")
        } finally {
            closeGate.complete(Unit)
        }
    }

    @Test
    fun recomposingWorkflowHandleDuringNavigationDoesNotClearSelectedDatabase() = runComposeUiTest {
        val lifecycleRepository = FakeDatabaseLifecycleRepository()
        val filterStateHolder = FilterStateHolder()
        val backStack = mutableStateListOf<NavKey>(MedQBRoutes.DatabaseSelection)
        val navigator = AppNavigator(backStack)
        var recompositionEpoch by mutableIntStateOf(0)
        lateinit var workflow: AppWorkflowHandle

        setContent {
            @Suppress("UNUSED_EXPRESSION")
            recompositionEpoch
            workflow = rememberAppWorkflow(
                databaseLifecycleRepository = lifecycleRepository,
                filterStateRepository = filterStateHolder,
            )

            NavDisplay(
                backStack = backStack,
                onBack = { navigator.navigateBack() },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                popTransitionSpec = { fadeIn() togetherWith fadeOut() },
                entryProvider = entryProvider {
                    entry<MedQBRoutes.DatabaseSelection> {
                        val currentWorkflow by rememberUpdatedState(workflow)
                        LifecycleResumeEffect(Unit) {
                            currentWorkflow.onDatabaseSelectionRequested()
                            onPauseOrDispose { }
                        }
                        Box(modifier = Modifier.fillMaxSize())
                    }
                    entry<MedQBRoutes.Filter> {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                },
            )
        }

        waitForIdle()
        assertNull(workflow.selectedDatabase.value)

        runOnUiThread {
            workflow.onDatabaseSelected("Cardio.db")
            recompositionEpoch++
            navigator.navigateTo(MedQBRoutes.Filter)
        }
        waitForIdle()

        assertEquals("Cardio.db", workflow.selectedDatabase.value)
        assertEquals(1, lifecycleRepository.openCount)
        assertEquals("Cardio.db", lifecycleRepository.lastOpenedDb)
    }

    @Test
    fun historyLaunchPreparedPreservesSyncedFiltersAndOpensMatchingDatabase() = runComposeUiTest {
        val lifecycleRepository = FakeDatabaseLifecycleRepository()
        val filterStateHolder = FilterStateHolder()
        lateinit var workflow: AppWorkflowHandle

        setContent {
            workflow = rememberAppWorkflow(
                databaseLifecycleRepository = lifecycleRepository,
                filterStateRepository = filterStateHolder,
            )
        }

        waitForIdle()

        val expectedStatus = StatusFilter(setOf(QuestionStatus.ANSWERED_INCORRECTLY), StatusScope.LATEST_ATTEMPT)
        val expectedDifficulties = setOf(DifficultyTier.EASY, DifficultyTier.DIFFICULT)

        runOnUiThread {
            workflow.onFilterSubjectsSync(
                setOf(10L, 11L),
                setOf(12L),
                setOf(20L),
                setOf(21L, 22L),
                expectedStatus,
                expectedDifficulties,
            )
            workflow.onHistoryLaunchPrepared("HistoryBank.db")
        }
        waitForIdle()

        assertEquals("HistoryBank.db", workflow.selectedDatabase.value)
        assertEquals(1, lifecycleRepository.openCount)
        assertEquals("HistoryBank.db", lifecycleRepository.lastOpenedDb)

        val filter = filterStateHolder.filter.value
        assertEquals(setOf(10L, 11L), filter.selectedSubjectIds)
        assertEquals(setOf(12L), filter.excludedSubjectIds)
        assertEquals(setOf(20L), filter.selectedSystemIds)
        assertEquals(setOf(21L, 22L), filter.excludedSystemIds)
        assertEquals(expectedStatus, filter.statusFilter)
        assertEquals(expectedDifficulties, filter.selectedDifficultyTiers)
    }
}
