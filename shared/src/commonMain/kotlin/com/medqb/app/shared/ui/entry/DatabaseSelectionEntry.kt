package com.medqb.app.shared.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medqb.app.shared.navigation.AppNavigator
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.platform.rememberDropUnlessResumed
import com.medqb.app.shared.ui.screens.DatabaseSelectionScreen
import com.medqb.app.shared.viewmodel.DatabaseSelectionViewModel

@Composable
fun DatabaseSelectionEntry(
    createViewModel: () -> DatabaseSelectionViewModel,
    onDatabaseSelectionRequested: () -> Unit,
    onDatabaseSelected: (String) -> Unit,
    navigator: AppNavigator,
) {
    val dbVM = viewModel {
        createViewModel()
    }
    val databases by dbVM.availableDatabases.collectAsStateWithLifecycle()
    val isLoading by dbVM.isLoading.collectAsStateWithLifecycle()
    val errorMessage by dbVM.errorMessage.collectAsStateWithLifecycle()

    // Defer clearing the active DB selection until DatabaseSelection is RESUMED so exiting
    // Filter/Quiz entries finish their pop animation before the database closes.
    // Keep the effect keyed on Unit with rememberUpdatedState so recomposing callbacks
    // mid-transition never re-fires onDatabaseSelectionRequested() and wipes the new DB selection.
    val currentOnDatabaseSelectionRequested by rememberUpdatedState(onDatabaseSelectionRequested)
    val currentOnDatabaseSelected by rememberUpdatedState(onDatabaseSelected)
    LifecycleResumeEffect(Unit) {
        currentOnDatabaseSelectionRequested()
        onPauseOrDispose { }
    }

    DatabaseSelectionScreen(
        databases = databases,
        isLoading = isLoading,
        errorMessage = errorMessage,
        onRefreshDatabases = { dbVM.refreshDatabases() },
        onDatabaseSelected = rememberDropUnlessResumed { dbName ->
            currentOnDatabaseSelected(dbName)
            navigator.navigateTo(MedQBRoutes.Filter)
        },
        onOpenSettings = dropUnlessResumed {
            navigator.navigateTo(MedQBRoutes.Settings)
        },
    )
}
