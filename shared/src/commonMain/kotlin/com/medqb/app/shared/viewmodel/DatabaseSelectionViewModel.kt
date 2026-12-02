package com.medqb.app.shared.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medqb.app.shared.domain.repository.DatabaseLifecycleRepository
import com.medqb.app.shared.domain.repository.LocalContentRepository
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DatabaseSelectionUiState(
    val availableDatabases: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

/**
 * Scoped ViewModel for the Database Selection Screen.
 * Lists available SQLite databases and prepares them.
 */
class DatabaseSelectionViewModel(
    private val databaseLifecycleRepository: DatabaseLifecycleRepository,
    private val localContentRepository: LocalContentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DatabaseSelectionUiState())
    val uiState: StateFlow<DatabaseSelectionUiState> = _uiState.asStateFlow()

    // Serializes init load vs user-triggered refresh; latest request wins.
    private var loadJob: Job? = null

    init {
        loadDatabases()
    }

    fun refreshDatabases() {
        loadDatabases()
    }

    private fun loadDatabases() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                databaseLifecycleRepository.initializeUserData()
                val databases = localContentRepository.listDatabases()
                _uiState.update {
                    it.copy(
                        availableDatabases = databases,
                        isLoading = false,
                        errorMessage = null,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("DatabaseSelectionViewModel", "Error loading database list", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load QBanks: ${e.message ?: "unknown error"}",
                    )
                }
            }
        }
    }
}
