package com.medqb.app.shared.viewmodel.quiz

import androidx.lifecycle.SavedStateHandle
import com.medqb.app.shared.domain.repository.FilterStateRepository
import com.medqb.app.shared.domain.repository.QuizSessionRepository
import com.medqb.app.shared.model.AppSettings
import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.QuestionFilter
import com.medqb.app.shared.model.StatusFilter
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.viewmodel.state.QuizLaunchArgs
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.flow.MutableStateFlow

internal class QuizHistoryWriter(
    private val launchArgs: QuizLaunchArgs,
    private val savedStateHandle: SavedStateHandle,
    private val filterStateRepository: FilterStateRepository,
    private val sessionRepository: QuizSessionRepository,
) {
    internal companion object {
        const val KEY_DATABASE_NAME = "databaseName"
        const val KEY_ENTRY_NAME = "entryName"
        const val KEY_CURRENT_QUESTION_INDEX = "currentQuestionIndex"
        const val KEY_CURRENT_QUESTION_ID = "currentQuestionId"
        const val KEY_IS_LOGGING_ENABLED = "isLoggingEnabled"
        const val KEY_SESSION_MODE = "sessionMode"
        const val KEY_SESSION_ID = "sessionId"
        const val KEY_LOCK_LOGGING_SETTING = "lockLoggingSetting"
        const val KEY_LOCK_SESSION_MODE = "lockSessionMode"
        const val KEY_FILTER_INITIALIZED = "filterInitialized"
        const val KEY_FILTER_SELECTED_SUBJECTS = "filterSelectedSubjects"
        const val KEY_FILTER_EXCLUDED_SUBJECTS = "filterExcludedSubjects"
        const val KEY_FILTER_SELECTED_SYSTEMS = "filterSelectedSystems"
        const val KEY_FILTER_EXCLUDED_SYSTEMS = "filterExcludedSystems"
        const val KEY_FILTER_STATUS = "filterStatus"
        const val KEY_FILTER_DIFFICULTY_TIERS = "filterDifficultyTiers"
    }

    var isLoggingSettingLocked: Boolean = resolveInitialSettingLock(
        lockKey = KEY_LOCK_LOGGING_SETTING,
        explicitArgValue = launchArgs.isLoggingEnabled != null,
        savedValuePresent = savedStateHandle.contains(KEY_IS_LOGGING_ENABLED),
    )
        private set

    var isSessionModeLocked: Boolean = resolveInitialSettingLock(
        lockKey = KEY_LOCK_SESSION_MODE,
        explicitArgValue = launchArgs.sessionMode != null,
        savedValuePresent = savedStateHandle.contains(KEY_SESSION_MODE),
    )
        private set

    private val sessionIdState: MutableStateFlow<String> =
        savedStateHandle.getMutableStateFlow(KEY_SESSION_ID, launchArgs.sessionId)

    val sessionId: String
        get() = sessionIdState.value

    var currentQuestionId: Long? =
        savedStateHandle.get<Long>(KEY_CURRENT_QUESTION_ID) ?: launchArgs.initialQuestionId
        private set

    var expectedDatabaseName: String? = (
        savedStateHandle.get<String>(KEY_DATABASE_NAME)?.takeIf { it.isNotBlank() }
            ?: launchArgs.databaseName
        ).let(::canonicalizeDbName).takeIf { it.isNotBlank() }

    var sessionFilter: QuestionFilter = restoreInitialFilter()
        private set

    val isFilterInitialized: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_FILTER_INITIALIZED) == true

    private fun resolveInitialSettingLock(
        lockKey: String,
        explicitArgValue: Boolean,
        savedValuePresent: Boolean,
    ): Boolean {
        savedStateHandle.get<Boolean>(lockKey)?.let { return it }
        val isRestoredSession = (savedStateHandle.get<String>(KEY_SESSION_ID) ?: launchArgs.sessionId).isNotBlank()
        val locked = isRestoredSession || explicitArgValue || savedValuePresent
        savedStateHandle[lockKey] = locked
        return locked
    }

    private fun restoreInitialFilter(): QuestionFilter {
        if (isFilterInitialized) {
            return readFilterFromSavedState()
        }
        val snapshot = filterStateRepository.filter.value
        if (sessionId.isBlank()) {
            saveFilterToSavedState(snapshot)
        }
        return snapshot
    }

    private fun readFilterFromSavedState(): QuestionFilter {
        val selectedSubjects = savedStateHandle.get<LongArray>(KEY_FILTER_SELECTED_SUBJECTS)?.toSet().orEmpty()
        val excludedSubjects = savedStateHandle.get<LongArray>(KEY_FILTER_EXCLUDED_SUBJECTS)?.toSet().orEmpty()
        val selectedSystems = savedStateHandle.get<LongArray>(KEY_FILTER_SELECTED_SYSTEMS)?.toSet().orEmpty()
        val excludedSystems = savedStateHandle.get<LongArray>(KEY_FILTER_EXCLUDED_SYSTEMS)?.toSet().orEmpty()
        val statusFilter = savedStateHandle.get<String>(KEY_FILTER_STATUS)
            ?.let(StatusFilter.Companion::deserialize)
            ?: StatusFilter.ALL
        val difficultyTiers = savedStateHandle.get<String>(KEY_FILTER_DIFFICULTY_TIERS)
            ?.takeIf { it.isNotBlank() }
            ?.split(",")
            ?.mapNotNull { token ->
                token.trim().takeIf { it.isNotEmpty() }?.let { t ->
                    runCatching { DifficultyTier.valueOf(t) }.getOrNull()
                }
            }
            ?.toSet()
            .orEmpty()
        return QuestionFilter.create(
            selectedSubjectIds = selectedSubjects,
            excludedSubjectIds = excludedSubjects,
            selectedSystemIds = selectedSystems,
            excludedSystemIds = excludedSystems,
            statusFilter = statusFilter,
            selectedDifficultyTiers = difficultyTiers,
        )
    }

    private fun saveFilterToSavedState(filter: QuestionFilter) {
        savedStateHandle[KEY_FILTER_SELECTED_SUBJECTS] = filter.selectedSubjectIds.toLongArray()
        savedStateHandle[KEY_FILTER_EXCLUDED_SUBJECTS] = filter.excludedSubjectIds.toLongArray()
        savedStateHandle[KEY_FILTER_SELECTED_SYSTEMS] = filter.selectedSystemIds.toLongArray()
        savedStateHandle[KEY_FILTER_EXCLUDED_SYSTEMS] = filter.excludedSystemIds.toLongArray()
        savedStateHandle[KEY_FILTER_STATUS] = filter.statusFilter.serialize()
        savedStateHandle[KEY_FILTER_DIFFICULTY_TIERS] = filter.selectedDifficultyTiers.joinToString(",") { it.name }
        savedStateHandle[KEY_FILTER_INITIALIZED] = true
    }

    fun restoreInitialState(settingsSnapshot: AppSettings): QuizUiState {
        val savedDatabaseName = savedStateHandle.get<String>(KEY_DATABASE_NAME)
            ?.let(::canonicalizeDbName)
            .orEmpty()
        val savedEntryName = savedStateHandle.get<String>(KEY_ENTRY_NAME) ?: launchArgs.entryName
        val savedQuestionIndex = savedStateHandle.get<Int>(KEY_CURRENT_QUESTION_INDEX) ?: launchArgs.initialQuestionIndex
        val savedIsLoggingEnabled = savedStateHandle.get<Boolean>(KEY_IS_LOGGING_ENABLED)
            ?: launchArgs.isLoggingEnabled
            ?: settingsSnapshot.isLoggingEnabled
        val savedSessionModeStr = savedStateHandle.get<String>(KEY_SESSION_MODE)
        val savedSessionMode = savedSessionModeStr
            ?.let { runCatching { SessionMode.valueOf(it) }.getOrNull() }
            ?: launchArgs.sessionMode
            ?: settingsSnapshot.sessionMode

        return QuizUiState.EMPTY.copy(
            databaseName = savedDatabaseName,
            entryName = savedEntryName,
            currentQuestionIndex = savedQuestionIndex.coerceAtLeast(0),
            isLoggingEnabled = savedIsLoggingEnabled,
            sessionMode = savedSessionMode,
            isLoading = expectedDatabaseName != null,
            doctorAvatarSeed = doctorAvatarSeedForSession(sessionId),
        )
    }

    fun persistStateSnapshot(snapshot: QuizUiState) {
        savedStateHandle[KEY_DATABASE_NAME] = snapshot.databaseName
        savedStateHandle[KEY_ENTRY_NAME] = snapshot.entryName
        savedStateHandle[KEY_CURRENT_QUESTION_INDEX] = snapshot.currentQuestionIndex
        savedStateHandle[KEY_IS_LOGGING_ENABLED] = snapshot.isLoggingEnabled
        savedStateHandle[KEY_SESSION_MODE] = snapshot.sessionMode.name
    }

    fun saveDatabaseName(canonicalDbName: String) {
        savedStateHandle[KEY_DATABASE_NAME] = canonicalDbName
    }

    fun saveCurrentQuestionId(questionId: Long) {
        currentQuestionId = questionId
        savedStateHandle[KEY_CURRENT_QUESTION_ID] = questionId
    }

    fun saveFilter(filter: QuestionFilter) {
        sessionFilter = filter
        saveFilterToSavedState(filter)
    }

    fun ensureSessionId(activeDbName: String): String {
        val resolved = when {
            sessionId.isNotBlank() -> sessionId
            activeDbName.isBlank() -> ""
            else -> sessionRepository.generateSessionId(activeDbName)
        }
        if (resolved != sessionId) {
            sessionIdState.value = resolved
        }
        return resolved
    }

    fun enqueueHistoryWrite(snapshot: QuizUiState, questionId: Long?) {
        if (sessionId.isBlank() || snapshot.databaseName.isBlank()) return
        sessionRepository.enqueueHistoryUpdate(
            databaseName = snapshot.databaseName,
            selectedSubjectIds = sessionFilter.selectedSubjectIds,
            excludedSubjectIds = sessionFilter.excludedSubjectIds,
            selectedSystemIds = sessionFilter.selectedSystemIds,
            excludedSystemIds = sessionFilter.excludedSystemIds,
            statusFilter = sessionFilter.statusFilter,
            currentQuestionIndex = snapshot.currentQuestionIndex,
            currentQuestionId = questionId,
            isLoggingEnabled = snapshot.isLoggingEnabled,
            sessionMode = snapshot.sessionMode,
            currentSessionId = sessionId,
            entryName = snapshot.entryName,
            selectedDifficultyTiers = sessionFilter.selectedDifficultyTiers,
        )
    }

    fun resetForDifferentDatabase(settingsSnapshot: AppSettings) {
        sessionIdState.value = ""
        currentQuestionId = null
        savedStateHandle.remove<Long>(KEY_CURRENT_QUESTION_ID)
        saveFilter(filterStateRepository.filter.value)
        isLoggingSettingLocked = false
        isSessionModeLocked = false
        savedStateHandle[KEY_LOCK_LOGGING_SETTING] = false
        savedStateHandle[KEY_LOCK_SESSION_MODE] = false
        savedStateHandle[KEY_ENTRY_NAME] = ""
        savedStateHandle[KEY_IS_LOGGING_ENABLED] = settingsSnapshot.isLoggingEnabled
        savedStateHandle[KEY_SESSION_MODE] = settingsSnapshot.sessionMode.name
    }
}

/**
 * Derives a deterministic 64-bit attending doctor avatar seed from [sessionId] (FNV-1a 64-bit)
 * so avatar assignments stay stable within/across resumes of a session and shuffle across
 * distinct sessions.
 */
internal fun doctorAvatarSeedForSession(sessionId: String): Long {
    if (sessionId.isBlank()) return 0L
    var hash = 0xCBF29CE484222325uL.toLong()
    for (ch in sessionId) {
        hash = (hash xor ch.code.toLong()) * 0x100000001B3L
    }
    return hash
}
