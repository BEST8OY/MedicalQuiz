package com.medqb.app.shared.ui.richtext.interaction

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.isOutOfBounds
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import com.medqb.app.shared.model.TextHighlight
import com.medqb.app.shared.ui.richtext.RichTextTooltipContent

internal fun handleTapOrMouseDoubleClick(
    tapPosition: Offset,
    uptimeMillis: Long,
    isMouse: Boolean,
    lastMouseClickTimeMs: Long,
    lastMouseClickPos: Offset,
    doubleTapTimeoutMs: Long,
    doubleTapSlopPx: Float,
    updateLastClick: (Long, Offset) -> Unit,
    text: AnnotatedString,
    layout: TextLayoutResult,
    highlights: List<TextHighlight>,
    setSelectionState: (TextSelectionState) -> Unit,
    setEditingHighlight: (HighlightTapResult?) -> Unit,
    onDismissAll: () -> Unit,
    onLinkClick: ((String) -> Unit)?,
    onTooltipClick: ((RichTextTooltipContent) -> Unit)?,
): Boolean {
    val clearSelectionAndEditing = {
        setSelectionState(TextSelectionState())
        setEditingHighlight(null)
        onDismissAll()
    }

    if (text.isEmpty() || !isPositionWithinTextBounds(layout, tapPosition)) {
        clearSelectionAndEditing()
        return false
    }

    val offset = layout.getOffsetForPosition(tapPosition).coerceIn(0, text.text.lastIndex)

    if (isMouse) {
        val isDoubleClick = lastMouseClickTimeMs >= 0L &&
            (uptimeMillis - lastMouseClickTimeMs) <= doubleTapTimeoutMs &&
            (tapPosition - lastMouseClickPos).getDistance() <= doubleTapSlopPx
        if (isDoubleClick) {
            updateLastClick(-1L, Offset.Zero)
            val wordRange = layout.getWordBoundary(offset)
            val start = wordRange.min.coerceIn(0, text.length)
            val end = wordRange.max.coerceIn(start, text.length)
            if (start < end) {
                onDismissAll()
                setEditingHighlight(null)
                setSelectionState(
                    TextSelectionState(
                        isSelecting = true,
                        isDragging = false,
                        startOffset = start,
                        endOffset = end,
                        selectedText = text.text.substring(start, end),
                        isMouseSelection = true,
                    )
                )
                return true
            }
        } else {
            updateLastClick(uptimeMillis, tapPosition)
        }
    }

    // Check exact highlight hit first (so highlights covering links/tooltips remain editable)
    val exactHighlight = findTappedHighlight(
        highlights = highlights,
        tappedOffset = offset,
        textLength = text.length,
        allowAdjacentFallback = false,
    )
    if (exactHighlight != null) {
        onDismissAll()
        setSelectionState(TextSelectionState())
        setEditingHighlight(
            HighlightTapResult(
                highlight = exactHighlight,
                overlappingTooltip = extractTooltipAtOffset(text, offset),
                overlappingUrl = extractUrlAtOffset(text, offset),
            )
        )
        return true
    }

    // Check links/tooltips before ±1 adjacent-highlight fuzz so a highlight ending at offset N
    // never hijacks a link/tooltip starting at offset N.
    val handledAnnotatedTap = handleAnnotatedTextTap(
        text = text,
        offset = offset,
        onLinkClick = onLinkClick,
        onTooltipClick = onTooltipClick
    )
    if (handledAnnotatedTap) {
        clearSelectionAndEditing()
        return true
    }

    val nearbyHighlight = findTappedHighlight(
        highlights = highlights,
        tappedOffset = offset,
        textLength = text.length,
        allowAdjacentFallback = true,
    )
    if (nearbyHighlight != null) {
        onDismissAll()
        setSelectionState(TextSelectionState())
        setEditingHighlight(HighlightTapResult(highlight = nearbyHighlight))
        return true
    }

    clearSelectionAndEditing()
    return false
}

internal fun findTappedHighlight(
    highlights: List<TextHighlight>,
    tappedOffset: Int,
    textLength: Int,
    allowAdjacentFallback: Boolean = true,
): TextHighlight? {
    if (textLength <= 0 || highlights.isEmpty()) return null

    fun TextHighlight.containsOffset(offset: Int): Boolean {
        val start = startOffset.coerceAtLeast(0)
        val endExclusive = endOffset.coerceAtLeast(start)
        return offset in start until endExclusive
    }

    val smallestComparator = compareBy<TextHighlight> { it.endOffset - it.startOffset }
        .thenByDescending { it.id }

    val clampedTap = tappedOffset.coerceIn(0, textLength - 1)
    val exactCandidates = highlights.filter { it.containsOffset(clampedTap) }
    exactCandidates.minWithOrNull(smallestComparator)?.let { return it }

    if (!allowAdjacentFallback) return null

    val fallbackOffsets = listOf(clampedTap - 1, clampedTap + 1)
        .map { it.coerceIn(0, textLength - 1) }
        .distinct()

    val candidateHighlights = highlights.filter { highlight ->
        fallbackOffsets.any { offset -> highlight.containsOffset(offset) }
    }

    return candidateHighlights.minWithOrNull(smallestComparator)
}

internal fun snapOffsetToWordBoundary(
    text: String,
    movedOffset: Int,
    fixedOffset: Int,
    layoutResult: TextLayoutResult?,
    previousOffset: Int? = null
): Int {
    if (text.isEmpty()) return 0
    if (layoutResult == null) return movedOffset.coerceIn(0, text.length)

    val safeMoved = movedOffset.coerceIn(0, text.length)
    val clampedForWord = safeMoved.coerceIn(0, text.lastIndex)

    val wordRange = layoutResult.getWordBoundary(clampedForWord)
    val wordStart = wordRange.min
    val wordEnd = wordRange.max

    val movingBackward = safeMoved <= fixedOffset
    val primary = if (movingBackward) wordStart else wordEnd
    val secondary = if (movingBackward) wordEnd else wordStart

    val movedLine = layoutResult.getLineForOffset(clampedForWord)

    fun score(offset: Int): Int {
        val clampedOffset = offset.coerceIn(0, text.lastIndex)
        val lineDistance = kotlin.math.abs(layoutResult.getLineForOffset(clampedOffset) - movedLine)
        val offsetDistance = kotlin.math.abs(offset - safeMoved)
        return lineDistance * 1000 + offsetDistance
    }

    val primaryScore = score(primary)
    val secondaryScore = score(secondary)

    val chosen = when {
        primaryScore < secondaryScore -> primary
        secondaryScore < primaryScore -> secondary
        previousOffset != null -> {
            if (kotlin.math.abs(primary - previousOffset) <= kotlin.math.abs(secondary - previousOffset)) {
                primary
            } else {
                secondary
            }
        }
        else -> primary
    }
    return chosen.coerceIn(0, text.length)
}

internal sealed interface TouchGestureStart {
    data class Tap(val upChange: PointerInputChange) : TouchGestureStart
    data class LongPress(val position: Offset) : TouchGestureStart
    data object Cancelled : TouchGestureStart
}

internal suspend fun AwaitPointerEventScope.awaitTouchTapOrLongPress(
    down: PointerInputChange,
): TouchGestureStart {
    val downPos = down.position
    val touchSlop = viewConfiguration.touchSlop
    var lastPosition = downPos

    val result = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
        var gesture: TouchGestureStart? = null
        while (gesture == null) {
            val event = awaitPointerEvent(PointerEventPass.Main)
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null || event.changes.any { it.id != down.id && it.pressed } || change.isConsumed) {
                gesture = TouchGestureStart.Cancelled
            } else if (!change.pressed) {
                gesture = if (
                    change.changedToUp() &&
                    !change.isOutOfBounds(size, extendedTouchPadding) &&
                    (change.position - downPos).getDistance() <= touchSlop
                ) {
                    TouchGestureStart.Tap(change)
                } else {
                    TouchGestureStart.Cancelled
                }
            } else {
                lastPosition = change.position
                if (
                    change.isOutOfBounds(size, extendedTouchPadding) ||
                    (change.position - downPos).getDistance() > touchSlop
                ) {
                    gesture = TouchGestureStart.Cancelled
                } else {
                    val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                    val finalChange = finalEvent.changes.firstOrNull { it.id == down.id }
                    if (finalChange == null || finalChange.isConsumed) {
                        gesture = TouchGestureStart.Cancelled
                    }
                }
            }
        }
        gesture
    }

    return result ?: TouchGestureStart.LongPress(lastPosition)
}
