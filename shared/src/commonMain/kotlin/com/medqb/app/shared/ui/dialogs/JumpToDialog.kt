package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.dialogs.components.DialogActions
import com.medqb.app.shared.ui.dialogs.components.DialogHeader
import com.medqb.app.shared.ui.dialogs.components.DialogShell
import kotlin.math.roundToInt

/**
 * Dialog for jumping to a specific question by number.
 *
 * Header and actions are pinned; only the number input + slider content scrolls.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JumpToDialog(
    totalQuestions: Int,
    currentIndex: Int,
    onJumpTo: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    if (totalQuestions <= 0) {
        LaunchedEffect(Unit) { onDismiss() }
        return
    }

    val clampedCurrent = (currentIndex + 1).coerceIn(1, totalQuestions)
    val maxDigits = totalQuestions.toString().length
    val latestOnJumpTo by rememberUpdatedState(onJumpTo)
    val inputState = rememberTextFieldState(clampedCurrent.toString())
    var lastSyncedTotal by rememberSaveable { mutableIntStateOf(totalQuestions) }
    var lastSyncedIndex by rememberSaveable { mutableIntStateOf(currentIndex) }
    LaunchedEffect(totalQuestions, currentIndex) {
        if (lastSyncedTotal != totalQuestions || lastSyncedIndex != currentIndex) {
            lastSyncedTotal = totalQuestions
            lastSyncedIndex = currentIndex
            val target = clampedCurrent.toString()
            if (inputState.text.toString() != target) {
                inputState.setTextAndPlaceCursorAtEnd(target)
            }
        }
    }

    val inputValue by remember(inputState) { derivedStateOf { inputState.text.toString() } }
    val sliderState = key(totalQuestions, currentIndex) {
        if (totalQuestions > 1) {
            rememberSliderState(
                value = (inputValue.toIntOrNull()?.coerceIn(1, totalQuestions) ?: clampedCurrent).toFloat(),
                steps = if (totalQuestions > 50) 0 else (totalQuestions - 2).coerceAtLeast(0),
                trackRange = 1f..totalQuestions.toFloat()
            )
        } else null
    }

    LaunchedEffect(inputState, sliderState, totalQuestions) {
        snapshotFlow { inputState.text.toString() }.collect { text ->
            text.toIntOrNull()?.let { num ->
                if (num in 1..totalQuestions && sliderState != null && sliderState.value.roundToInt() != num) {
                    sliderState.value = num.toFloat()
                }
            }
        }
    }

    val focusManager = LocalFocusManager.current

    val typedNumber = inputValue.toIntOrNull()
    val isValid = typedNumber != null && typedNumber in 1..totalQuestions
    val digitsInputTransformation = remember(maxDigits) {
        InputTransformation.maxLengthTrim(maxDigits).then {
            val chars = asCharSequence()
            for (i in 0 until chars.length) {
                if (!chars[i].isDigit()) {
                    revertAllChanges()
                    break
                }
            }
        }
    }
    val stepBy: (Int) -> Unit = { delta ->
        val current = inputState.text.toString().toIntOrNull() ?: clampedCurrent
        val newValue = when {
            delta < 0 && current > totalQuestions -> totalQuestions
            delta > 0 && current < 1 -> 1
            else -> (current + delta).coerceIn(1, totalQuestions)
        }
        inputState.setTextAndPlaceCursorAtEnd(newValue.toString())
        sliderState?.value = newValue.toFloat()
    }
    val submitJump = {
        val number = inputState.text.toString().toIntOrNull()
        if (number != null && number in 1..totalQuestions) {
            latestOnJumpTo(number - 1)
        }
    }

    DialogShell(onDismiss = onDismiss) {
        DialogHeader(
            title = "Jump to question",
            subtitle = "Currently on $clampedCurrent of $totalQuestions",
            onClose = onDismiss
        )

        // Scrollable content area — pinned header above, pinned actions below
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Number input with stepper buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { stepBy(-1) },
                    enabled = (inputValue.toIntOrNull() ?: clampedCurrent) > 1,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Remove, "Decrease")
                }

                OutlinedTextField(
                    state = inputState,
                    modifier = Modifier
                        .testTag("jump_number_input")
                        .width(120.dp)
                        .padding(horizontal = 12.dp),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold
                    ),
                    inputTransformation = digitsInputTransformation,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    onKeyboardAction = {
                        focusManager.clearFocus()
                        submitJump()
                    },
                    isError = inputValue.isNotEmpty() && !isValid,
                    shape = OutlinedTextFieldDefaults.roundedShape,
                    colors = OutlinedTextFieldDefaults.tonalColors(),
                )

                FilledTonalIconButton(
                    onClick = { stepBy(1) },
                    enabled = (inputValue.toIntOrNull() ?: clampedCurrent) < totalQuestions,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, "Increase")
                }
            }

            // Slider for quick navigation
            if (sliderState != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Slider(
                        state = sliderState,
                        onValueChange = { newValue ->
                            sliderState.value = newValue
                            val snapped = newValue.roundToInt().coerceIn(1, totalQuestions)
                            val snappedText = snapped.toString()
                            if (snappedText != inputState.text.toString()) {
                                inputState.setTextAndPlaceCursorAtEnd(snappedText)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "1",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = totalQuestions.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        DialogActions(
            primaryText = "Jump",
            primaryEnabled = isValid,
            onPrimary = submitJump,
            secondaryText = "Cancel",
            onSecondary = onDismiss
        )
    }
}
