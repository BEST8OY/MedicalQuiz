package com.medqb.app.shared.ui.richtext

import androidx.compose.ui.text.AnnotatedString
import com.medqb.app.shared.ui.richtext.parser.RichTextParserConfig
import kotlin.math.max

/** Maximum iterations per row to prevent infinite loops from malformed HTML */
private const val MAX_COLUMN_ITERATIONS = 500

internal data class AnchorHorizontalBounds(
    val leftX: Float,
    val widthPx: Float,
    val isLeftEdge: Boolean,
    val isRightEdge: Boolean,
)

internal fun computeAnchorHorizontalBounds(
    row: TableRenderedRow,
    cellIndex: Int,
    tableWidthPx: Float,
    insetSmPx: Float,
    columnWeights: List<Float>,
): AnchorHorizontalBounds {
    val totalColumnCount = columnWeights.size
    val weights = resolveRowCellWeights(row, columnWeights)
    val rowSpanSum = row.cells.sumOf { it.columnSpan.coerceAtLeast(1) }
    val trailingCols = (rowSpanSum until totalColumnCount).sumOf { columnWeights[it].toDouble() }.toFloat()
    val totalWeight = (weights.sum() + trailingCols).coerceAtLeast(1f)
    val startWeight = weights.take(cellIndex).sum()
    val cellWeight = weights.getOrElse(cellIndex) { 1f }

    val usableWidth = (tableWidthPx - insetSmPx * 2).coerceAtLeast(0f)
    val isLeftEdge = cellIndex == 0
    val isRightEdge = cellIndex == row.cells.lastIndex && rowSpanSum >= totalColumnCount

    val leftX = if (isLeftEdge) 0f else insetSmPx + usableWidth * (startWeight / totalWeight)
    val rightX = if (isRightEdge) tableWidthPx else insetSmPx + usableWidth * ((startWeight + cellWeight) / totalWeight)

    return AnchorHorizontalBounds(
        leftX = leftX,
        widthPx = (rightX - leftX).coerceAtLeast(0f),
        isLeftEdge = isLeftEdge,
        isRightEdge = isRightEdge,
    )
}

internal fun resolveRowCellWeights(
    row: TableRenderedRow,
    columnWeights: List<Float>,
): List<Float> {
    var col = 0
    return row.cells.map { cell ->
        val span = cell.columnSpan.coerceAtLeast(1)
        var weight = 0f
        for (i in 0 until span) {
            weight += columnWeights.getOrElse(col + i) { 1f }
        }
        col += span
        weight.coerceAtLeast(1f)
    }
}

internal class RowspanAnchorInfo(
    val cell: TableRenderedCell,
    val cellIndex: Int,
    val startRow: Int,
    val endRow: Int
)

/**
 * Represents a table prepared for rendering with processed rowspan/colspan.
 */
internal data class TableRenderModel(
    val rows: List<TableRenderedRow>,
    val columnCount: Int,
    val columnWeights: List<Float> = List(columnCount) { 1f },
)

internal data class TableRenderedRow(
    val cells: List<TableRenderedCell>,
    val isHeaderRow: Boolean,
    val classNames: Set<String>
)

internal data class TableRenderedCell(
    val cell: RichTextTableCell,
    val columnSpan: Int,
    val rowSpan: Int,
    val isVisible: Boolean,
    val isRowspanEnd: Boolean = false
)

/**
 * Converts a table block to a render model, processing rowspan and colspan.
 */
internal fun RichTextBlock.Table.toRenderModel(): TableRenderModel {
    val builder = TableGridBuilder()
    val totalRows = rows.size
    val renderedRows = rows.mapIndexed { index, row ->
        val remainingRows = totalRows - index
        builder.renderRow(row, remainingRows)
    }
    val resolvedColumns = maxOf(columnCount, builder.columnCount)
        .coerceAtMost(RichTextParserConfig.MAX_TABLE_COLUMNS)
    val columnWeights = resolveTableColumnWeights(renderedRows, resolvedColumns)
    return TableRenderModel(
        rows = renderedRows,
        columnCount = resolvedColumns,
        columnWeights = columnWeights,
    )
}

private fun resolveTableColumnWeights(
    renderedRows: List<TableRenderedRow>,
    columnCount: Int,
): List<Float> {
    if (columnCount <= 0) return emptyList()
    val discoveredWidths = FloatArray(columnCount)
    val maxWordLengths = IntArray(columnCount)
    val maxTextLengths = IntArray(columnCount)

    for (row in renderedRows) {
        var col = 0
        for (cell in row.cells) {
            val span = cell.columnSpan.coerceAtLeast(1)
            if (cell.isVisible && span == 1 && col < columnCount) {
                val width = cell.cell.width
                if (width != null && width > 0f && discoveredWidths[col] == 0f) {
                    discoveredWidths[col] = width
                }
                val rawText = cell.cell.text.text.trim()
                if (rawText.isNotEmpty()) {
                    if (rawText.length > maxTextLengths[col]) {
                        maxTextLengths[col] = rawText.length
                    }
                    val longestWord = rawText
                        .split(WhitespaceRegex)
                        .maxOfOrNull { it.length } ?: 0
                    if (longestWord > maxWordLengths[col]) {
                        maxWordLengths[col] = longestWord
                    }
                }
            }
            col += span
        }
    }

    if (discoveredWidths.all { it > 0f }) {
        return discoveredWidths.toList()
    }

    val rawScores = FloatArray(columnCount) { col ->
        maxOf(
            maxWordLengths[col] * 1.15f,
            maxTextLengths[col] * 0.45f,
        ).coerceAtLeast(4f)
    }
    val minScore = rawScores.minOrNull()?.coerceAtLeast(1f) ?: 1f
    return rawScores.map { (it / minScore).coerceIn(1f, 2.8f) }
}

private val WhitespaceRegex = Regex("\\s+")

private class TableGridBuilder {
    private val spanSlots = mutableListOf<ColumnSpan?>()
    var columnCount: Int = 0
        private set

    fun renderRow(row: RichTextTableRow, remainingRows: Int = Int.MAX_VALUE): TableRenderedRow {
        val pendingCells = ArrayDeque(row.cells)
        val renderedCells = mutableListOf<TableRenderedCell>()
        var columnIndex = 0
        val maxIterations = MAX_COLUMN_ITERATIONS
        var iterations = 0
        while ((pendingCells.isNotEmpty() || hasAnchorsFrom(columnIndex)) &&
            columnIndex < RichTextParserConfig.MAX_TABLE_COLUMNS &&
            iterations < maxIterations
        ) {
            iterations++
            when (val occupancy = spanSlots.getOrNull(columnIndex)) {
                is ColumnSpan.Anchor -> {
                    val tracker = occupancy.tracker
                    val isEnd = tracker.remainingRows == 1
                    renderedCells += TableRenderedCell(
                        cell = tracker.cell,
                        columnSpan = tracker.spanWidth,
                        rowSpan = tracker.cell.rowSpan,
                        isVisible = false,
                        isRowspanEnd = isEnd
                    )
                    tracker.remainingRows -= 1
                    if (tracker.remainingRows == 0) {
                        clearTracker(tracker)
                    }
                    columnIndex += tracker.spanWidth
                }
                is ColumnSpan.Continuation -> {
                    columnIndex += 1
                }
                null -> {
                    if (pendingCells.isEmpty()) {
                        renderedCells += TableRenderedCell(
                            cell = RichTextTableCell(text = AnnotatedString("")),
                            columnSpan = 1,
                            rowSpan = 1,
                            isVisible = false,
                            isRowspanEnd = true
                        )
                        columnIndex += 1
                        continue
                    }
                    val rawCell = pendingCells.removeFirst()
                    val effectiveRowSpan = rawCell.rowSpan.coerceIn(1, remainingRows.coerceAtLeast(1))
                    val cell = if (effectiveRowSpan != rawCell.rowSpan) rawCell.copy(rowSpan = effectiveRowSpan) else rawCell
                    val maxRemainingCols = (RichTextParserConfig.MAX_TABLE_COLUMNS - columnIndex).coerceAtLeast(1)
                    val spanWidth = cell.columnSpan.coerceIn(1, maxRemainingCols)
                    ensureSlots(columnIndex + spanWidth)
                    renderedCells += TableRenderedCell(
                        cell = cell,
                        columnSpan = spanWidth,
                        rowSpan = cell.rowSpan,
                        isVisible = true,
                        isRowspanEnd = cell.rowSpan == 1
                    )
                    if (cell.rowSpan > 1) {
                        val tracker = RowSpanTracker(
                            cell = cell,
                            remainingRows = cell.rowSpan - 1,
                            spanWidth = spanWidth,
                            startColumn = columnIndex
                        )
                        spanSlots[columnIndex] = ColumnSpan.Anchor(tracker)
                        for (offset in 1 until spanWidth) {
                            spanSlots[columnIndex + offset] = ColumnSpan.Continuation(tracker)
                        }
                    }
                    columnIndex += spanWidth
                }
            }
        }
        columnCount = max(columnCount, columnIndex).coerceAtMost(RichTextParserConfig.MAX_TABLE_COLUMNS)
        return TableRenderedRow(
            cells = renderedCells,
            isHeaderRow = row.isHeader,
            classNames = row.classNames
        )
    }

    private fun hasAnchorsFrom(startIndex: Int): Boolean {
        for (index in startIndex until spanSlots.size) {
            if (spanSlots[index] is ColumnSpan.Anchor) return true
        }
        return false
    }

    private fun ensureSlots(requiredSize: Int) {
        if (requiredSize <= spanSlots.size) return
        repeat(requiredSize - spanSlots.size) { spanSlots.add(null) }
    }

    private fun clearTracker(tracker: RowSpanTracker) {
        val end = tracker.startColumn + tracker.spanWidth
        for (index in tracker.startColumn until end) {
            if (index in spanSlots.indices) {
                spanSlots[index] = null
            }
        }
    }

    private sealed interface ColumnSpan {
        val tracker: RowSpanTracker

        data class Anchor(override val tracker: RowSpanTracker) : ColumnSpan
        data class Continuation(override val tracker: RowSpanTracker) : ColumnSpan
    }

    private data class RowSpanTracker(
        val cell: RichTextTableCell,
        var remainingRows: Int,
        val spanWidth: Int,
        val startColumn: Int
    )
}
