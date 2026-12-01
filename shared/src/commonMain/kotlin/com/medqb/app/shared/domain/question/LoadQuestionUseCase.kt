package com.medqb.app.shared.domain.question

import com.medqb.app.shared.domain.repository.MarkedQuestionsRepository
import com.medqb.app.shared.domain.repository.QuestionBankRepository
import com.medqb.app.shared.domain.repository.TextHighlightsRepository
import com.medqb.app.shared.model.HighlightSection
import com.medqb.app.shared.model.QuestionDetails
import com.medqb.app.shared.platform.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/**
 * Loads the fully-resolved payload for one question: question text, answers,
 * derived correct answer, performance stats, saved highlights, and marked status.
 *
 * Content (quiz database), highlights, and marked flags (user database) live in independent
 * stores, so all reads run concurrently. A highlight or mark read failure is logged and
 * degraded gracefully — it must never fail the question load itself.
 */
class LoadQuestionUseCase(
    private val questionBankRepository: QuestionBankRepository,
    private val textHighlightsRepository: TextHighlightsRepository,
    private val markedQuestionsRepository: MarkedQuestionsRepository,
) {

    suspend operator fun invoke(
        dbName: String,
        questionId: Long,
        isLoggingEnabled: Boolean,
    ): QuestionDetails {
        if (!questionBankRepository.isDatabaseActive(dbName)) {
            return EMPTY_DETAILS
        }

        val (details, highlights, isMarked) = coroutineScope {
            val detailsDeferred = async {
                questionBankRepository.getQuestionWithDetails(
                    dbName = dbName,
                    questionId = questionId,
                    loadPerformance = isLoggingEnabled,
                ) ?: EMPTY_DETAILS
            }
            val highlightsDeferred = async {
                if (dbName.isEmpty()) {
                    emptyList()
                } else {
                    try {
                        textHighlightsRepository.getHighlightsForQuestion(dbName, questionId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Logger.e("LoadQuestionUseCase", "Error loading highlights for question $questionId", e)
                        emptyList()
                    }
                }
            }
            val markedDeferred = async {
                if (dbName.isEmpty()) {
                    false
                } else {
                    try {
                        markedQuestionsRepository.isMarked(dbName, questionId)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Logger.e("LoadQuestionUseCase", "Error loading marked status for question $questionId", e)
                        false
                    }
                }
            }
            Triple(detailsDeferred.await(), highlightsDeferred.await(), markedDeferred.await())
        }

        // Skip performance when the question doesn't exist — avoids a wasted logs
        // roundtrip for an invalid question id.
        return if (details.question == null) {
            details.copy(performance = null, isMarked = false)
        } else {
            details.copy(
                questionHighlights = highlights.filter { it.section == HighlightSection.QUESTION },
                explanationHighlights = highlights.filter { it.section == HighlightSection.EXPLANATION },
                isMarked = isMarked,
            )
        }
    }

    private companion object {
        val EMPTY_DETAILS = QuestionDetails(
            question = null,
            answers = emptyList(),
            performance = null,
            correctAnswerId = null,
            isMarked = false,
        )
    }
}
