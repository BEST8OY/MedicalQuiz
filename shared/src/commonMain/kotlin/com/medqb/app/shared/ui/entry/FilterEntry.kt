package com.medqb.app.shared.ui.entry

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medqb.app.shared.model.QuizSession
import com.medqb.app.shared.model.SnackbarMessage
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.navigation.AppNavigator
import com.medqb.app.shared.navigation.MedQBRoutes
import com.medqb.app.shared.platform.rememberDropUnlessResumed
import com.medqb.app.shared.ui.screens.filter.FilterHubScreen
import com.medqb.app.shared.viewmodel.FilterHubViewModel

@Composable
fun FilterEntry(
    createViewModel: (SavedStateHandle) -> FilterHubViewModel,
    onPrepareHistoryLaunch: (entry: QuizSession, matchingDatabase: String) -> Unit,
    onShowSnackbar: suspend (SnackbarMessage) -> Unit,
    onDismissSnackbar: () -> Unit,
    navigator: AppNavigator,
) {
    val filterVM = viewModel {
        createViewModel(createSavedStateHandle())
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnPrepareHistoryLaunch by rememberUpdatedState(onPrepareHistoryLaunch)
    val currentOnShowSnackbar by rememberUpdatedState(onShowSnackbar)
    val currentOnDismissSnackbar by rememberUpdatedState(onDismissSnackbar)

    val onStartQuiz = dropUnlessResumed {
        if (filterVM.isRestoringHistory.value) return@dropUnlessResumed
        currentOnDismissSnackbar()
        navigator.navigateTo(MedQBRoutes.Quiz())
    }

    val onHistorySelected = rememberDropUnlessResumed<QuizSession> { entry ->
        if (filterVM.isRestoringHistory.value) return@rememberDropUnlessResumed
        currentOnDismissSnackbar()
        filterVM.restoreHistoryEntry(
            entry = entry,
            onSuccess = { matchingDatabase ->
                if (!lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    return@restoreHistoryEntry
                }
                currentOnPrepareHistoryLaunch(entry, matchingDatabase)
                navigator.navigateTo(
                    MedQBRoutes.Quiz(
                        sessionId = entry.id,
                        databaseName = canonicalizeDbName(matchingDatabase),
                        entryName = entry.entryName,
                        initialQuestionIndex = entry.currentQuestionIndex,
                        initialQuestionId = entry.currentQuestionId,
                        isLoggingEnabled = entry.isLoggingEnabled,
                        submissionMode = entry.submissionMode,
                    )
                )
            },
            onFailure = {
                currentOnShowSnackbar(
                    SnackbarMessage.Simple("Database files for this entry could not be found.")
                )
            }
        )
    }

    val state by filterVM.state.collectAsStateWithLifecycle()

    FilterHubScreen(
        state = state,
        onStartQuiz = onStartQuiz,
        onHistorySelected = onHistorySelected,
        onLoggingToggle = filterVM::setLoggingEnabled,
        onSubmissionModeToggle = filterVM::setSubmissionMode,
        onPaneSelected = { pane ->
            if (pane != filterVM.state.value.activePane) {
                currentOnDismissSnackbar()
                filterVM.setActivePane(pane)
            }
        },
        onClearFilters = filterVM::clearAllFilters,
        onDeleteHistoryEntries = filterVM::deleteHistoryEntries,
        onRenameHistoryEntry = filterVM::renameHistoryEntry,
        onCopyAllQids = filterVM::copyQuestionIdsForHistoryEntries,
        onUndoDelete = filterVM::undoHistoryEntries,
        onFetchSubjects = filterVM::fetchSubjects,
        onApplySelectedSubjects = filterVM::applySelectedSubjects,
        onFetchSystems = filterVM::fetchSystems,
        onApplySelectedSystems = filterVM::applySelectedSystems,
        onSelectStatusFilter = filterVM::setStatusFilter,
        onSelectDifficultyFilters = filterVM::setDifficultyFilters,
        onShowSnackbar = currentOnShowSnackbar,
        onDismissSnackbar = currentOnDismissSnackbar,
    )
}
