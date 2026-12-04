package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.ui.theme.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AnswerListItemsUiTest {

    @Test
    fun incorrectSelectedAnswerUsesOnErrorContainerForLinksAndAbstractText() = runComposeUiTest {
        lateinit var scheme: ColorScheme
        val answers = listOf(
            Answer(
                answerId = 1L,
                answerText = "<p>Wrong <a href=\"https://example.com\">link</a> <span class=\"abstract\">note</span></p>",
                correctPercentage = 30,
                qId = 10L,
            ),
            Answer(
                answerId = 2L,
                answerText = "<p>Right <a href=\"https://example.com\">ref</a></p>",
                correctPercentage = 70,
                qId = 10L,
            ),
        )

        setContent {
            AppTheme(useDarkTheme = false) {
                scheme = MaterialTheme.colorScheme
                AnswerOptions(
                    answers = answers,
                    sanitizedAnswers = answers.associate { it.answerId to it.answerText },
                    selectedAnswerId = 1,
                    correctAnswerId = 2,
                    answerSubmitted = true,
                    answerPercentages = mapOf(1L to 30, 2L to 70),
                    onAnswerSelected = {},
                    onLinkClick = {},
                    onMediaClick = { _, _ -> },
                )
            }
        }

        onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Your choice, incorrect"))
            .assertIsDisplayed()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Correct answer"))
            .assertIsDisplayed()

        val wrongNode = onNodeWithText("Wrong link note", useUnmergedTree = true).assertIsDisplayed()
        val wrongLayouts = mutableListOf<TextLayoutResult>()
        assertTrue(wrongNode.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(wrongLayouts) == true)
        val wrongAnnotated = wrongLayouts.first().layoutInput.text
        val linkSpan = wrongAnnotated.spanStyles.first {
            wrongAnnotated.text.substring(it.start, it.end) == "link"
        }
        val abstractSpan = wrongAnnotated.spanStyles.first {
            wrongAnnotated.text.substring(it.start, it.end) == "note"
        }
        assertEquals(scheme.onErrorContainer, linkSpan.item.color)
        assertEquals(scheme.onErrorContainer, abstractSpan.item.color)

        val rightNode = onNodeWithText("Right ref", useUnmergedTree = true).assertIsDisplayed()
        val rightLayouts = mutableListOf<TextLayoutResult>()
        assertTrue(rightNode.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(rightLayouts) == true)
        val rightAnnotated = rightLayouts.first().layoutInput.text
        val rightLinkSpan = rightAnnotated.spanStyles.first {
            rightAnnotated.text.substring(it.start, it.end) == "ref"
        }
        assertEquals(scheme.onSecondaryContainer, rightLinkSpan.item.color)
    }

    @Test
    fun selectedCorrectAnswerExposesYourChoiceCorrectSemanticsAndPercentage() = runComposeUiTest {
        val answers = listOf(
            Answer(
                answerId = 1L,
                answerText = "<p>Correct option</p>",
                correctPercentage = 85,
                qId = 10L,
            ),
        )

        setContent {
            AppTheme {
                AnswerOptions(
                    answers = answers,
                    sanitizedAnswers = mapOf(1L to "<p>Correct option</p>"),
                    selectedAnswerId = 1,
                    correctAnswerId = 1,
                    answerSubmitted = true,
                    answerPercentages = mapOf(1L to 85),
                    onAnswerSelected = {},
                    onLinkClick = {},
                    onMediaClick = { _, _ -> },
                )
            }
        }

        onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Your choice, correct"))
            .assertIsDisplayed()
        onNodeWithText("85%").assertIsDisplayed()
    }
}
