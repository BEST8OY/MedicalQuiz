package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.dialogs.components.DialogActions
import com.medqb.app.shared.ui.dialogs.components.DialogHeader
import com.medqb.app.shared.ui.dialogs.components.DialogShell

/**
 * Dialog for renaming history entries.
 */
@Composable
fun RenameDialog(
    currentName: String,
    onNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    maxLength: Int = 50
) {
    val focusManager = LocalFocusManager.current
    val latestCurrentName by rememberUpdatedState(currentName)
    val latestOnNameChange by rememberUpdatedState(onNameChange)
    val latestOnConfirm by rememberUpdatedState(onConfirm)

    val nameState = rememberTextFieldState(currentName.take(maxLength))
    var lastDispatchedText by remember(nameState) { mutableStateOf(nameState.text.toString()) }
    var lastSyncedExternalName by rememberSaveable { mutableStateOf(currentName) }
    var lastSyncedMaxLength by rememberSaveable { mutableIntStateOf(maxLength) }

    LaunchedEffect(currentName, maxLength) {
        val externalChanged = currentName != lastSyncedExternalName && currentName != lastDispatchedText
        val maxLengthChanged = maxLength != lastSyncedMaxLength
        lastSyncedExternalName = currentName
        lastSyncedMaxLength = maxLength

        if (externalChanged || maxLengthChanged) {
            val target = if (externalChanged) currentName.take(maxLength) else nameState.text.toString().take(maxLength)
            if (nameState.text.toString() != target) {
                lastDispatchedText = target
                nameState.setTextAndPlaceCursorAtEnd(target)
            }
        }
    }
    LaunchedEffect(nameState) {
        snapshotFlow { nameState.text.toString() }.collect { text ->
            if (text != latestCurrentName) {
                lastDispatchedText = text
                latestOnNameChange(text)
            }
        }
    }

    val nameText by remember(nameState) { derivedStateOf { nameState.text.toString() } }
    val isValid = nameText.isNotBlank() && nameText.length <= maxLength
    val maxLengthTransformation = remember(maxLength) {
        InputTransformation.maxLengthReject(maxLength)
    }
    val submitRename = {
        focusManager.clearFocus()
        val text = nameState.text.toString()
        if (text.isNotBlank() && text.length <= maxLength) {
            if (text != latestCurrentName) {
                lastDispatchedText = text
                latestOnNameChange(text)
            }
            latestOnConfirm()
        }
    }

    DialogShell(onDismiss = onDismiss) {
        DialogHeader(
            title = "Rename entry",
            subtitle = "Give this session a custom title",
            onClose = onDismiss
        )

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                state = nameState,
                modifier = Modifier
                    .testTag("rename_name_input")
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                lineLimits = TextFieldLineLimits.SingleLine,
                label = { Text("Entry name") },
                labelPosition = TextFieldLabelPosition.Inside(),
                isError = nameText.isBlank(),
                inputTransformation = maxLengthTransformation,
                supportingText = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        if (nameText.isBlank()) {
                            Text(
                                text = "Name cannot be empty",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                        Text(
                            text = "${nameText.length} / $maxLength",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                onKeyboardAction = { submitRename() },
                shape = OutlinedTextFieldDefaults.roundedShape,
                colors = OutlinedTextFieldDefaults.tonalColors(),
            )
        }

        DialogActions(
            primaryText = "Save",
            primaryEnabled = isValid,
            onPrimary = submitRename,
            secondaryText = "Cancel",
            onSecondary = onDismiss
        )
    }
}
