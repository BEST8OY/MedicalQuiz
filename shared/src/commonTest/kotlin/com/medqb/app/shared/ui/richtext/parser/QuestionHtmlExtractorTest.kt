package com.medqb.app.shared.ui.richtext.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class QuestionHtmlExtractorTest {

    @Test
    fun `extractQuestionHtmlParts splits nested hintdiv strips hint triggers preserves void tags and escapes quotes`() {
        val raw = """
            <div data-info='{"key":"val"}'>
                <p>Main question stem.<br><img src="img.png" alt='scan "A"'></p>
                <span onclick="toggle('hintdiv')">Toggle Text</span>
            </div>
            <button style="margin-bottom: 8px" onclick="document.getElementById('hintdiv').style.display='block'">
                <span>Show Hint</span>
            </button>
            <div id="hintdiv" style="display:none;">
                <p>Outer hint</p>
                <div class="inner-hint"><p>Nested hint text</p><hr></div>
            </div>
            <p>Trailing body paragraph.</p>
        """.trimIndent()

        val parts = QuestionHtmlExtractor.extractQuestionHtmlParts(raw)

        // Content keeps stem + trailing body + non-button element without hintdiv onclick
        assertTrue(parts.contentHtml.contains("Main question stem."))
        assertTrue(parts.contentHtml.contains("Trailing body paragraph."))
        assertTrue(parts.contentHtml.contains("Toggle Text"))
        assertFalse(parts.contentHtml.contains("Show Hint"))
        assertFalse(parts.contentHtml.contains("hintdiv"))

        // Attribute quotes are escaped as &quot;
        assertTrue(parts.contentHtml.contains("""data-info="{&quot;key&quot;:&quot;val&quot;}""""))
        assertTrue(parts.contentHtml.contains("""alt="scan &quot;A&quot;""""))

        // Void tags have no spurious closing tags
        assertTrue(parts.contentHtml.contains("<br>"))
        assertFalse(parts.contentHtml.contains("</br>"))
        assertFalse(parts.contentHtml.contains("</img>"))

        // Nested <div> inside hintdiv stays inside hintHtml cleanly
        val hint = assertNotNull(parts.hintHtml)
        assertTrue(hint.contains("<p>Outer hint</p>"))
        assertTrue(hint.contains("""<div class="inner-hint"><p>Nested hint text</p><hr></div>"""))
        assertFalse(hint.contains("</hr>"))
        assertFalse(parts.contentHtml.contains("Nested hint text"))
    }

    @Test
    fun `extractQuestionHtmlParts handles null blank and hintless HTML`() {
        assertEquals(QuestionHtmlParts("", null), QuestionHtmlExtractor.extractQuestionHtmlParts(null))
        assertEquals(QuestionHtmlParts("", null), QuestionHtmlExtractor.extractQuestionHtmlParts("   \n "))

        val noHint = QuestionHtmlExtractor.extractQuestionHtmlParts("<p>Plain question</p>")
        assertEquals("<p>Plain question</p>", noHint.contentHtml)
        assertNull(noHint.hintHtml)
    }
}
