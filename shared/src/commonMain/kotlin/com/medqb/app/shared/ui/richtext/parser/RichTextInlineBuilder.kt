package com.medqb.app.shared.ui.richtext.parser

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.medqb.app.shared.ui.richtext.RichTextPalette

internal class TrackedAnnotatedBuilder(
    val builder: AnnotatedString.Builder = AnnotatedString.Builder()
) {
    var length: Int = 0
        private set
    var lastChar: Char? = null
        private set

    fun append(text: String) {
        if (text.isEmpty()) return
        builder.append(text)
        length += text.length
        lastChar = text[text.length - 1]
    }

    fun endsWithNewline(): Boolean = length > 0 && lastChar == '\n'

    fun endsWithCollapsibleWhitespace(): Boolean =
        length > 0 && (lastChar?.let { it.isWhitespace() && it != '\u00A0' } == true)

    fun appendStyled(
        text: String,
        style: InlineStyle,
        palette: RichTextPalette
    ) {
        if (text.isEmpty()) return
        val displayText = if (style.preserveWhitespace) text.replace(' ', '\u00A0') else text
        val spanStyle = style.toSpanStyle(palette)
        if (style.link != null) {
            builder.pushStringAnnotation(tag = "URL", annotation = style.link)
        }
        if (style.tooltip != null) {
            builder.pushStringAnnotation(tag = "TOOLTIP", annotation = style.tooltip)
        }
        builder.withStyle(spanStyle) {
            builder.append(displayText)
        }
        if (style.tooltip != null) {
            builder.pop()
        }
        if (style.link != null) {
            builder.pop()
        }
        length += displayText.length
        lastChar = displayText[displayText.length - 1]
    }

    fun toAnnotatedString(): AnnotatedString = builder.toAnnotatedString()
}

internal fun buildAnnotatedBlock(
    element: KsoupElement,
    palette: RichTextPalette,
    showSelectedHighlight: Boolean,
    initialListDepth: Int = 0
): AnnotatedString? {
    val baseStyle = InlineStyle().applyClassStyles(element.classNames(), palette, showSelectedHighlight)
    val builder = TrackedAnnotatedBuilder()
    if (element.tagName.equals("a", ignoreCase = true)) {
        builder.appendNode(element, baseStyle, palette, showSelectedHighlight, initialListDepth)
    } else {
        builder.appendNodes(element.children, baseStyle, palette, showSelectedHighlight, initialListDepth)
    }
    // Trim leading/trailing whitespace while preserving annotations
    val trimmed = builder.toAnnotatedString().trim()
    return trimmed.takeIf { it.text.isNotBlank() }
}

internal fun KsoupElement.parseTextAlign(): TextAlign? {
    return CssParser.parseTextAlign(attr("align"), attr("style"))
}

/**
 * Trims leading and trailing whitespace from an AnnotatedString while preserving annotations.
 */
internal fun AnnotatedString.trim(): AnnotatedString {
    val text = this.text
    val start = text.indexOfFirst { !it.isWhitespaceCollapsible() }
    if (start == -1) return AnnotatedString("")
    val end = text.indexOfLast { !it.isWhitespaceCollapsible() } + 1
    if (start == 0 && end == text.length) return this
    return this.subSequence(start, end)
}

internal fun AnnotatedString.trimEnd(): AnnotatedString {
    val text = this.text
    val end = text.indexOfLast { !it.isWhitespaceCollapsible() } + 1
    if (end <= 0) return AnnotatedString("")
    if (end == text.length) return this
    return this.subSequence(0, end)
}

internal fun TrackedAnnotatedBuilder.appendNodes(
    nodes: List<KsoupNode>,
    style: InlineStyle,
    palette: RichTextPalette,
    showSelectedHighlight: Boolean,
    listDepth: Int = 0
) {
    nodes.forEach { node -> appendNode(node, style, palette, showSelectedHighlight, listDepth) }
}

internal fun TrackedAnnotatedBuilder.appendNode(
    node: KsoupNode,
    style: InlineStyle,
    palette: RichTextPalette,
    showSelectedHighlight: Boolean,
    listDepth: Int = 0
) {
    when (node) {
        is KsoupTextNode -> {
            appendCollapsedText(node.text, style, palette)
        }
        is KsoupElement -> {
            if (TooltipParser.isTooltipContentNode(node)) return
            val tag = node.tagName.lowercase()
            if (RichTextParserConfig.ignoredTagNames.contains(tag)) return

            if (tag == "br") {
                append("\n")
                return
            }

            // Check if this is a block-level element
            val isBlockTag = (tag == "p" || RichTextParserConfig.blockLevelChildTags.contains(tag)) && tag != "li"
            if (isBlockTag && length > 0 && !endsWithNewline()) {
                append("\n")
            }

            // Calculate new list depth when entering/exiting list elements
            val newListDepth = when (tag) {
                "ul", "ol" -> listDepth + 1
                else -> listDepth
            }

            if (tag == "li") {
                val parent = node.parent
                val prefix = if (length == 0 || endsWithNewline()) "" else "\n"

                // Add indentation for nested lists (2 spaces per level beyond the first)
                val indent = if (listDepth > 1) "  ".repeat(listDepth - 1) else ""

                // Determine bullet style based on list type and depth
                val bullet = if (parent != null && parent.tagName.equals("ol", ignoreCase = true)) {
                    val index = parent.children
                        .filter { it is KsoupElement && it.tagName.equals("li", ignoreCase = true) }
                        .indexOf(node)
                    "${index + 1}. "
                } else {
                    when (listDepth) {
                        1 -> "• "
                        2 -> "◦ "  // Circle bullet for nested
                        else -> "▪ "  // Square bullet for deeper nesting
                    }
                }

                append("$prefix$indent$bullet")
            }

            var nextStyle = when (tag) {
                "strong", "b" -> style.copy(bold = true)
                "em", "i" -> style.copy(italic = true)
                "u" -> style.copy(underline = true)
                "code" -> style.copy(monospace = true)
                "sup" -> style.copy(superscript = true)
                "sub" -> style.copy(subscript = true)
                "a" -> {
                    val href = node.attr("href").trim().takeUnless { hrefValue ->
                        hrefValue.isEmpty() || hrefValue == "#" || hrefValue.startsWith("javascript", ignoreCase = true)
                    }
                    if (href != null) {
                        val normalizedHref = href
                            .substringBefore('#')
                            .substringBefore('?')
                            .trim()
                        val isHtmlLink = normalizedHref.endsWith(".html", ignoreCase = true) ||
                            normalizedHref.endsWith(".htm", ignoreCase = true)
                        if (isHtmlLink) style.copy(link = href, italic = true) else style.copy(link = href)
                    } else {
                        style
                    }
                }
                else -> style
            }

            nextStyle = nextStyle.applyClassStyles(node.classNames(), palette, showSelectedHighlight)
            val styleAttr = node.attr("style")
            if (styleAttr.isNotBlank()) {
                if (CssParser.isSuperscript(styleAttr)) {
                    nextStyle = nextStyle.copy(superscript = true)
                } else if (CssParser.isSubscript(styleAttr)) {
                    nextStyle = nextStyle.copy(subscript = true)
                }
                if (CssParser.isBoldStyle(styleAttr)) {
                    nextStyle = nextStyle.copy(bold = true)
                }
            }
            TooltipParser.extractTooltipText(node)?.let { tooltip ->
                nextStyle = nextStyle.copy(tooltip = tooltip)
            }

            // Pass the updated list depth when processing children.
            // Skip inter-item whitespace text nodes directly inside <ul>/<ol> so they
            // don't produce phantom blank lines before nested <li> bullets.
            val childrenToAppend = if (tag == "ul" || tag == "ol") {
                node.children.filter { child ->
                    child !is KsoupTextNode || child.text.any { !it.isWhitespaceCollapsible() }
                }
            } else {
                node.children
            }
            appendNodes(childrenToAppend, nextStyle, palette, showSelectedHighlight, newListDepth)

            if (isBlockTag && length > 0 && !endsWithNewline()) {
                append("\n")
            }
        }
    }
}

internal fun Char.isWhitespaceCollapsible(): Boolean {
    return this.isWhitespace() && this != '\u00A0'
}

internal fun TrackedAnnotatedBuilder.appendCollapsedText(
    text: String,
    style: InlineStyle,
    palette: RichTextPalette
) {
    if (text.isEmpty()) return

    if (style.preserveWhitespace) {
        appendStyled(text, style, palette)
        return
    }

    var builderEndsWithWhitespace = endsWithCollapsibleWhitespace()

    val collapsed = StringBuilder()
    for (i in text.indices) {
        val char = text[i]
        if (char.isWhitespaceCollapsible()) {
            if (!builderEndsWithWhitespace) {
                collapsed.append(' ')
                builderEndsWithWhitespace = true
            }
        } else {
            collapsed.append(char)
            builderEndsWithWhitespace = false
        }
    }

    val collapsedStr = collapsed.toString()
    if (collapsedStr.isNotEmpty()) {
        appendStyled(collapsedStr, style, palette)
    }
}
