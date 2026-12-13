package com.medqb.app.shared.viewmodel.state

import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.Question
import com.medqb.app.shared.model.QuestionPerformance
import com.medqb.app.shared.model.SessionMode
import com.medqb.app.shared.model.TextHighlight

/**
 * UI State for the active Quiz session.
 */
data class QuizUiState(
    val databaseName: String = "",
    val entryName: String = "",
    val questionIds: List<Long> = emptyList(),
    val currentQuestionIndex: Int = -1,
    val currentQuestion: Question? = null,
    val currentAnswers: List<Answer> = emptyList(),
    // Derived once when the question loads (see QuestionDetails) — single source of
    // truth shared by answer grading UI and answer logging.
    val correctAnswerId: Int? = null,
    // Saved highlights for the displayed question. Loaded with the question payload
    // (see LoadQuestionUseCase) so text and highlights render in the same frame.
    val questionHighlights: List<TextHighlight> = emptyList(),
    val explanationHighlights: List<TextHighlight> = emptyList(),
    val selectedAnswerId: Int? = null,
    val answerSubmitted: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    val currentPerformance: QuestionPerformance? = null,
    val isLoggingEnabled: Boolean = false,
    val sessionMode: SessionMode = SessionMode.INSTANT,
    val showMetadata: Boolean = true,
    val fontScalePreference: Float? = null,
    val isCurrentQuestionMarked: Boolean = false,
    val markedQuestionIds: Set<Long> = emptySet(),
    val doctorAvatarSeed: Long = 0L,
) {
    val totalQuestions: Int
        get() = questionIds.size

    val hasPreviousQuestion: Boolean
        get() = currentQuestionIndex > 0

    val hasNextQuestion: Boolean
        get() = currentQuestionIndex < questionIds.size - 1

    val toolbarTitle: String
        get() = entryName.ifBlank { databaseName }

    val isResultRevealed: Boolean
        get() = answerSubmitted || sessionMode == SessionMode.STUDY

    companion object {
        val EMPTY = QuizUiState()
    }

    fun copyWithQuestion(
        question: Question?,
        answers: List<Answer>,
        correctAnswerId: Int?,
        questionHighlights: List<TextHighlight>,
        explanationHighlights: List<TextHighlight>,
        isMarked: Boolean = false,
        resetAnswerState: Boolean,
    ): QuizUiState {
        return copy(
            currentQuestion = question,
            currentAnswers = answers,
            correctAnswerId = correctAnswerId,
            // Highlights always swap with the question — they belong to it.
            questionHighlights = questionHighlights,
            explanationHighlights = explanationHighlights,
            isCurrentQuestionMarked = isMarked,
            selectedAnswerId = if (resetAnswerState) null else selectedAnswerId,
            answerSubmitted = if (resetAnswerState) false else answerSubmitted,
            errorMessage = null,
        )
    }
}
