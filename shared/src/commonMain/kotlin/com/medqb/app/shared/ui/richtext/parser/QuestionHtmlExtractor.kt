package com.medqb.app.shared.ui.richtext.parser

import com.medqb.app.shared.model.HtmlSanitizer
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlHandler
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlParser

data class QuestionHtmlParts(
    val contentHtml: String,
    val hintHtml: String?
)

/**
 * Splits sanitized question HTML into main body content and optional extracted hint HTML.
 */
object QuestionHtmlExtractor {

    fun extractQuestionHtmlParts(rawHtml: String?): QuestionHtmlParts {
        if (rawHtml.isNullOrBlank()) return QuestionHtmlParts("", null)

        val sanitized = HtmlSanitizer.sanitizeForRichText(rawHtml)
        val handler = HintExtractionHandler()
        val parser = KsoupHtmlParser(handler)
        parser.write(sanitized)
        parser.end()

        return QuestionHtmlParts(
            contentHtml = handler.contentBuilder.toString().trim(),
            hintHtml = handler.hintBuilder.toString().trim().takeIf { it.isNotEmpty() }
        )
    }

    private class HintExtractionHandler : KsoupHtmlHandler {
        val contentBuilder = StringBuilder()
        val hintBuilder = StringBuilder()
        private var inHintDiv = false
        private var hintDivDepth = 0
        private var skipDepth = 0

        private val VOID_TAGS = setOf(
            "br", "hr", "img", "input", "meta", "link", "area", "base", "col", "embed", "param", "source", "track", "wbr"
        )

        private fun appendAttributes(attributes: Map<String, String>, builder: StringBuilder) {
            attributes.forEach { (k, v) ->
                // Escape double quotes to &quot; to ensure valid HTML attribute syntax
                val escaped = v.replace("\"", "&quot;")
                builder.append(" $k=\"$escaped\"")
            }
        }

        override fun onOpenTag(name: String, attributes: Map<String, String>, isImplied: Boolean) {
            if (skipDepth > 0) {
                skipDepth++
                return
            }

            if (attributes["id"] == "hintdiv") {
                inHintDiv = true
                hintDivDepth = 1
                return
            }

            if (name.equals("button", ignoreCase = true) && attributes["onclick"]?.contains("hintdiv", ignoreCase = true) == true) {
                skipDepth = 1
                return
            }

            // Remove onclick handlers that toggle hint
            val filteredAttrs = attributes.filterNot { (k, v) ->
                k.equals("onclick", ignoreCase = true) && v.contains("hintdiv")
            }

            if (inHintDiv) {
                if (name.equals("div", ignoreCase = true)) hintDivDepth++
                hintBuilder.append("<$name")
                appendAttributes(filteredAttrs, hintBuilder)
                hintBuilder.append(">")
            } else {
                contentBuilder.append("<$name")
                appendAttributes(filteredAttrs, contentBuilder)
                contentBuilder.append(">")
            }
        }

        override fun onText(text: String) {
            if (skipDepth > 0) return
            if (inHintDiv) {
                hintBuilder.append(text)
            } else {
                contentBuilder.append(text)
            }
        }

        override fun onCloseTag(name: String, isImplied: Boolean) {
            if (skipDepth > 0) {
                skipDepth--
                return
            }

            val lowerName = name.lowercase()
            // Do not emit closing tags for HTML void elements (e.g. </br>, </img>, </hr>)
            if (lowerName in VOID_TAGS) return

            if (inHintDiv) {
                if (lowerName == "div") {
                    hintDivDepth--
                    if (hintDivDepth == 0) {
                        inHintDiv = false
                        return
                    }
                }
                hintBuilder.append("</$name>")
            } else {
                contentBuilder.append("</$name>")
            }
        }

        override fun onEnd() {
            // No-op
        }
    }
}
