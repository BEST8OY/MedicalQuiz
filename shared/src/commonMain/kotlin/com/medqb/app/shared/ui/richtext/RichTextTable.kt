package com.medqb.app.shared.ui.richtext

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import kotlin.math.roundToInt

internal sealed interface TableLayoutItem {
    data class RowItem(val rowIndex: Int, val row: TableRenderedRow) : TableLayoutItem
    data class DividerItem(val afterRowIndex: Int) : TableLayoutItem
}

/**
 * Unified table renderer supporting optional per-cell highlighting and rowspan overlays.
 */
@Composable
internal fun RichTextTable(
    block: RichTextBlock.Table,
    blockIndex: Int = 0,
    showSelectedHighlight: Boolean = false,
    onLinkClick: (String) -> Unit,
    onTooltipClick: ((RichTextTooltipContent) -> Unit)?,
    highlightConfig: RichTextHighlightConfig? = null,
) {
    val renderModel = remember(block) { block.toRenderModel() }
    if (renderModel.columnCount == 0) return

    RichTextTableShell(
        renderModel = renderModel,
        tableClassNames = block.classNames,
        showSelectedHighlight = showSelectedHighlight,
        renderRow = { row, rowIndex ->
            TableRowContent(
                row = row,
                tableClassNames = block.classNames,
                columnWeights = renderModel.columnWeights,
                showSelectedHighlight = showSelectedHighlight,
                onLinkClick = onLinkClick,
                onTooltipClick = onTooltipClick,
                isRowspanOverlayEnabled = true,
                customCellContent = if (highlightConfig != null) {
                    { cell, textStyle, textColor, cellIndex ->
                        HighlightableRichTextContent(
                            text = cell.cell.text,
                            blockKey = "td:$blockIndex:$rowIndex:$cellIndex",
                            highlightConfig = highlightConfig,
                            style = textStyle,
                            color = textColor,
                            textAlign = cell.cell.alignment,
                            modifier = Modifier.fillMaxWidth(),
                            onLinkClick = onLinkClick,
                            onTooltipClick = onTooltipClick,
                        )
                    }
                } else null
            )
        },
        renderAnchorContent = { cell, rowIndex, cellIndex ->
            val rowModel = renderModel.rows.getOrNull(rowIndex)
            val isHeaderRow = rowModel?.isHeaderRow ?: false
            val isHeaderCell = isHeaderRow || cell.cell.isHeader
            val isAbstractRow = ((rowModel?.classNames ?: emptySet()) + block.classNames).containsInsensitive("abstract")
            val textStyle = tableCellTextStyle(isHeaderCell, cell.cell.classNames)
            val textColor = resolveCellTextColor(
                isHeaderCell = isHeaderCell,
                isAbstractRow = isAbstractRow,
                cellClassNames = cell.cell.classNames,
                showSelectedHighlight = showSelectedHighlight,
            )
            HighlightableRichTextContent(
                text = cell.cell.text,
                blockKey = "td:$blockIndex:$rowIndex:$cellIndex",
                highlightConfig = highlightConfig,
                style = textStyle,
                color = textColor,
                textAlign = cell.cell.alignment,
                modifier = if (highlightConfig != null) Modifier.fillMaxWidth() else Modifier,
                onLinkClick = onLinkClick,
                onTooltipClick = onTooltipClick,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Visible,
            )
        }
    )
}

@Composable
private fun RichTextTableShell(
    renderModel: TableRenderModel,
    tableClassNames: Set<String>,
    showSelectedHighlight: Boolean,
    renderRow: @Composable (row: TableRenderedRow, rowIndex: Int) -> Unit,
    renderAnchorContent: @Composable (cell: TableRenderedCell, rowIndex: Int, cellIndex: Int) -> Unit,
) {
    if (renderModel.columnCount == 0) return
    val scrollState = rememberScrollState()
    val highlightHostState = LocalRichTextHighlightHostState.current
    LaunchedEffect(scrollState.isScrollInProgress, highlightHostState) {
        if (scrollState.isScrollInProgress) {
            highlightHostState?.dismiss()
        }
    }
    val tableScale = LocalRichTextScale.current.tableScale.coerceIn(0.85f, 1.35f)
    val baseUnitWidth = (if (renderModel.columnCount >= 5) 72.dp else 80.dp) * tableScale
    val minWeight = renderModel.columnWeights.minOrNull()?.coerceAtLeast(1f) ?: 1f
    val totalWeight = renderModel.columnWeights.sum().coerceAtLeast(renderModel.columnCount.toFloat())
    val minTableWidth = (baseUnitWidth * (totalWeight / minWeight))
        .coerceAtMost(220.dp * renderModel.columnCount)
    val surfaceColor = MaterialTheme.colorScheme.surface

    val anchors = remember(renderModel) {
        buildList {
            renderModel.rows.forEachIndexed { rowIndex, row ->
                row.cells.forEachIndexed { cellIndex, cell ->
                    val endRow = (rowIndex + cell.rowSpan - 1).coerceAtMost(renderModel.rows.lastIndex)
                    if (cell.isVisible && cell.rowSpan > 1 && endRow > rowIndex) {
                        add(
                            RowspanAnchorInfo(
                                cell = cell,
                                cellIndex = cellIndex,
                                startRow = rowIndex,
                                endRow = endRow
                            )
                        )
                    }
                }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        BoxWithConstraints(
            modifier = Modifier.drawWithContent {
                drawContent()
                val fadeWidth = 20.dp.toPx().coerceAtMost(size.width * 0.15f)
                val maxScroll = scrollState.maxValue
                if (fadeWidth > 0f && maxScroll in 1 until Int.MAX_VALUE) {
                    val leftAlpha = 0.85f * (scrollState.value / fadeWidth).coerceIn(0f, 1f)
                    if (leftAlpha > 0f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(surfaceColor.copy(alpha = leftAlpha), Color.Transparent),
                                startX = 0f,
                                endX = fadeWidth,
                            ),
                            topLeft = Offset.Zero,
                            size = Size(fadeWidth, size.height),
                        )
                    }
                    val rightAlpha = 0.85f * ((maxScroll - scrollState.value) / fadeWidth).coerceIn(0f, 1f)
                    if (rightAlpha > 0f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, surfaceColor.copy(alpha = rightAlpha)),
                                startX = size.width - fadeWidth,
                                endX = size.width,
                            ),
                            topLeft = Offset(size.width - fadeWidth, 0f),
                            size = Size(fadeWidth, size.height),
                        )
                    }
                }
            }
        ) {
            val tableWidth = max(minTableWidth, maxWidth)

            if (anchors.isEmpty()) {
                Column(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .width(tableWidth)
                ) {
                    renderModel.rows.forEachIndexed { index, row ->
                        renderRow(row, index)
                        if (index != renderModel.rows.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            } else {
                SubcomposeLayout(
                    modifier = Modifier
                        .horizontalScroll(scrollState)
                        .width(tableWidth)
                ) { constraints ->
                    val layoutItems = buildList {
                        renderModel.rows.forEachIndexed { index, row ->
                            add(TableLayoutItem.RowItem(index, row))
                            if (index != renderModel.rows.lastIndex) {
                                add(TableLayoutItem.DividerItem(index))
                            }
                        }
                    }

                    // 1. Measure rows & dividers
                    val rowMeasurables = subcompose("rows") {
                        layoutItems.forEach { item ->
                            when (item) {
                                is TableLayoutItem.RowItem -> renderRow(item.row, item.rowIndex)
                                is TableLayoutItem.DividerItem -> HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                    val rowPlacements = rowMeasurables.map { it.measure(constraints) }

                    val rowHeights = IntArray(renderModel.rows.size)
                    val dividerAfterHeights = IntArray(renderModel.rows.size)
                    layoutItems.forEachIndexed { itemIndex, item ->
                        val h = rowPlacements[itemIndex].height
                        when (item) {
                            is TableLayoutItem.RowItem -> rowHeights[item.rowIndex] = h
                            is TableLayoutItem.DividerItem -> dividerAfterHeights[item.afterRowIndex] = h
                        }
                    }

                    val tableWidthPx = tableWidth.toPx()
                    val insetSmPx = 8.dp.toPx()
                    val anchorBoundsList = anchors.map { anchor ->
                        computeAnchorHorizontalBounds(
                            row = renderModel.rows[anchor.startRow],
                            cellIndex = anchor.cellIndex,
                            tableWidthPx = tableWidthPx,
                            insetSmPx = insetSmPx,
                            columnWeights = renderModel.columnWeights,
                        )
                    }

                    // 2. Measure stateful anchor contents unconstrained in height so they never clip
                    //    and never get re-subcomposed.
                    val anchorMeasurables = subcompose("anchors") {
                        anchors.forEachIndexed { i, anchor ->
                            val bounds = anchorBoundsList[i]
                            val paddingStart = if (bounds.isLeftEdge) 14.dp else 6.dp
                            val paddingEnd = if (bounds.isRightEdge) 14.dp else 6.dp
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        start = paddingStart,
                                        end = paddingEnd,
                                        top = 8.dp,
                                        bottom = 8.dp
                                    )
                                    .padding(start = anchor.cell.cell.paddingStart),
                                contentAlignment = when (anchor.cell.cell.alignment) {
                                    TextAlign.Center -> Alignment.Center
                                    TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
                                    else -> Alignment.CenterStart
                                }
                            ) {
                                renderAnchorContent(anchor.cell, anchor.startRow, anchor.cellIndex)
                            }
                        }
                    }
                    val anchorPlacements = anchorMeasurables.mapIndexed { i, measurable ->
                        val cellWidthPx = anchorBoundsList[i].widthPx.roundToInt().coerceAtLeast(0)
                        measurable.measure(
                            constraints.copy(
                                minWidth = cellWidthPx,
                                maxWidth = cellWidthPx,
                                minHeight = 0,
                                maxHeight = Constraints.Infinity
                            )
                        )
                    }

                    // 3. Expand endRow heights if any rowspan anchor is taller than its spanned rows
                    val originalRowHeights = rowHeights.copyOf()
                    anchors.forEachIndexed { i, anchor ->
                        var currentSpanHeight = 0
                        for (r in anchor.startRow..anchor.endRow) {
                            currentSpanHeight += rowHeights[r]
                            if (r < anchor.endRow) {
                                currentSpanHeight += dividerAfterHeights[r]
                            }
                        }
                        val needed = anchorPlacements[i].height
                        if (needed > currentSpanHeight) {
                            rowHeights[anchor.endRow] += (needed - currentSpanHeight)
                        }
                    }

                    val rowPositions = IntArray(renderModel.rows.size)
                    val dividerPositions = IntArray(renderModel.rows.size)
                    var runningY = 0
                    for (r in renderModel.rows.indices) {
                        rowPositions[r] = runningY
                        runningY += rowHeights[r]
                        if (r < renderModel.rows.lastIndex) {
                            dividerPositions[r] = runningY
                            runningY += dividerAfterHeights[r]
                        }
                    }
                    val totalHeight = runningY

                    // 4. Fill expanded row backgrounds if any endRow grew
                    val expandedRows = renderModel.rows.indices.filter { rowHeights[it] > originalRowHeights[it] }
                    val fillerMeasurables = subcompose("row_fillers") {
                        expandedRows.forEach { rowIdx ->
                            val rowModel = renderModel.rows[rowIdx]
                            val rowBg = resolveRowBaseBackground(
                                row = rowModel,
                                tableClassNames = tableClassNames
                            )
                            Box(modifier = Modifier.background(rowBg))
                        }
                    }
                    val fillerPlacements = fillerMeasurables.mapIndexed { idx, measurable ->
                        val rowIdx = expandedRows[idx]
                        measurable.measure(
                            Constraints.fixed(
                                width = constraints.maxWidth,
                                height = rowHeights[rowIdx]
                            )
                        )
                    }

                    // 5. Subcompose stateless anchor backgrounds matching exact spanHeight
                    val anchorBackgroundMeasurables = subcompose("anchor_backgrounds") {
                        anchors.forEachIndexed { i, anchor ->
                            val startRowModel = renderModel.rows[anchor.startRow]
                            val bounds = anchorBoundsList[i]
                            val baseBackground = resolveRowBaseBackground(
                                row = startRowModel,
                                tableClassNames = tableClassNames
                            )
                            val cellBackground = resolveCellBackgroundColor(
                                cellClassNames = anchor.cell.cell.classNames,
                                showSelectedHighlight = showSelectedHighlight,
                                defaultColor = Color.Transparent,
                            )
                            Box(modifier = Modifier.background(baseBackground)) {
                                if (cellBackground != Color.Transparent) {
                                    Surface(
                                        modifier = Modifier
                                            .matchParentSize()
                                            .padding(
                                                start = if (bounds.isLeftEdge) 10.dp else 2.dp,
                                                end = if (bounds.isRightEdge) 10.dp else 2.dp,
                                                top = 8.dp,
                                                bottom = 8.dp
                                            ),
                                        color = cellBackground,
                                        shape = MaterialTheme.shapes.extraSmall,
                                        content = {}
                                    )
                                }
                            }
                        }
                    }
                    val anchorBackgroundPlacements = anchorBackgroundMeasurables.mapIndexed { i, measurable ->
                        val anchor = anchors[i]
                        val cellWidthPx = anchorBoundsList[i].widthPx.roundToInt().coerceAtLeast(0)
                        val spanHeight = (rowPositions[anchor.endRow] + rowHeights[anchor.endRow] - rowPositions[anchor.startRow])
                            .coerceAtLeast(0)
                        measurable.measure(Constraints.fixed(width = cellWidthPx, height = spanHeight))
                    }

                    layout(constraints.maxWidth, totalHeight) {
                        fillerPlacements.forEachIndexed { idx, placement ->
                            val rowIdx = expandedRows[idx]
                            placement.place(0, rowPositions[rowIdx])
                        }
                        layoutItems.forEachIndexed { itemIndex, item ->
                            val placement = rowPlacements[itemIndex]
                            val y = when (item) {
                                is TableLayoutItem.RowItem -> rowPositions[item.rowIndex]
                                is TableLayoutItem.DividerItem -> dividerPositions[item.afterRowIndex]
                            }
                            placement.place(0, y)
                        }
                        anchors.forEachIndexed { i, anchor ->
                            val startY = rowPositions[anchor.startRow]
                            val spanHeight = rowPositions[anchor.endRow] + rowHeights[anchor.endRow] - startY
                            val leftX = anchorBoundsList[i].leftX.roundToInt()
                            anchorBackgroundPlacements[i].place(leftX, startY)
                            val centeredY = startY + ((spanHeight - anchorPlacements[i].height) / 2).coerceAtLeast(0)
                            anchorPlacements[i].place(leftX, centeredY)
                        }
                    }
                }
            }
        }
    }
}
