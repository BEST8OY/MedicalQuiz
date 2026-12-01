package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.marks.MarkUpdateResult
import com.medqb.app.shared.domain.marks.ToggleMarkUseCase
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Owns optimistic mark toggling and serialized persistence per (dbName, questionId).
 */
internal class QuizMarksController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<QuizUiState>,
    private val toggleMarkUseCase: ToggleMarkUseCase,
    private val ioDispatcher: CoroutineDispatcher,
    private val emitSnackbar: (String) -> Unit,
) {
    private val markWriteMutex = Mutex()
    private var markMutationSeq = 0L
    private val latestMarkSeqByQuestion = mutableMapOf<Pair<String, Long>, Long>()

    fun toggleMark() {
        val snapshot = state.value
        val dbName = snapshot.databaseName
        val questionId = snapshot.currentQuestion?.id ?: return
        if (dbName.isBlank()) return

        val previousMarked = snapshot.isCurrentQuestionMarked
        val targetMarked = !previousMarked
        val key = dbName to questionId
        val seq = ++markMutationSeq
        latestMarkSeqByQuestion[key] = seq

        // 1. Optimistic UI update (0ms latency)
        state.update { current ->
            if (current.databaseName != dbName || current.currentQuestion?.id != questionId) {
                current
            } else {
                current.copy(
                    isCurrentQuestionMarked = targetMarked,
                    markedQuestionIds = if (targetMarked) {
                        current.markedQuestionIds + questionId
                    } else {
                        current.markedQuestionIds - questionId
                    },
                )
            }
        }

        // 2. Serialized persistence — Main owns map access, IO performs DB write
        scope.launch {
            markWriteMutex.withLock {
                // Drop superseded writes before hitting SQLite
                if (latestMarkSeqByQuestion[key] != seq) return@withLock
                val result = withContext(ioDispatcher) {
                    toggleMarkUseCase(
                        dbName = dbName,
                        questionId = questionId,
                        targetMarked = targetMarked,
                        previousMarked = previousMarked,
                    )
                }
                if (latestMarkSeqByQuestion[key] != seq) return@withLock
                when (result) {
                    is MarkUpdateResult.Persisted -> {
                        applyMarkState(dbName = dbName, questionId = questionId, isMarked = result.isMarked)
                    }
                    is MarkUpdateResult.Failed -> {
                        applyMarkState(dbName = dbName, questionId = questionId, isMarked = result.fallbackMarked)
                        emitSnackbar("Failed to update marked status")
                    }
                }
            }
        }
    }

    private fun applyMarkState(dbName: String, questionId: Long, isMarked: Boolean) {
        state.update { current ->
            if (current.databaseName != dbName) return@update current
            val updatedIds = if (isMarked) {
                current.markedQuestionIds + questionId
            } else {
                current.markedQuestionIds - questionId
            }
            current.copy(
                markedQuestionIds = updatedIds,
                isCurrentQuestionMarked = if (current.currentQuestion?.id == questionId) {
                    isMarked
                } else {
                    current.isCurrentQuestionMarked
                },
            )
        }
    }
}
