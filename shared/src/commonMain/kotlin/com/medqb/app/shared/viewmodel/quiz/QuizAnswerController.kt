package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.quiz.SubmitAnswerResult
import com.medqb.app.shared.domain.quiz.SubmitAnswerUseCase
import com.medqb.app.shared.domain.repository.ActiveDatabaseState
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.model.ActiveDatabaseInfo
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.canonicalizeDbName
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.CancellationException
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
    private val questionBankRepository: QuestionBankRepository,
    private val ioDispatcher: CoroutineDispatcher,
    private val sessionIdProvider: () -> String,
    private val elapsedSecondsProvider: () -> Long,
    private val emitSnackbar: (String) -> Unit,
) {
    fun onAnswerSelected(answerId: Long) {
        state.update { current ->
            if (current.isResultRevealed) current else current.copy(selectedAnswerId = answerId.toInt())
        }
    }

    fun submitAnswer(timeTaken: Long? = null) {
        val currentState = state.value
        val question = currentState.currentQuestion ?: return
        if (currentState.sessionMode == SessionMode.STUDY) return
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
            var failed = false
            var failureMessage: String? = null
            val cleared = try {
                withContext(ioDispatcher) {
                    questionBankRepository.clearLogForQuestion(
                        dbName = dbName,
                        questionId = questionId,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("QuizAnswerController", "Failed to clear log for question $questionId", e)
                failed = true
                failureMessage = e.message
                false
            }
            if (activeDatabaseState.activeDatabaseInfo.value != active) {
                return@launch
            }
            when {
                failed -> emitSnackbar("Failed to clear log: $failureMessage")
                cleared -> {
                    state.update { current ->
                        if (current.currentQuestion?.id == questionId) {
                            current.copy(currentPerformance = null)
                        } else {
                            current
                        }
                    }
                    emitSnackbar("Log cleared for current question")
                }
                else -> emitSnackbar("Database not available")
            }
        }
    }

    private fun revertSubmittedFlagIfStillCurrent(
        active: ActiveDatabaseInfo,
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
