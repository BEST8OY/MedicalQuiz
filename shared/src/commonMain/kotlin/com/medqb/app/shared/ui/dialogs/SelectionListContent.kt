package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.dialogs.components.BottomSheetActions
import com.medqb.app.shared.ui.state.LongSetSaver

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun <T> SelectionListContent(
    items: List<T>,
    selectedIds: Set<Long>,
    excludedIds: Set<Long>,
    labelProvider: (T) -> String,
    idProvider: (T) -> Long,
    onApply: (included: Set<Long>, excluded: Set<Long>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var currentIncluded by rememberSaveable(
        selectedIds, excludedIds,
        stateSaver = LongSetSaver
    ) {
        mutableStateOf(selectedIds)
    }
    var currentExcluded by rememberSaveable(
        selectedIds, excludedIds,
        stateSaver = LongSetSaver
    ) {
        mutableStateOf(excludedIds - selectedIds)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val allIds = remember(items) { items.map { idProvider(it) }.toSet() }

    val filteredItems = remember(items, searchQuery) {
        if (searchQuery.isBlank()) items
        else items.filter {
            labelProvider(it).contains(searchQuery, ignoreCase = true)
        }
    }

    val effectiveSelectAllIds = remember(allIds, filteredItems, searchQuery) {
        if (searchQuery.isBlank()) allIds
        else filteredItems.map { idProvider(it) }.toSet()
    }
    val isAllSelected = effectiveSelectAllIds.isNotEmpty() &&
        effectiveSelectAllIds.all { it in currentIncluded }

    val listState = rememberLazyListState()

    val baseSubtitle = when {
        currentIncluded.isEmpty() && currentExcluded.isEmpty() -> "All items (none excluded)"
        currentIncluded.isNotEmpty() && currentExcluded.isEmpty() -> "${currentIncluded.size} of ${items.size} included"
        currentIncluded.isEmpty() && currentExcluded.isNotEmpty() -> "All except ${currentExcluded.size} excluded"
        else -> "${currentIncluded.size} included • ${currentExcluded.size} excluded"
    }
    val subtitle = if (searchQuery.isBlank()) baseSubtitle else "$baseSubtitle (${filteredItems.size} shown)"

    val selectAllLabel = if (searchQuery.isNotBlank()) {
        "Select visible (${effectiveSelectAllIds.size})"
    } else {
        "Select all"
    }

    Column(
        modifier = modifier
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            placeholder = {
                Text(
                    "Search...",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            shape = MaterialTheme.shapes.medium,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outline
            )
        )

        // Help banner explaining 3-state tap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tap to cycle: Include \u2192 Exclude \u2192 Reset",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        val clearLabel = if (searchQuery.isNotBlank()) "Clear visible" else "Clear"

        // Consolidated Row: Subtitle (Left) + Actions (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        if (searchQuery.isBlank()) {
                            currentIncluded = effectiveSelectAllIds
                            currentExcluded = emptySet()
                        } else {
                            currentIncluded = currentIncluded + effectiveSelectAllIds
                            currentExcluded = currentExcluded - effectiveSelectAllIds
                        }
                    },
                    enabled = !isAllSelected,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(selectAllLabel, style = MaterialTheme.typography.labelSmall)
                }

                TextButton(
                    onClick = {
                        if (searchQuery.isBlank()) {
                            currentIncluded = emptySet()
                            currentExcluded = emptySet()
                        } else {
                            currentIncluded = currentIncluded - effectiveSelectAllIds
                            currentExcluded = currentExcluded - effectiveSelectAllIds
                        }
                    },
                    enabled = if (searchQuery.isBlank()) {
                        currentIncluded.isNotEmpty() || currentExcluded.isNotEmpty()
                    } else {
                        effectiveSelectAllIds.any { it in currentIncluded || it in currentExcluded }
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(clearLabel, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Item list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(
                items = filteredItems,
                key = { _, item -> idProvider(item) }
            ) { index, item ->
                val itemId = idProvider(item)
                val state = when {
                    itemId in currentIncluded -> ItemFilterState.INCLUDED
                    itemId in currentExcluded -> ItemFilterState.EXCLUDED
                    else -> ItemFilterState.NEUTRAL
                }

                SelectionItem(
                    label = labelProvider(item),
                    state = state,
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = filteredItems.size),
                    onClick = {
                        val next = state.next()
                        when (next) {
                            ItemFilterState.NEUTRAL -> {
                                currentIncluded = currentIncluded - itemId
                                currentExcluded = currentExcluded - itemId
                            }
                            ItemFilterState.INCLUDED -> {
                                currentIncluded = currentIncluded + itemId
                                currentExcluded = currentExcluded - itemId
                            }
                            ItemFilterState.EXCLUDED -> {
                                currentIncluded = currentIncluded - itemId
                                currentExcluded = currentExcluded + itemId
                            }
                        }
                    },
                    modifier = Modifier.animateItem(),
                )
            }

            if (filteredItems.isEmpty() && searchQuery.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matches found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Actions Row
        BottomSheetActions(
            onCancel = onDismiss,
            onApply = { onApply(currentIncluded, currentExcluded) },
        )
    }
}
