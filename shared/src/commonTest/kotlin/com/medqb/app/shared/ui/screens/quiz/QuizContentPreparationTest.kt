package com.medqb.app.shared.ui.screens.quiz

import com.medqb.app.shared.model.Answer
import com.medqb.app.shared.model.Question
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QuizContentPreparationTest {

    @Test
    fun prepareQuestionContentExtractsHintDetectsKeyInfoSanitizesAnswersAndCollectsMedia() {
        val question = Question(
            id = 42L,
            question = """
                <p class="selected">Key finding in vignette.</p>
                <script>alert('xss')</script>
                <img src="stem_chart.png" />
                <div id="hintdiv"><p>Look at the murmur timing.</p></div>
            """.trimIndent(),
            explanation = """
                <p>Detailed explanation.<script>evil()</script></p>
                <img src="exp_diagram.jpg" />
            """.trimIndent(),
            corrAns = 1,
            title = "Murmurs",
            mediaName = "primary_audio.mp3",
            otherMedias = "stem_chart.png,extra_clip.mp4",
            pplTaken = 100.0,
            corrTaken = 60.0,
            subId = "1",
            sysId = "2",
        )
        val answers = listOf(
            Answer(
                answerId = 1L,
                answerText = "(A) <p>Aortic stenosis</p><script>bad()</script>",
                correctPercentage = 60,
                qId = 42L,
            ),
            Answer(
                answerId = 2L,
                answerText = "(B) <p>Mitral regurgitation</p>",
                correctPercentage = 40,
                qId = 42L,
            ),
        )

        val prepared = prepareQuestionContent(question, answers)

        assertEquals(42L, prepared.questionId)
        assertTrue(prepared.hasKeyInfo)
        assertTrue(prepared.questionHtml.contains("Key finding in vignette."))
        assertFalse(prepared.questionHtml.contains("<script"))
        assertFalse(prepared.questionHtml.contains("Look at the murmur timing."))
        assertTrue(prepared.hintHtml?.contains("Look at the murmur timing.") == true)
        assertTrue(prepared.explanationHtml.contains("Detailed explanation."))
        assertFalse(prepared.explanationHtml.contains("<script"))
        assertEquals(setOf(1L, 2L), prepared.sanitizedAnswers.keys)
        assertTrue(prepared.sanitizedAnswers.getValue(1L).contains("Aortic stenosis"))
        assertFalse(prepared.sanitizedAnswers.getValue(1L).contains("<script"))
        assertTrue(prepared.sanitizedAnswers.getValue(2L).contains("Mitral regurgitation"))
        assertTrue(prepared.mediaFiles.contains("primary_audio.mp3"))
        assertTrue(prepared.mediaFiles.contains("stem_chart.png"))
        assertTrue(prepared.mediaFiles.contains("extra_clip.mp4"))
        assertTrue(prepared.mediaFiles.contains("exp_diagram.jpg"))
    }

    @Test
    fun prepareQuestionContentUsesFallbackWhenStemIsBlank() {
        val question = Question(
            id = 99L,
            question = "   ",
            explanation = "",
            corrAns = 1,
            title = "Blank",
            mediaName = null,
            otherMedias = null,
            pplTaken = 10.0,
            corrTaken = 5.0,
            subId = "1",
            sysId = "1",
        )

        val prepared = prepareQuestionContent(question, emptyList())

        assertEquals(99L, prepared.questionId)
        assertEquals("<p>Question content unavailable.</p>", prepared.questionHtml)
        assertNull(prepared.hintHtml)
        assertFalse(prepared.hasKeyInfo)
        assertTrue(prepared.sanitizedAnswers.isEmpty())
        assertTrue(prepared.mediaFiles.isEmpty())
    }
}
