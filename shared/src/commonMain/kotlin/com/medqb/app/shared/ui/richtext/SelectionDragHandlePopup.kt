package com.medqb.app.shared.ui.richtext

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.medqb.app.shared.ui.richtext.positioning.SelectionHandlePositionProvider

private val HANDLE_TOUCH_SIZE = 40.dp
private val HANDLE_VISUAL_SIZE = 18.dp

private fun LayoutCoordinates.safeToScreenOrWindow(offset: Offset): Offset {
    val screen = localToScreen(offset)
    return if (screen.isSpecified) screen else localToWindow(offset)
}

@Composable
internal fun SelectionDragHandlePopup(
    blockKey: Any,
    isStartHandle: Boolean,
    anchorInText: Offset,
    lineCenterY: Float,
    text: String,
    anchorOffset: Offset,
    currentSelection: () -> ActiveHighlightUi.Create?,
    currentLayoutResult: () -> TextLayoutResult?,
    currentTextCoordinates: () -> LayoutCoordinates?,
    onSelectionUpdated: (startOffset: Int, endOffset: Int, isDragging: Boolean) -> Unit,
    onDragPositionChanged: (Offset) -> Unit,
) {
    val density = LocalDensity.current
    val touchSizePx = remember(density) { with(density) { HANDLE_TOUCH_SIZE.roundToPx() } }
    val visualSizePx = remember(density) { with(density) { HANDLE_VISUAL_SIZE.roundToPx() } }
    val handleColor = MaterialTheme.colorScheme.primary
    val handlePath = remember { Path() }

    val latestSelection by rememberUpdatedState(currentSelection)
    val latestLayoutResult by rememberUpdatedState(currentLayoutResult)
    val latestTextCoordinates by rememberUpdatedState(currentTextCoordinates)
    val latestAnchorInText by rememberUpdatedState(anchorInText)
    val latestLineCenterY by rememberUpdatedState(lineCenterY)
    val latestOnSelectionUpdated by rememberUpdatedState(onSelectionUpdated)
    val latestOnDragPositionChanged by rememberUpdatedState(onDragPositionChanged)

    var handleCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val latestHandleCoordinates by rememberUpdatedState(handleCoordinates)

    val positionProvider = remember(anchorInText, isStartHandle, touchSizePx, visualSizePx, anchorOffset) {
        SelectionHandlePositionProvider(
            anchorInText = anchorInText,
            isStartHandle = isStartHandle,
            touchSizePx = touchSizePx,
            visualSizePx = visualSizePx,
            anchorOffset = anchorOffset,
        )
    }

    val description = if (isStartHandle) "Start selection handle" else "End selection handle"
    val tag = if (isStartHandle) "selection_handle_start" else "selection_handle_end"

    Popup(
        popupPositionProvider = positionProvider,
        properties = PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            clippingEnabled = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .size(HANDLE_TOUCH_SIZE)
                .onGloballyPositioned { handleCoordinates = it }
                .testTag(tag)
                .semantics { contentDescription = description }
                .pointerInput(blockKey, isStartHandle) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = true)
                        down.consume()

                        val initialSelection = latestSelection()?.takeIf { it.hasSelectionRange }
                            ?: return@awaitEachGesture
                        val fixedStart = initialSelection.startOffset
                        val fixedEnd = initialSelection.endOffset

                        // Capture grab offset in screen/window space relative to the text aim line,
                        // so subsequent handle repositioning causes zero coordinate feedback jitter.
                        val hCoords = latestHandleCoordinates
                        val tCoords = latestTextCoordinates()
                        val grabOffset = if (hCoords != null && tCoords != null && hCoords.isAttached && tCoords.isAttached) {
                            val downInText = hCoords.safeToScreenOrWindow(down.position) - tCoords.safeToScreenOrWindow(Offset.Zero)
                            Offset(
                                x = downInText.x - latestAnchorInText.x,
                                y = downInText.y - latestLineCenterY,
                            )
                        } else {
                            Offset(0f, touchSizePx / 2f)
                        }

                        var activeStart = fixedStart
                        var activeEnd = fixedEnd
                        var completedNormally = false
                        latestOnSelectionUpdated(fixedStart, fixedEnd, true)
                        latestOnDragPositionChanged(Offset(latestAnchorInText.x, latestLineCenterY))

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull() ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    completedNormally = true
                                    break
                                }
                                change.consume()

                                val activeHCoords = latestHandleCoordinates
                                val activeTCoords = latestTextCoordinates()
                                val pointerInText = if (activeHCoords != null && activeTCoords != null && activeHCoords.isAttached && activeTCoords.isAttached) {
                                    val ptrInTextRaw = activeHCoords.safeToScreenOrWindow(change.position) - activeTCoords.safeToScreenOrWindow(Offset.Zero)
                                    ptrInTextRaw - grabOffset
                                } else {
                                    continue
                                }

                                latestOnDragPositionChanged(pointerInText)
                                val layout = latestLayoutResult() ?: continue
                                val rawOffset = layout.getOffsetForPosition(pointerInText).coerceIn(0, text.length)
                                if (isStartHandle) {
                                    val newStart = rawOffset.coerceIn(0, (fixedEnd - 1).coerceAtLeast(0))
                                    if (newStart != activeStart && newStart < fixedEnd) {
                                        activeStart = newStart
                                        latestOnSelectionUpdated(activeStart, fixedEnd, true)
                                    }
                                } else {
                                    val newEnd = rawOffset.coerceIn((fixedStart + 1).coerceAtMost(text.length), text.length)
                                    if (newEnd != activeEnd && newEnd > fixedStart) {
                                        activeEnd = newEnd
                                        latestOnSelectionUpdated(fixedStart, activeEnd, true)
                                    }
                                }
                            }
                        } finally {
                            latestOnDragPositionChanged(Offset.Zero)
                            if (completedNormally && latestSelection() != null) {
                                val resolvedStart = if (isStartHandle) activeStart else fixedStart
                                val resolvedEnd = if (isStartHandle) fixedEnd else activeEnd
                                latestOnSelectionUpdated(resolvedStart, resolvedEnd, false)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(modifier = Modifier.size(HANDLE_VISUAL_SIZE)) {
                val w = size.width
                val h = size.height
                val radius = w / 2f
                handlePath.rewind()
                if (isStartHandle) {
                    handlePath.moveTo(w, 0f)
                    handlePath.lineTo(radius, 0f)
                    handlePath.arcTo(
                        rect = Rect(0f, 0f, w, h),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = -270f,
                        forceMoveTo = false
                    )
                    handlePath.close()
                } else {
                    handlePath.moveTo(0f, 0f)
                    handlePath.lineTo(radius, 0f)
                    handlePath.arcTo(
                        rect = Rect(0f, 0f, w, h),
                        startAngleDegrees = 270f,
                        sweepAngleDegrees = 270f,
                        forceMoveTo = false
                    )
                    handlePath.close()
                }
                drawPath(path = handlePath, color = handleColor)
            }
        }
    }
}
