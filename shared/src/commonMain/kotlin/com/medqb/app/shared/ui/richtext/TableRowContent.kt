package com.medqb.app.shared.ui.richtext

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun resolveRowBaseBackground(
    row: TableRenderedRow,
    tableClassNames: Set<String>,
): Color {
    val isAbstractRow = (row.classNames + tableClassNames).containsInsensitive("abstract")
    return when {
        row.isHeaderRow -> MaterialTheme.colorScheme.surfaceContainerHighest
        isAbstractRow -> MaterialTheme.colorScheme.surfaceContainerLow
        else -> MaterialTheme.colorScheme.surface
    }
}

/**
 * Renders a single table row with proper styling based on header status and classes.
 */
@Composable
internal fun TableRowContent(
    row: TableRenderedRow,
    tableClassNames: Set<String>,
    columnWeights: List<Float>,
    showSelectedHighlight: Boolean = false,
    onLinkClick: (String) -> Unit,
    onTooltipClick: ((RichTextTooltipContent) -> Unit)?,
    isRowspanOverlayEnabled: Boolean = false,
    customCellContent: (@Composable (cell: TableRenderedCell, textStyle: TextStyle, textColor: Color, cellIndex: Int) -> Unit)? = null
) {
    val totalColumnCount = columnWeights.size
    val effectiveRowClasses = row.classNames + tableClassNames
    val isAbstractRow = effectiveRowClasses.containsInsensitive("abstract")
    val baseBackground = resolveRowBaseBackground(row = row, tableClassNames = tableClassNames)
    val weights = resolveRowCellWeights(row = row, columnWeights = columnWeights)
    val rowSpanSum = row.cells.sumOf { it.columnSpan.coerceAtLeast(1) }
    val trailingWeight = (rowSpanSum until totalColumnCount).sumOf { columnWeights[it].toDouble() }.toFloat()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(baseBackground)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        row.cells.forEachIndexed { cellIndex, cell ->
            val weight = weights[cellIndex]
            if (!cell.isVisible || (isRowspanOverlayEnabled && cell.rowSpan > 1)) {
                Spacer(modifier = Modifier.weight(weight))
            } else {
                val isHeaderCell = row.isHeaderRow || cell.cell.isHeader
                val textStyle = tableCellTextStyle(isHeaderCell, cell.cell.classNames)
                val textColor = resolveCellTextColor(
                    isHeaderCell = isHeaderCell,
                    isAbstractRow = isAbstractRow,
                    cellClassNames = cell.cell.classNames,
                    showSelectedHighlight = showSelectedHighlight,
                )
                val cellBackground = resolveCellBackgroundColor(
                    cellClassNames = cell.cell.classNames,
                    showSelectedHighlight = showSelectedHighlight,
                )
                Surface(
                    modifier = Modifier
                        .weight(weight)
                        .padding(horizontal = 4.dp),
                    color = cellBackground,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                            .padding(start = cell.cell.paddingStart),
                        contentAlignment = when (cell.cell.alignment) {
                            TextAlign.Center -> Alignment.Center
                            TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
                            else -> Alignment.CenterStart
                        }
                    ) {
                        if (customCellContent != null) {
                            customCellContent(cell, textStyle, textColor, cellIndex)
                        } else {
                            InteractiveText(
                                text = cell.cell.text,
                                modifier = Modifier,
                                style = textStyle,
                                color = textColor,
                                textAlign = cell.cell.alignment,
                                onLinkClick = onLinkClick,
                                onTooltipClick = onTooltipClick,
                                maxLines = Int.MAX_VALUE,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                }
            }
        }
        if (trailingWeight > 0f) {
            Spacer(modifier = Modifier.weight(trailingWeight))
        }
    }
}
