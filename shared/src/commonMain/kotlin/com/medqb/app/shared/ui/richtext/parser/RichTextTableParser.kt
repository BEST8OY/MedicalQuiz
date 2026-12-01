package com.medqb.app.shared.ui.richtext.parser

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.medqb.app.shared.ui.richtext.RichTextBlock
import com.medqb.app.shared.ui.richtext.RichTextPalette
import com.medqb.app.shared.ui.richtext.RichTextTableCell
import com.medqb.app.shared.ui.richtext.RichTextTableRow
import com.medqb.app.shared.ui.richtext.matchesAnyMarker

/**
 * Parses HTML `<table>` DOM subtrees into [RichTextBlock.Table] blocks.
 */
internal class RichTextTableParser(
    private val palette: RichTextPalette,
    private val showSelectedHighlight: Boolean
) {

    fun parseTable(element: KsoupElement): RichTextBlock.Table? {
        val descendantTables = mutableListOf<KsoupElement>()
        fun findTables(el: KsoupElement) {
            el.children.filterIsInstance<KsoupElement>().forEach { child ->
                if (child.tagName.equals("table", ignoreCase = true)) {
                    descendantTables.add(child)
                } else {
                    findTables(child)
                }
            }
        }
        findTables(element)

        if (descendantTables.size == 1) {
            val innerTable = descendantTables.first()
            val outerTextWithoutInner = element.textExcluding(innerTable).trim()
            if (outerTextWithoutInner.isEmpty()) {
                return parseTable(innerTable)
            }
        }

        val allRows = mutableListOf<KsoupElement>()

        fun collectRows(el: KsoupElement) {
            if (el.tagName.equals("tr", ignoreCase = true)) {
                allRows.add(el)
            } else {
                el.children.filterIsInstance<KsoupElement>().forEach { collectRows(it) }
            }
        }
        collectRows(element)

        if (allRows.isEmpty()) return null

        // Prevent memory exhaustion from excessively large tables
        if (allRows.size > RichTextParserConfig.MAX_TABLE_ROWS) {
            RichTextParserLogger.log("Table has ${allRows.size} rows, limiting to ${RichTextParserConfig.MAX_TABLE_ROWS}")
            while (allRows.size > RichTextParserConfig.MAX_TABLE_ROWS) {
                allRows.removeLast()
            }
        }

        val theadRows = mutableListOf<RichTextTableRow>()
        val bodyRows = mutableListOf<RichTextTableRow>()
        val activeRowspans = mutableListOf<Int>()

        allRows.forEachIndexed { index, tr ->
            var isHeaderContext = false
            var parent = tr.parent
            while (parent != null && parent != element) {
                if (parent.tagName.equals("thead", ignoreCase = true)) {
                    isHeaderContext = true
                    break
                }
                parent = parent.parent
            }

            val parsedRow = parseTableRow(tr, element, isHeaderContext, index == 0)
            val isAllBlank = parsedRow.cells.isNotEmpty() && parsedRow.cells.all { it.text.text.isBlank() }
            val hasActiveRowspanFromAbove = activeRowspans.any { it > 0 }
            val startsRowspan = parsedRow.cells.any { it.rowSpan > 1 }
            if (isAllBlank && !hasActiveRowspanFromAbove && !startsRowspan) {
                // Skip empty spacer rows only when no active rowspan crosses them
                return@forEachIndexed
            }

            for (i in activeRowspans.indices) {
                activeRowspans[i] = activeRowspans[i] - 1
            }
            activeRowspans.removeAll { it <= 0 }
            parsedRow.cells.forEach { cell ->
                if (cell.rowSpan > 1) {
                    activeRowspans.add(cell.rowSpan - 1)
                }
            }

            if (isHeaderContext) {
                theadRows.add(parsedRow)
            } else {
                bodyRows.add(parsedRow)
            }
        }

        val orderedRows = theadRows + bodyRows

        var columnCount = orderedRows
            .maxOfOrNull { row ->
                row.cells.sumOf { cell -> cell.columnSpan.coerceAtLeast(1) }
            } ?: 0

        if (columnCount == 0) return null

        // Prevent memory exhaustion from tables with too many columns
        if (columnCount > RichTextParserConfig.MAX_TABLE_COLUMNS) {
            RichTextParserLogger.log("Table has $columnCount columns, limiting to ${RichTextParserConfig.MAX_TABLE_COLUMNS}")
            columnCount = RichTextParserConfig.MAX_TABLE_COLUMNS
        }

        return RichTextBlock.Table(
            rows = orderedRows,
            columnCount = columnCount,
            classNames = element.classNames()
        )
    }

    private fun KsoupElement.textExcluding(excluded: KsoupElement): String {
        val sb = StringBuilder()
        fun appendText(node: KsoupNode) {
            when (node) {
                is KsoupTextNode -> sb.append(node.text)
                is KsoupElement -> {
                    if (node !== excluded) {
                        node.children.forEach { appendText(it) }
                    }
                }
            }
        }
        children.forEach { appendText(it) }
        return sb.toString()
    }

    private fun parseTableRow(
        row: KsoupElement,
        tableElement: KsoupElement,
        headerContext: Boolean,
        isFirstRow: Boolean
    ): RichTextTableRow {
        val cellElements = mutableListOf<KsoupElement>()

        fun collectCells(el: KsoupElement) {
            el.children.filterIsInstance<KsoupElement>().forEach { child ->
                val tag = child.tagName.lowercase()
                if (tag == "td" || tag == "th") {
                    cellElements.add(child)
                } else if (tag != "table") {
                    collectCells(child)
                }
            }
        }
        collectCells(row)

        val rowClasses = buildRowClassSet(row, tableElement)

        if (cellElements.isEmpty()) {
            val hasHeaderMarkers = headerContext ||
                row.classNames().matchesAnyMarker(RichTextParserConfig.headerRowClassMarkers) ||
                row.hasHeaderAttributeMarker()
            return RichTextTableRow(emptyList(), hasHeaderMarkers, rowClasses)
        }

        val cellInfos = cellElements.map { cell ->
            val classes = cell.classNames()
            val text = buildAnnotatedBlock(cell, palette, showSelectedHighlight) ?: AnnotatedString("")
            val columnSpan = cell.attr("colspan").toIntOrNull()?.coerceAtLeast(1) ?: 1
            val rowSpan = cell.attr("rowspan").toIntOrNull()?.coerceAtLeast(1) ?: 1
            val alignment = resolveCellAlignment(cell, classes)
            val width = CssParser.parseWidth(cell.attr("width"), cell.attr("style"))
            val paddingStart = CssParser.parsePaddingStart(cell.attr("style"))
            val hasHeaderTraits = cell.isHeaderCellCandidate(classes)

            CellInfo(
                text = text,
                rawText = cell.text().trim(),
                columnSpan = columnSpan,
                rowSpan = rowSpan,
                alignment = alignment,
                width = width,
                paddingStart = paddingStart,
                classNames = classes,
                hasHeaderTraits = hasHeaderTraits
            )
        }

        val isHeaderRow = isTableRowHeader(row, cellInfos, headerContext, isFirstRow)

        val cells = cellInfos.map { info ->
            RichTextTableCell(
                text = info.text,
                columnSpan = info.columnSpan,
                rowSpan = info.rowSpan,
                alignment = info.alignment,
                isHeader = isHeaderRow || info.hasHeaderTraits,
                classNames = info.classNames,
                width = info.width,
                paddingStart = info.paddingStart
            )
        }

        return RichTextTableRow(cells = cells, isHeader = isHeaderRow, classNames = rowClasses)
    }

    private fun isTableRowHeader(
        row: KsoupElement,
        cellInfos: List<CellInfo>,
        headerContext: Boolean,
        isFirstRow: Boolean
    ): Boolean {
        // Explicit header markers
        if (headerContext) return true
        if (row.classNames().matchesAnyMarker(RichTextParserConfig.headerRowClassMarkers)) return true
        if (row.hasHeaderAttributeMarker()) return true
        if (row.classNames().matchesAnyMarker(RichTextParserConfig.titleRowClassMarkers)) return true

        // All cells are marked as headers
        val allCellsHeader = cellInfos.all { it.hasHeaderTraits }
        if (allCellsHeader && cellInfos.isNotEmpty()) return true

        // Single-cell title row heuristic
        if (cellInfos.size == 1) {
            val info = cellInfos.first()
            val rawText = info.rawText.trim()
            val textLength = rawText.length
            val alphanumericCount = rawText.count { it.isLetterOrDigit() }
            val isMeaningfulTitle = textLength in 1..RichTextParserConfig.MAX_TITLE_LENGTH &&
                alphanumericCount > 0 &&
                alphanumericCount * 2 >= textLength

            if (isMeaningfulTitle) {
                val rowAlignment = row.parseTextAlign()
                val centerAligned = info.alignment == TextAlign.Center || rowAlignment == TextAlign.Center
                val rowHasTitleClass = row.classNames().matchesAnyMarker(RichTextParserConfig.titleRowClassMarkers)
                val rowHasHeaderAttrs = row.hasHeaderAttributeMarker()
                val emphasised = info.hasHeaderTraits || rowHasTitleClass || rowHasHeaderAttrs

                return (centerAligned || emphasised) && isFirstRow
            }
        }

        return false
    }

    private data class CellInfo(
        val text: AnnotatedString,
        val rawText: String,
        val columnSpan: Int,
        val rowSpan: Int,
        val alignment: TextAlign,
        val width: Float?,
        val paddingStart: Dp,
        val classNames: Set<String>,
        val hasHeaderTraits: Boolean
    )

    private fun buildRowClassSet(row: KsoupElement, tableElement: KsoupElement): Set<String> {
        val collected = LinkedHashSet<String>()
        fun addClasses(source: Set<String>) {
            source.forEach { if (it.isNotBlank()) collected += it }
        }
        addClasses(row.classNames())
        addClasses(row.ancestorClasses(tableElement))
        addClasses(tableElement.classNames())
        return collected
    }

    private fun KsoupElement.findAlignmentFromDescendants(
        remainingDepth: Int = RichTextParserConfig.ALIGNMENT_DESCENT_MAX_DEPTH
    ): TextAlign? {
        if (remainingDepth <= 0) return null
        children.forEach { child ->
            if (child is KsoupElement) {
                child.parseTextAlign()?.let { return it }
                val childClasses = child.classNames()
                if (childClasses.matchesAnyMarker(RichTextParserConfig.centerAlignmentClassMarkers)) {
                    return TextAlign.Center
                }
                if (childClasses.matchesAnyMarker(RichTextParserConfig.endAlignmentClassMarkers)) {
                    return TextAlign.End
                }
                child.findAlignmentFromDescendants(remainingDepth - 1)?.let { return it }
            }
        }
        return null
    }

    private fun resolveCellAlignment(cell: KsoupElement, classes: Set<String>): TextAlign {
        cell.parseTextAlign()?.let { return it }
        cell.findAlignmentFromDescendants()?.let { return it }
        if (classes.matchesAnyMarker(RichTextParserConfig.centerAlignmentClassMarkers)) return TextAlign.Center
        if (classes.matchesAnyMarker(RichTextParserConfig.endAlignmentClassMarkers)) return TextAlign.End
        return TextAlign.Start
    }

    private fun KsoupElement.isHeaderCellCandidate(classNames: Set<String>): Boolean {
        if (tagName.equals("th", ignoreCase = true)) return true
        if (classNames.matchesAnyMarker(RichTextParserConfig.headerCellClassMarkers)) return true
        if (hasHeaderAttributeMarker()) return true
        val scope = attr("scope")
        if (scope.equals("col", true) || scope.equals("colgroup", true) ||
            scope.equals("row", true) || scope.equals("rowgroup", true)) return true
        val role = attr("role")
        if (role.equals("columnheader", true) || role.equals("rowheader", true)) return true
        return false
    }

    private fun KsoupElement.hasHeaderAttributeMarker(): Boolean {
        RichTextParserConfig.headerRowAttributeNames.forEach { attrName ->
            val value = attr(attrName)
            if (value.isBlank()) return@forEach
            val normalizedValue = value.trim()
            val attrImpliesHeader = attrName.contains("header", true) ||
                attrName.contains("title", true) ||
                attrName.contains("caption", true) ||
                attrName.contains("heading", true)
            if (attrImpliesHeader) {
                if (normalizedValue.equals("false", true) || normalizedValue.equals("0")) return@forEach
                if (attrName.contains("title", true) || attrName.contains("caption", true) ||
                    attrName.contains("heading", true)) {
                    if (normalizedValue.isNotEmpty()) return true
                }
                if (normalizedValue.equals("true", true) || normalizedValue.equals("1") ||
                    normalizedValue.equals("yes", true)) return true
            }
            if (RichTextParserConfig.headerAttributeValues.any { candidate ->
                normalizedValue.contains(candidate, ignoreCase = true)
            }) {
                return true
            }
        }
        return false
    }
}
