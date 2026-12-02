package com.medqb.app.shared.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException

internal suspend fun openDatabaseSafely(
    databaseLifecycleRepository: DatabaseLifecycleRepository,
    dbName: String,
): Boolean = try {
    databaseLifecycleRepository.openDatabase(dbName)
    true
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Logger.e("AppWorkflow", "Failed to open database $dbName", e)
    databaseLifecycleRepository.reportOpenFailure(dbName, e)
    false
}

@Composable
fun rememberAppWorkflow(
    databaseLifecycleRepository: DatabaseLifecycleRepository,
    filterStateRepository: FilterStateRepository,
): AppWorkflowHandle {
    val selectedDatabaseState = rememberSaveable { mutableStateOf<String?>(null) }
    val currentLifecycleRepository by rememberUpdatedState(databaseLifecycleRepository)

    LaunchedEffect(selectedDatabaseState.value) {
        val dbName = selectedDatabaseState.value
        if (dbName == null) {
            currentLifecycleRepository.closeActiveDatabase()
        } else {
            openDatabaseSafely(currentLifecycleRepository, dbName)
        }
    }

    val onDatabaseSelected = remember(filterStateRepository) {
        { dbName: String ->
            filterStateRepository.reset()
            selectedDatabaseState.value = dbName
        }
    }

    val onDatabaseSelectionRequested = remember {
        { ->
            selectedDatabaseState.value = null
        }
    }

    val onHistoryLaunchPrepared = remember {
        { matchingDatabase: String ->
            selectedDatabaseState.value = matchingDatabase
        }
    }

    val onFilterSubjectsSync = remember(filterStateRepository) {
        { subjectIds: Set<Long>, excludedSubjectIds: Set<Long>, systemIds: Set<Long>, excludedSystemIds: Set<Long>, statusFilter: StatusFilter, difficultyTiers: Set<DifficultyTier> ->
            filterStateRepository.setSubjects(subjectIds, excludedSubjectIds)
            filterStateRepository.setSystems(systemIds, excludedSystemIds)
            filterStateRepository.updateStatusFilter(statusFilter)
            filterStateRepository.updateDifficultyTiers(difficultyTiers)
        }
    }

    return remember(
        selectedDatabaseState,
        onDatabaseSelected,
        onDatabaseSelectionRequested,
        onHistoryLaunchPrepared,
        onFilterSubjectsSync,
    ) {
        AppWorkflowHandle(
            selectedDatabase = selectedDatabaseState,
            onDatabaseSelected = onDatabaseSelected,
            onDatabaseSelectionRequested = onDatabaseSelectionRequested,
            onHistoryLaunchPrepared = onHistoryLaunchPrepared,
            onFilterSubjectsSync = onFilterSubjectsSync,
        )
    }
}

class AppWorkflowHandle(
    val selectedDatabase: State<String?>,
    val onDatabaseSelected: (String) -> Unit,
    val onDatabaseSelectionRequested: () -> Unit,
    val onHistoryLaunchPrepared: (String) -> Unit,
    val onFilterSubjectsSync: (
        subjectIds: Set<Long>,
        excludedSubjectIds: Set<Long>,
        systemIds: Set<Long>,
        excludedSystemIds: Set<Long>,
        statusFilter: StatusFilter,
        difficultyTiers: Set<DifficultyTier>,
    ) -> Unit,
)
