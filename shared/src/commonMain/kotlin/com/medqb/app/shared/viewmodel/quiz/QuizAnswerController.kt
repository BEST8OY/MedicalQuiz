package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.quiz.ClearQuestionLogResult
import com.medqb.app.shared.domain.quiz.ClearQuestionLogUseCase
import com.medqb.app.shared.domain.quiz.SubmitAnswerResult
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns answer selection, submission/logging, and clearing per-question performance logs.
 */
internal class QuizAnswerController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<QuizUiState>,
    private val activeDatabaseState: ActiveDatabaseState,
    private val submitAnswerUseCase: SubmitAnswerUseCase,
    private val clearQuestionLogUseCase: ClearQuestionLogUseCase,
    private val ioDispatcher: CoroutineDispatcher,
    private val sessionIdProvider: () -> String,
    private val elapsedSecondsProvider: () -> Long,
    private val emitSnackbar: (String) -> Unit,
) {
    fun onAnswerSelected(answerId: Long) {
        state.update { it.copy(selectedAnswerId = answerId.toInt()) }
    }

    fun submitAnswer(timeTaken: Long? = null) {
        val currentState = state.value
        val question = currentState.currentQuestion ?: return
        val selectedAnswerId = currentState.selectedAnswerId

        if (selectedAnswerId == null) {
            emitSnackbar("Please select an answer")
            return
        }

        if (currentState.answerSubmitted) return

        val active = activeDatabaseState.activeDatabaseInfo.value
        val isLoggingEnabled = currentState.isLoggingEnabled
        val correctAnswerId = currentState.correctAnswerId
        val targetSessionId = sessionIdProvider()
        val elapsedSeconds = timeTaken ?: elapsedSecondsProvider()

        if (isLoggingEnabled && active == null) {
            emitSnackbar("Database not available — answer not saved")
            return
        }

        val wasAlreadySubmitted = state.getAndUpdate { it.copy(answerSubmitted = true) }.answerSubmitted
        if (wasAlreadySubmitted) return

        if (!isLoggingEnabled) return

        // A question whose answer key can't be derived (malformed bank row) must not reach
        // the log: a corrAnswer sentinel would grade the attempt permanently incorrect.
        if (correctAnswerId == null) {
            emitSnackbar("Question has no valid answer key — result not saved")
            return
        }

        val dbName = canonicalizeDbName(active!!.name)
        scope.launch {
            val result = withContext(ioDispatcher) {
                submitAnswerUseCase(
                    dbName = dbName,
                    questionId = question.id,
                    selectedAnswerId = selectedAnswerId,
                    correctAnswerId = correctAnswerId,
                    isLoggingEnabled = isLoggingEnabled,
                    elapsedSeconds = elapsedSeconds,
                    sessionId = targetSessionId,
                )
            }
            when (result) {
                SubmitAnswerResult.SkippedNotLogging -> Unit
                SubmitAnswerResult.MissingAnswerKey -> {
                    emitSnackbar("Question has no valid answer key — result not saved")
                }
                is SubmitAnswerResult.Logged -> {
                    val stillOnSameQuestion =
                        activeDatabaseState.activeDatabaseInfo.value == active &&
                            state.value.currentQuestion?.id == question.id
                    if (stillOnSameQuestion) {
                        state.update { current ->
                            if (current.currentQuestion?.id != question.id) return@update current
                            current.copy(
                                currentPerformance = submitAnswerUseCase.computeUpdatedPerformance(
                                    previous = current.currentPerformance,
                                    questionId = question.id,
                                    correctAnswerId = correctAnswerId,
                                    selectedAnswerId = selectedAnswerId,
                                ),
                            )
                        }
                    }
                }
                SubmitAnswerResult.DatabaseUnavailable -> {
                    revertSubmittedFlagIfStillCurrent(active, question.id)
                    emitSnackbar("Database not available — answer not saved")
                }
                is SubmitAnswerResult.Failed -> {
                    revertSubmittedFlagIfStillCurrent(active, question.id)
                    emitSnackbar("Error saving answer: ${result.message}")
                }
            }
        }
    }

    fun clearCurrentQuestionLog() {
        val questionId = state.value.currentQuestion?.id ?: return
        val active = activeDatabaseState.activeDatabaseInfo.value
        if (active == null) {
            emitSnackbar("Database not available")
            return
        }
        val dbName = canonicalizeDbName(active.name)
        scope.launch {
            val result = withContext(ioDispatcher) {
                clearQuestionLogUseCase(dbName, questionId)
            }
            if (activeDatabaseState.activeDatabaseInfo.value != active) {
                return@launch
            }
            when (result) {
                ClearQuestionLogResult.Cleared -> {
                    state.update { current ->
                        if (current.currentQuestion?.id == questionId) {
                            current.copy(currentPerformance = null)
                        } else {
                            current
                        }
                    }
                    emitSnackbar("Log cleared for current question")
                }
                ClearQuestionLogResult.DatabaseUnavailable -> {
                    emitSnackbar("Database not available")
                }
                is ClearQuestionLogResult.Failed -> {
                    emitSnackbar("Failed to clear log: ${result.message}")
                }
            }
        }
    }

    private fun revertSubmittedFlagIfStillCurrent(
        active: com.medqb.app.shared.model.ActiveDatabaseInfo,
        questionId: Long,
    ) {
        if (activeDatabaseState.activeDatabaseInfo.value == active) {
            state.update { current ->
                if (current.currentQuestion?.id == questionId) {
                    current.copy(answerSubmitted = false)
                } else {
                    current
                }
            }
        }
    }
}
