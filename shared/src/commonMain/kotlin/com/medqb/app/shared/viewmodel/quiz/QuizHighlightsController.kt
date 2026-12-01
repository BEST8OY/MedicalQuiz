package com.medqb.app.shared.viewmodel.quiz

import com.medqb.app.shared.domain.highlight.AddHighlightUseCase
import com.medqb.app.shared.domain.highlight.ChangeHighlightColorUseCase
import com.medqb.app.shared.domain.highlight.RemoveHighlightUseCase
import com.medqb.app.shared.domain.highlight.SectionedHighlights
import com.medqb.app.shared.model.HighlightColor
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.viewmodel.state.QuizUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Owns highlight mutations for the currently displayed question.
 * Each intent captures the (dbName, questionId) at dispatch time and skips publication
 * if the user navigated to another question or database before the DB write completed.
 */
internal class QuizHighlightsController(
    private val scope: CoroutineScope,
    private val state: MutableStateFlow<QuizUiState>,
    private val addHighlightUseCase: AddHighlightUseCase,
    private val removeHighlightUseCase: RemoveHighlightUseCase,
    private val changeHighlightColorUseCase: ChangeHighlightColorUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    private val mutationMutex = Mutex()
    fun addHighlight(
        section: HighlightSection,
        blockKey: String,
        startOffset: Int,
        endOffset: Int,
        highlightedText: String,
        color: HighlightColor = HighlightColor.YELLOW,
    ) {
        mutateHighlights { dbName, questionId ->
            addHighlightUseCase(
                dbName = dbName,
                questionId = questionId,
                section = section,
                blockKey = blockKey,
                startOffset = startOffset,
                endOffset = endOffset,
                highlightedText = highlightedText,
                color = color,
            )
        }
    }

    fun removeHighlight(highlightId: Long) {
        mutateHighlights { dbName, questionId ->
            removeHighlightUseCase(dbName, questionId, highlightId)
        }
    }

    fun changeHighlightColor(highlightId: Long, color: HighlightColor) {
        mutateHighlights { dbName, questionId ->
            changeHighlightColorUseCase(dbName, questionId, highlightId, color)
        }
    }

    private fun mutateHighlights(
        block: suspend (dbName: String, questionId: Long) -> SectionedHighlights,
    ) {
        val snapshot = state.value
        val dbName = snapshot.databaseName
        val questionId = snapshot.currentQuestion?.id ?: return

        scope.launch {
            try {
                mutationMutex.withLock {
                    val updated = withContext(ioDispatcher) {
                        block(dbName, questionId)
                    }
                    publishHighlights(dbName, questionId, updated)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("QuizHighlightsController", "Error updating highlights for question $questionId", e)
            }
        }
    }

    private fun publishHighlights(dbName: String, questionId: Long, updated: SectionedHighlights) {
        state.update { current ->
            if (current.databaseName != dbName || current.currentQuestion?.id != questionId) {
                current
            } else {
                current.copy(
                    questionHighlights = updated.questionHighlights,
                    explanationHighlights = updated.explanationHighlights,
                )
            }
        }
    }
}
