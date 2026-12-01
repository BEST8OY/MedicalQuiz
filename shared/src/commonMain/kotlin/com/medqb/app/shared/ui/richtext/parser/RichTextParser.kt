package com.medqb.app.shared.ui.richtext.parser

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.ui.richtext.RichTextBlock
import com.medqb.app.shared.ui.richtext.RichTextPalette
import com.medqb.app.shared.ui.richtext.extractMediaRef
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlHandler
import com.mohamedrejeb.ksoup.html.parser.KsoupHtmlParser

/**
 * Parser for converting HTML to RichTextBlock elements.
 *
 * This parser handles nested HTML structures, inline styles, tables with rowspan/colspan,
 * tooltips, media elements, and various semantic class markers.
 */
internal object RichTextParser {

    /**
     * Parses HTML string into a list of RichTextBlock elements.
     *
     * @param html The HTML content to parse
     * @param palette Color palette for styling
     * @param showSelectedHighlight Whether to apply visual highlighting to selected elements
     * @return List of parsed RichTextBlock elements
     */
    fun parse(
        html: String,
        palette: RichTextPalette,
        showSelectedHighlight: Boolean
    ): List<RichTextBlock> {
        val handler = RichTextHandler(palette, showSelectedHighlight)
        val parser = KsoupHtmlParser(handler = handler)
        parser.write(html)
        parser.end()
        return handler.blocks
    }
}

/**
 * HTML handler that builds a DOM tree from parsed HTML.
 */
private class RichTextHandler(
    private val palette: RichTextPalette,
    private val showSelectedHighlight: Boolean
) : KsoupHtmlHandler {

    val blocks = mutableListOf<RichTextBlock>()
    private var currentElement: KsoupElement? = null
    private val rootElements = mutableListOf<KsoupNode>()

    override fun onOpenTag(name: String, attributes: Map<String, String>, isImplied: Boolean) {
        // Decode HTML entities in attribute values
        val decodedAttributes = attributes.mapValues { (_, value) ->
            HtmlEntities.decode(value).replaceWindows1252C1Controls()
        }
        val newElement = KsoupElement(name, decodedAttributes, currentElement)
        if (currentElement == null) {
            rootElements.add(newElement)
        } else {
            currentElement?.children?.add(newElement)
        }
        currentElement = newElement
    }

    override fun onText(text: String) {
        if (text.isEmpty()) return
        // Decode HTML entities like &#39; to ' and &amp; to &
        val decodedText = HtmlEntities.decode(text).replaceWindows1252C1Controls()
        val textNode = KsoupTextNode(decodedText, currentElement)
        if (currentElement == null) {
            rootElements.add(textNode)
        } else {
            currentElement?.children?.add(textNode)
        }
    }

    private companion object {
        val STRUCTURAL_BOUNDARY_TAGS = setOf(
            "table", "thead", "tbody", "tfoot", "tr", "td", "th", "ul", "ol", "li"
        )
    }

    override fun onCloseTag(name: String, isImplied: Boolean) {
        val isStructuralClose = name.lowercase() in STRUCTURAL_BOUNDARY_TAGS
        var cursor = currentElement
        while (cursor != null) {
            if (cursor.tagName.equals(name, ignoreCase = true)) {
                currentElement = cursor.parent
                return
            }
            if (!isStructuralClose && cursor.tagName.lowercase() in STRUCTURAL_BOUNDARY_TAGS) {
                return
            }
            cursor = cursor.parent
        }
    }

    override fun onEnd() {
        val domParser = RichTextDomParser(palette, showSelectedHighlight)
        blocks.addAll(domParser.parse(rootElements))
    }
}

/**
 * DOM parser that converts KsoupNode trees into RichTextBlock elements.
 */
private class RichTextDomParser(
    private val palette: RichTextPalette,
    private val showSelectedHighlight: Boolean
) {
    private val tableParser = RichTextTableParser(palette, showSelectedHighlight)

    data class InheritedStyles(val textAlign: TextAlign? = null)

    fun parse(
        nodes: List<KsoupNode>,
        inheritedStyles: InheritedStyles = InheritedStyles(),
        depth: Int = 0
    ): List<RichTextBlock> {
        // Prevent stack overflow from deeply nested or malicious HTML
        if (depth >= RichTextParserConfig.MAX_RECURSION_DEPTH) {
            RichTextParserLogger.log("Maximum recursion depth reached at $depth levels")
            return emptyList()
        }

        val blocks = mutableListOf<RichTextBlock>()
        val inlineNodes = mutableListOf<KsoupNode>()

        fun flushInlineParagraph() {
            if (inlineNodes.isEmpty()) return
            val nestedMedia = mutableListOf<RichTextBlock.Media>()
            inlineNodes.forEach { collectNestedMedia(it, inheritedStyles.textAlign, nestedMedia) }
            val builder = TrackedAnnotatedBuilder()
            builder.appendNodes(inlineNodes, InlineStyle(), palette, showSelectedHighlight)
            inlineNodes.clear()
            val trimmed = builder.toAnnotatedString().trim()
            if (trimmed.text.isNotBlank()) {
                blocks += RichTextBlock.Paragraph(
                    text = trimmed,
                    textAlign = inheritedStyles.textAlign ?: TextAlign.Start
                )
            }
            blocks += nestedMedia
        }

        nodes.forEach { node ->
            when (node) {
                is KsoupTextNode -> {
                    inlineNodes.add(node)
                }
                is KsoupElement -> {
                    val tag = node.tagName.lowercase()
                    if (RichTextParserConfig.ignoredTagNames.contains(tag)) return@forEach

                    val elementTextAlign = node.parseTextAlign()
                    val currentTextAlign = elementTextAlign ?: inheritedStyles.textAlign
                    val nextStyles = inheritedStyles.copy(textAlign = currentTextAlign)

                    when (tag) {
                        "p" -> {
                            flushInlineParagraph()
                            handleParagraph(node, blocks, nextStyles, depth)
                        }
                        "h1", "h2", "h3", "h4", "h5", "h6" -> {
                            flushInlineParagraph()
                            val level = tag.removePrefix("h").toIntOrNull() ?: 6
                            buildAnnotatedBlock(node, palette, showSelectedHighlight)?.let { heading ->
                                if (heading.text.isNotBlank()) {
                                    blocks += RichTextBlock.Heading(
                                        level = level,
                                        text = heading,
                                        textAlign = currentTextAlign ?: TextAlign.Start
                                    )
                                }
                            }
                        }
                        "ul", "ol" -> {
                            flushInlineParagraph()
                            val isOrdered = tag == "ol"
                            val start = if (isOrdered) node.attr("start").toIntOrNull() ?: 1 else 1
                            val items = mutableListOf<AnnotatedString>()
                            val listMedia = mutableListOf<RichTextBlock.Media>()

                            node.children.forEach { child ->
                                if (child !is KsoupElement) return@forEach
                                when (child.tagName.lowercase()) {
                                    "li" -> {
                                        collectNestedMedia(child, currentTextAlign, listMedia)
                                        buildAnnotatedBlock(child, palette, showSelectedHighlight, initialListDepth = 1)?.let { items += it }
                                    }
                                    "ul", "ol" -> {
                                        collectNestedMedia(child, currentTextAlign, listMedia)
                                        val nestedBuilder = TrackedAnnotatedBuilder()
                                        val baseStyle = InlineStyle().applyClassStyles(child.classNames(), palette, showSelectedHighlight)
                                        nestedBuilder.appendNode(child, baseStyle, palette, showSelectedHighlight, listDepth = 1)
                                        val builtNested = nestedBuilder.toAnnotatedString()
                                        val startIdx = builtNested.text.indexOfFirst { it != '\n' }
                                        val nestedText = if (startIdx == -1) {
                                            AnnotatedString("")
                                        } else {
                                            builtNested.subSequence(startIdx, builtNested.length).trimEnd()
                                        }
                                        if (nestedText.text.isNotBlank()) {
                                            if (items.isNotEmpty()) {
                                                val last = items.removeAt(items.lastIndex)
                                                items += buildAnnotatedString {
                                                    append(last)
                                                    append("\n")
                                                    append(nestedText)
                                                }
                                            } else {
                                                items += nestedText
                                            }
                                        }
                                    }
                                }
                            }

                            if (items.isNotEmpty()) {
                                blocks += if (isOrdered) {
                                    RichTextBlock.OrderedList(items, start)
                                } else {
                                    RichTextBlock.BulletList(items)
                                }
                            }
                            blocks += listMedia
                        }
                        "hr" -> {
                            flushInlineParagraph()
                            blocks += RichTextBlock.Divider
                        }
                        "pre" -> {
                            flushInlineParagraph()
                            val codeText = node.text().trim()
                            if (codeText.isNotEmpty()) blocks += RichTextBlock.CodeBlock(codeText)
                        }
                        "table" -> {
                            flushInlineParagraph()
                            tableParser.parseTable(node)?.let(blocks::add)
                        }
                        "div", "section", "article", "blockquote" -> {
                            flushInlineParagraph()
                            blocks += parse(node.children, nextStyles, depth + 1)
                        }
                        "img" -> {
                            flushInlineParagraph()
                            parseMediaElement(node, currentTextAlign)?.let(blocks::add)
                        }
                        else -> {
                            inlineNodes.add(node)
                        }
                    }
                }
            }
        }

        flushInlineParagraph()

        return blocks
    }

    private fun handleParagraph(
        node: KsoupElement,
        blocks: MutableList<RichTextBlock>,
        inheritedStyles: InheritedStyles,
        depth: Int
    ) {
        val inlineNodes = mutableListOf<KsoupNode>()
        val mediaElements = mutableListOf<KsoupElement>()
        val paragraphAlignment = node.parseTextAlign() ?: inheritedStyles.textAlign
        val paragraphBaseStyle = InlineStyle().applyClassStyles(node.classNames(), palette, showSelectedHighlight)
        val nestedInheritedStyles = inheritedStyles.copy(textAlign = paragraphAlignment)

        fun flushInlineParagraph() {
            if (inlineNodes.isEmpty()) return
            inlineNodes.forEach { collectNestedMediaElements(it, mediaElements) }
            val builder = TrackedAnnotatedBuilder()
            builder.appendNodes(inlineNodes, paragraphBaseStyle, palette, showSelectedHighlight)
            inlineNodes.clear()
            val trimmed = builder.toAnnotatedString().trim()
            if (trimmed.text.isNotBlank()) {
                blocks += RichTextBlock.Paragraph(
                    text = trimmed,
                    textAlign = paragraphAlignment ?: TextAlign.Start
                )
            }
        }

        node.children.forEach { child ->
            when {
                child is KsoupElement && child.tagName.equals("img", ignoreCase = true) -> {
                    mediaElements.add(child)
                }
                child is KsoupElement && child.isBlockLikeChild() -> {
                    flushInlineParagraph()
                    blocks.addAll(parse(listOf(child), nestedInheritedStyles, depth + 1))
                }
                else -> inlineNodes.add(child)
            }
        }

        flushInlineParagraph()

        mediaElements.forEach { image ->
            parseMediaElement(image, paragraphAlignment)?.let(blocks::add)
        }
    }

    private fun collectNestedMedia(
        node: KsoupNode,
        inheritedTextAlign: TextAlign?,
        outBlocks: MutableList<RichTextBlock.Media>
    ) {
        if (node !is KsoupElement) return
        if (node.tagName.equals("img", ignoreCase = true)) {
            parseMediaElement(node, inheritedTextAlign)?.let(outBlocks::add)
            return
        }
        val nextAlign = node.parseTextAlign() ?: inheritedTextAlign
        node.children.forEach { child ->
            collectNestedMedia(child, nextAlign, outBlocks)
        }
    }

    private fun collectNestedMediaElements(
        node: KsoupNode,
        outElements: MutableList<KsoupElement>
    ) {
        if (node !is KsoupElement) return
        if (node.tagName.equals("img", ignoreCase = true)) {
            outElements.add(node)
            return
        }
        node.children.forEach { child ->
            collectNestedMediaElements(child, outElements)
        }
    }

    private fun KsoupElement.isBlockLikeChild(): Boolean {
        val tag = tagName.lowercase()
        return RichTextParserConfig.blockLevelChildTags.contains(tag)
    }

    private fun parseMediaElement(element: KsoupElement, inheritedTextAlign: TextAlign? = null): RichTextBlock.Media? {
        val source = element.attr("src").takeIf { it.isNotBlank() } ?: return null
        val description = element.attr("alt").takeIf { it.isNotBlank() }
            ?: element.attr("title").takeIf { it.isNotBlank() }
        val width = CssParser.parseWidth(element.attr("width"), element.attr("style"))?.toInt()
        val alignment = when (element.attr("align").lowercase()) {
            "center" -> TextAlign.Center
            "right" -> TextAlign.End
            else -> inheritedTextAlign ?: TextAlign.Start
        }
        val mediaRef = element.attr("data-filename").takeIf { it.isNotBlank() } ?: extractMediaRef(source)

        return RichTextBlock.Media(
            source = source,
            mediaRef = mediaRef,
            description = description,
            width = width,
            alignment = alignment
        )
    }
}

/**
 * Simple logger for RichTextParser debugging.
 */
internal object RichTextParserLogger {
    var isEnabled: Boolean = false

    fun log(message: String) {
        if (isEnabled) {
            Logger.d("RichTextParser", message)
        }
    }
}
