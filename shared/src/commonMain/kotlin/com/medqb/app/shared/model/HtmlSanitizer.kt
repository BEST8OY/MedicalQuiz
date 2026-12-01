package com.medqb.app.shared.model

/**
 * Pure Kotlin HTML sanitization, normalization, and media reference extraction utilities.
 */
object HtmlSanitizer {
    private const val MEDIA_URI_PREFIX = "file:///media/"

    // Regex patterns
    private val STYLE_REGEX = Regex("<style[\\s\\S]*?</style>", setOf(RegexOption.IGNORE_CASE))
    private val SCRIPT_REGEX = Regex("<script[\\s\\S]*?</script>", setOf(RegexOption.IGNORE_CASE))
    private val ITS_ELIMINATED_SPAN_REGEX = Regex("""<span[^>]*id=['"]elim\d+['"][^>]*>[\s\S]*?</span>""", RegexOption.IGNORE_CASE)
    private val ITS_EVENT_HANDLER_ATTR_REGEX = Regex("""\s*(?:onerror|ondragstart|onselectstart|draggable|unselectable|strikeout)\s*=\s*(['"][^'"]*['"]|\S+)""", RegexOption.IGNORE_CASE)
    private val MALFORMED_ATTR_REGEX = Regex("""/=["']?-?\d+["']?""")
    private val ITS_OPTION_OPEN_REGEX = Regex("""^(\s*<span[^>]*class=['"][^'"]*(?:its-item-td|ITSMCOptionTextCell|ITSMCOptionText)[^'"]*['"][^>]*>\s*)+""", RegexOption.IGNORE_CASE)
    private val ITS_OPTION_CLOSE_REGEX = Regex("""(\s*</span>\s*)+$""", RegexOption.IGNORE_CASE)
    private val IMG_TAG_REGEX = Regex("""<img([^>]*)\s+src=['\"]([^'\"]+)['\"]""", setOf(RegexOption.IGNORE_CASE))
    private val ANCHOR_TAG_REGEX = Regex("""<a([^>]*?)href=([\"'])([^\"']+)\2([^>]*)>""", setOf(RegexOption.IGNORE_CASE))
    private val MEDIA_LINK_REGEX = Regex("""(?i).*\.(jpg|jpeg|png|gif|bmp|webp|mp4|avi|mkv|mov|webm|3gp|mp3|wav|ogg|m4a|aac|flac)(?:$|[?#]).*""")
    private val GENERIC_SRC_REGEX = Regex("""src=\s*['\"]([^'\"]+)['\"]""", setOf(RegexOption.IGNORE_CASE))
    private val CLASS_ATTR_CAPTURE_REGEX = Regex("""class=(['"])(.*?)\1""", RegexOption.IGNORE_CASE)
    private val KEY_INFO_CLASS_REGEX = Regex("""class\s*=\s*['"][^'"]*\bselected\b[^'"]*['"]""", RegexOption.IGNORE_CASE)
    private val BLOCK_ELEMENT_REGEX = Regex("^<(p|div|h[1-6]|li|td|th|blockquote|table)[^>]*>", RegexOption.IGNORE_CASE)
    private val HTML_TAG_REGEX = Regex("<\\w+[^>]*?>")

    fun hasKeyInfo(html: String?): Boolean {
        if (html.isNullOrBlank()) return false
        return html.contains("selected", ignoreCase = true) && KEY_INFO_CLASS_REGEX.containsMatchIn(html)
    }

    fun collectMediaFiles(question: Question): List<String> {
        val media = mutableSetOf<String>()

        // DB field references
        question.mediaName?.takeIf { it.isNotBlank() }?.let { media.add(normalizeFileName(it)) }
        parseMediaFiles(question.otherMedias).forEach { media.add(normalizeFileName(it)) }

        // HTML references in question body/explanation
        val combined = question.question + " " + question.explanation

        // Helper: add if valid
        fun addCandidate(candidate: String?) {
            if (candidate.isNullOrBlank()) return
            val normalized = normalizeFileName(candidate)
            if (normalized.isNotBlank()) media.add(normalized)
        }

        // Extract img src attributes
        IMG_TAG_REGEX.findAll(combined).forEach { match ->
            addCandidate(match.groupValues[2])
        }

        // Extract generic src attributes (video/source/audio)
        GENERIC_SRC_REGEX.findAll(combined).forEach { match ->
            val src = match.groupValues[1]
            if (!isSpecialProtocol(src)) addCandidate(src)
        }

        // Extract anchors that point to media links
        ANCHOR_TAG_REGEX.findAll(combined).forEach { match ->
            val href = match.groupValues[3]
            if (MEDIA_LINK_REGEX.containsMatchIn(href) && !isSpecialProtocol(href)) addCandidate(href)
        }

        return media.toList()
    }

    fun normalizeAnswerHtml(html: String?): String {
        val trimmed = html?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        val withoutScripts = removeScriptArtifacts(trimmed)
        val cleaned = cleanNbmeArtifacts(withoutScripts).trim()
        val unwrapped = unwrapItsOptionWrappers(cleaned).trim()
        if (unwrapped.isEmpty()) return ""
        // Check if already wrapped in a block element (including table) - if not, wrap in <p>
        return if (BLOCK_ELEMENT_REGEX.containsMatchIn(unwrapped)) {
            unwrapped
        } else {
            "<p>$unwrapped</p>"
        }
    }

    fun normalizeFileName(urlOrName: String): String = urlOrName
        .substringAfterLast('/')
        .substringBefore('?')
        .substringBefore('#')
        .trim()

    fun sanitizeForRichText(html: String): String {
        if (html.isBlank()) return ""
        val withoutScripts = removeScriptArtifacts(html)
        val withoutStyles = removeStyleArtifacts(withoutScripts)
        val cleanedNbme = cleanNbmeArtifacts(withoutStyles)
        val withNormalizedImages = rewriteImageSources(cleanedNbme)
        val rewritten = rewriteAnchorTags(withNormalizedImages)
        return ensureHtmlStructure(rewritten.trim())
    }

    private fun removeScriptArtifacts(html: String): String = html
        .replace(SCRIPT_REGEX, "")

    private fun cleanNbmeArtifacts(html: String): String = html
        .replace(ITS_ELIMINATED_SPAN_REGEX, "")
        .replace(ITS_EVENT_HANDLER_ATTR_REGEX, "")
        .replace(MALFORMED_ATTR_REGEX, "")

    private fun unwrapItsOptionWrappers(html: String): String {
        val withoutOpen = html.replace(ITS_OPTION_OPEN_REGEX, "")
        return withoutOpen.replace(ITS_OPTION_CLOSE_REGEX, "")
    }

    private fun removeStyleArtifacts(html: String): String = html
        .replace(STYLE_REGEX, "")

    private fun rewriteImageSources(html: String): String = html.replace(IMG_TAG_REGEX) { match ->
        val attrs = match.groupValues[1]
        val src = match.groupValues[2]
        "<img$attrs src=\"${mediaFileUriFromSource(src)}\""
    }

    private fun rewriteAnchorTags(html: String): String = html.replace(ANCHOR_TAG_REGEX) { match ->
        val before = match.groupValues[1]
        val quote = match.groupValues[2]
        val href = match.groupValues[3]
        val after = match.groupValues[4]
        val newHref = rewriteAnchorHref(href)

        val (finalBefore, finalAfter) = if (newHref.startsWith(MEDIA_URI_PREFIX) || newHref.startsWith("media://")) {
            ensureMetalinkClass(before, after)
        } else {
            before to after
        }

        "<a$finalBefore href=$quote$newHref$quote$finalAfter>"
    }

    private fun ensureMetalinkClass(before: String, after: String): Pair<String, String> {
        var updatedBefore = before
        var updatedAfter = after
        when {
            CLASS_ATTR_CAPTURE_REGEX.containsMatchIn(updatedBefore) -> updatedBefore = appendMetalinkClass(updatedBefore)
            CLASS_ATTR_CAPTURE_REGEX.containsMatchIn(updatedAfter) -> updatedAfter = appendMetalinkClass(updatedAfter)
            else -> updatedBefore += " class=\"metalink\""
        }
        return updatedBefore to updatedAfter
    }

    private fun appendMetalinkClass(target: String): String = CLASS_ATTR_CAPTURE_REGEX.replace(target) { match ->
        val quote = match.groupValues[1]
        val classes = match.groupValues[2]
        val normalized = if (classes.contains("metalink")) classes else "$classes metalink"
        "class=$quote$normalized$quote"
    }

    private fun mediaFileUriFromSource(source: String): String {
        val fileName = normalizeFileName(source)
        return "$MEDIA_URI_PREFIX$fileName"
    }

    private fun rewriteAnchorHref(href: String): String {
        val lower = href.lowercase()
        if (isSpecialProtocol(href)) return href
        if (lower.startsWith("media://")) return mediaFileUriFromSource(href.substringAfter("media://"))
        if (href.contains("/media/") && !lower.startsWith("file://")) {
            return if (href.startsWith("/")) "file://$href" else "file:///$href"
        }
        if (MEDIA_LINK_REGEX.containsMatchIn(href)) {
            return mediaFileUriFromSource(href)
        }
        return href
    }

    private fun isSpecialProtocol(url: String): Boolean {
        val lower = url.lowercase()
        return lower.startsWith("http:") || lower.startsWith("https:") || lower.startsWith("mailto:") || lower.startsWith("data:") || lower.startsWith("javascript:")
    }

    fun parseMediaFiles(mediaString: String?): List<String> {
        if (mediaString.isNullOrBlank()) return emptyList()
        return mediaString.split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    private fun ensureHtmlStructure(input: String): String {
        if (input.isBlank() || HTML_TAG_REGEX.containsMatchIn(input)) return input

        val normalizedNewlines = input.replace("\r\n", "\n")
        val paragraphs = normalizedNewlines.split(Regex("\n{2,}"))
            .mapNotNull { paragraph ->
                val content = paragraph.trim()
                if (content.isEmpty()) null else {
                    val withLineBreaks = content.replace("\n", "<br />")
                    "<p>$withLineBreaks</p>"
                }
            }

        return if (paragraphs.isEmpty()) "" else paragraphs.joinToString(separator = "")
    }
}
