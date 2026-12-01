package com.medqb.app.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HtmlSanitizerTest {

    @Test
    fun `sanitizeForRichText strips scripts styles NBME artifacts and rewrites media URLs`() {
        val raw = """
            <style>.x { color: red; }</style>
            <script>alert('xss')</script>
            <p onclick="foo()" onerror="bad()" ondragstart="no()" draggable="false" /="-1">
                Body <span id="elim1">eliminated text</span>
                <img class="thumb" src="https://cdn.example.com/assets/scan.jpg?v=2#top">
                <a class="highlight" href="chart.png">Chart</a>
                <a class="metalink existing" href="media://audio/clip.mp3?t=1">Audio</a>
                <a href="https://example.org/ref.png">External</a>
                <a href="mailto:doc@example.com">Mail</a>
                <a href="javascript:void(0)">JS</a>
            </p>
        """.trimIndent()

        val sanitized = HtmlSanitizer.sanitizeForRichText(raw)

        assertFalse(sanitized.contains("<style", ignoreCase = true))
        assertFalse(sanitized.contains("<script", ignoreCase = true))
        assertFalse(sanitized.contains("elim1"))
        assertFalse(sanitized.contains("eliminated text"))
        assertFalse(sanitized.contains("onerror="))
        assertFalse(sanitized.contains("ondragstart="))
        assertFalse(sanitized.contains("draggable="))
        assertFalse(sanitized.contains("/=\"-1\""))

        assertTrue(sanitized.contains("""<img class="thumb" src="file:///media/scan.jpg">"""))
        assertTrue(Regex("""<a\s+class="highlight metalink"\s+href="file:///media/chart\.png">""").containsMatchIn(sanitized))
        assertTrue(Regex("""<a\s+class="metalink existing"\s+href="file:///media/clip\.mp3">""").containsMatchIn(sanitized))
        assertEquals(
            1,
            Regex("metalink").findAll(sanitized.substringBefore("Audio").substringAfterLast("<a")).count(),
        )
        assertTrue(sanitized.contains("""href="https://example.org/ref.png""""))
        assertTrue(sanitized.contains("""href="mailto:doc@example.com""""))
        assertTrue(sanitized.contains("""href="javascript:void(0)""""))
    }

    @Test
    fun `sanitizeForRichText wraps plain text paragraphs and converts line breaks`() {
        val plain = "First line\r\nSecond line\r\n\r\nSecond paragraph"

        val result = HtmlSanitizer.sanitizeForRichText(plain)

        assertEquals("<p>First line<br />Second line</p><p>Second paragraph</p>", result)
        assertEquals("", HtmlSanitizer.sanitizeForRichText("   \n  "))
    }

    @Test
    fun `normalizeAnswerHtml unwraps ITS option wrappers and wraps inline answers in p`() {
        val inlineWrapped = """<span class="its-item-td"><span class="ITSMCOptionText">Choice A</span></span>"""
        assertEquals("<p>Choice A</p>", HtmlSanitizer.normalizeAnswerHtml(inlineWrapped))

        val blockWrapped = """<span class="ITSMCOptionTextCell"><div><table><tr><td>Row</td></tr></table></div></span>"""
        assertEquals("<div><table><tr><td>Row</td></tr></table></div>", HtmlSanitizer.normalizeAnswerHtml(blockWrapped))

        assertEquals("", HtmlSanitizer.normalizeAnswerHtml(null))
        assertEquals("", HtmlSanitizer.normalizeAnswerHtml("   "))
    }

    @Test
    fun `hasKeyInfo detects selected class token accurately`() {
        assertTrue(HtmlSanitizer.hasKeyInfo("""<p class="selected">Key line</p>"""))
        assertTrue(HtmlSanitizer.hasKeyInfo("""<span class='wichtig selected highlight'>Key</span>"""))
        assertFalse(HtmlSanitizer.hasKeyInfo("""<p>selected without class attribute</p>"""))
        assertFalse(HtmlSanitizer.hasKeyInfo("""<p class="unselected">Not key</p>"""))
        assertFalse(HtmlSanitizer.hasKeyInfo(null))
    }

    @Test
    fun `normalizeFileName and parseMediaFiles handle paths query fragments and duplicates`() {
        assertEquals(
            "image_01.png",
            HtmlSanitizer.normalizeFileName("  https://cdn.host/folder/image_01.png?size=lg#view  "),
        )
        assertEquals(
            listOf("a.jpg", "b.mp4", "c.png"),
            HtmlSanitizer.parseMediaFiles(" a.jpg , b.mp4, a.jpg, , c.png "),
        )
        assertEquals(emptyList(), HtmlSanitizer.parseMediaFiles("   "))
    }

    @Test
    fun `collectMediaFiles combines DB fields and HTML media while skipping external links`() {
        val q = Question(
            id = 1L,
            question = """
                <p>Stem <img src="assets/stem.png?w=100"></p>
                <video><source src="media/heart.mp4"></video>
                <a href="https://example.com/ignore.png">Remote</a>
                <a href="docs/diagram.webp#zoom">Local Link</a>
            """.trimIndent(),
            explanation = """<p>Exp <img src="file:///media/exp.jpg"></p>""",
            corrAns = 1,
            title = null,
            mediaName = "folder/primary.jpg",
            otherMedias = "extra1.png, extra2.mp3, extra1.png",
            pplTaken = null,
            corrTaken = null,
            subId = null,
            sysId = null,
        )

        val collected = HtmlSanitizer.collectMediaFiles(q)

        assertEquals(
            listOf("primary.jpg", "extra1.png", "extra2.mp3", "stem.png", "exp.jpg", "heart.mp4", "diagram.webp"),
            collected,
        )
    }
}
