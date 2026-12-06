package com.medqb.app.shared.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.adaptive.LocalAdaptiveLayoutInfo
import com.medqb.app.shared.ui.dialogs.components.BottomSheetActions
import com.medqb.app.shared.ui.dialogs.components.BottomSheetHeader
import com.medqb.app.shared.ui.state.LongSetSaver
import com.medqb.app.shared.ui.theme.exitSpatialSpec

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun <T> SelectionListContent(
    title: String,
    items: List<T>,
    selectedIds: Set<Long>,
    excludedIds: Set<Long>,
    labelProvider: (T) -> String,
    idProvider: (T) -> Long,
    onApply: (included: Set<Long>, excluded: Set<Long>) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    searchPlaceholder: String = "Search...",
    countProvider: (T) -> Int? = { null },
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
    var showSelectedOnly by rememberSaveable { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val adaptive = LocalAdaptiveLayoutInfo.current
    val listState = rememberLazyListState()

    val allIds = remember(items) { items.map { idProvider(it) }.toSet() }
    val activeCount = currentIncluded.size + currentExcluded.size
    val hasActiveSelections = activeCount > 0

    // Keep "Selected only" chip automatically off if the user clears the last active item.
    LaunchedEffect(hasActiveSelections) {
        if (!hasActiveSelections && showSelectedOnly) {
            showSelectedOnly = false
        }
    }

    val isFiltering = searchQuery.isNotBlank() || showSelectedOnly
    val filteredItems = remember(items, searchQuery, showSelectedOnly, currentIncluded, currentExcluded) {
        items.filter { item ->
            val id = idProvider(item)
            val matchesQuery = searchQuery.isBlank() || labelProvider(item).contains(searchQuery, ignoreCase = true)
            val matchesSelected = !showSelectedOnly || id in currentIncluded || id in currentExcluded
            matchesQuery && matchesSelected
        }
    }

    val effectiveTargetIds = remember(allIds, filteredItems, isFiltering) {
        if (!isFiltering) allIds else filteredItems.map { idProvider(it) }.toSet()
    }
    val isAllTargetSelected = effectiveTargetIds.isNotEmpty() &&
        effectiveTargetIds.all { it in currentIncluded }
    val hasAnyTargetSelection = effectiveTargetIds.any { it in currentIncluded || it in currentExcluded }

    // Scroll to the top whenever filter criteria change so newly matched rows are immediately visible.
    LaunchedEffect(searchQuery, showSelectedOnly) {
        listState.scrollToItem(0)
    }

    // Preserve the sheet's unfiltered list height while searching/filtering so the search bar and
    // header do not collapse and jump down the screen as match counts shrink.
    var stableListHeightPx by remember(items, adaptive.windowHeight, adaptive.isCompactHeight) {
        mutableIntStateOf(0)
    }

    val summarySubtitle = when {
        currentIncluded.isEmpty() && currentExcluded.isEmpty() -> "All items (none excluded)"
        currentIncluded.isNotEmpty() && currentExcluded.isEmpty() -> "${currentIncluded.size} of ${items.size} included"
        currentIncluded.isEmpty() && currentExcluded.isNotEmpty() -> "All except ${currentExcluded.size} excluded"
        else -> "${currentIncluded.size} included • ${currentExcluded.size} excluded"
    }

    Column(modifier = modifier) {
        BottomSheetHeader(
            title = title,
            subtitle = summarySubtitle,
            subtitleColor = if (hasActiveSelections) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )

        SelectionSearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = searchPlaceholder,
            matchCount = filteredItems.size,
            totalCount = items.size,
            onSearchSubmit = { focusManager.clearFocus() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
        )

        SelectionUtilityStrip(
            isFiltering = isFiltering,
            visibleCount = effectiveTargetIds.size,
            isAllTargetSelected = isAllTargetSelected,
            hasAnyTargetSelection = hasAnyTargetSelection,
            activeCount = activeCount,
            showSelectedOnly = showSelectedOnly,
            onToggleSelectedOnly = { showSelectedOnly = !showSelectedOnly },
            onSelectTarget = {
                if (!isFiltering) {
                    currentIncluded = effectiveTargetIds
                    currentExcluded = emptySet()
                } else {
                    currentIncluded = currentIncluded + effectiveTargetIds
                    currentExcluded = currentExcluded - effectiveTargetIds
                }
            },
            onClearVisible = {
                currentIncluded = currentIncluded - effectiveTargetIds
                currentExcluded = currentExcluded - effectiveTargetIds
            },
        )

        SelectionCycleLegend(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 2.dp),
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        val stableMinHeightDp = if (isFiltering && stableListHeightPx > 0) {
            with(density) { stableListHeightPx.toDp() }
        } else {
            0.dp
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .heightIn(min = stableMinHeightDp)
                .onSizeChanged { size ->
                    if (!isFiltering && size.height > stableListHeightPx) {
                        stableListHeightPx = size.height
                    }
                },
        ) {
            if (filteredItems.isEmpty()) {
                SelectionSearchEmptyState(
                    searchQuery = searchQuery,
                    showSelectedOnly = showSelectedOnly,
                    onClearSearch = { searchQuery = "" },
                    onShowAll = {
                        searchQuery = ""
                        showSelectedOnly = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selection_list"),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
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
                            count = countProvider(item),
                            shapes = ListItemDefaults.segmentedShapes(index = index, count = filteredItems.size),
                            onClick = {
                                when (state.next()) {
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
                }
            }
        }

        BottomSheetActions(
            onCancel = onDismiss,
            onApply = { onApply(currentIncluded, currentExcluded) },
            leadingContent = {
                TextButton(
                    onClick = {
                        currentIncluded = emptySet()
                        currentExcluded = emptySet()
                        showSelectedOnly = false
                    },
                    enabled = hasActiveSelections,
                    modifier = Modifier.testTag("selection_reset_button"),
                ) {
                    Text("Reset")
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SelectionSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    matchCount: Int,
    totalCount: Int,
    onSearchSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selection_search_field"),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(end = 4.dp),
                ) {
                    AnimatedVisibility(
                        visible = query.isNotEmpty(),
                        enter = fadeIn(motionScheme.fastEffectsSpec()) + scaleIn(motionScheme.defaultSpatialSpec()),
                        exit = fadeOut(motionScheme.fastEffectsSpec()) + scaleOut(exitSpatialSpec()),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.testTag("selection_match_count"),
                            ) {
                                Text(
                                    text = "$matchCount/$totalCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun SelectionUtilityStrip(
    isFiltering: Boolean,
    visibleCount: Int,
    isAllTargetSelected: Boolean,
    hasAnyTargetSelection: Boolean,
    activeCount: Int,
    showSelectedOnly: Boolean,
    onToggleSelectedOnly: () -> Unit,
    onSelectTarget: () -> Unit,
    onClearVisible: () -> Unit,
) {
    val selectLabel = if (isFiltering) "Select visible ($visibleCount)" else "Select all"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (activeCount > 0 || showSelectedOnly) {
            FilterChip(
                selected = showSelectedOnly,
                onClick = onToggleSelectedOnly,
                label = { Text("Selected ($activeCount)") },
                leadingIcon = if (showSelectedOnly) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else {
                    null
                },
                modifier = Modifier.testTag("selection_selected_filter_chip"),
            )
        }

        AssistChip(
            onClick = onSelectTarget,
            enabled = !isAllTargetSelected && visibleCount > 0,
            label = { Text(selectLabel) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.DoneAll,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            },
            modifier = Modifier.testTag("selection_select_all_chip"),
        )

        if (isFiltering) {
            AssistChip(
                onClick = onClearVisible,
                enabled = hasAnyTargetSelection,
                label = { Text("Clear visible") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("selection_clear_visible_chip"),
            )
        }
    }
}

@Composable
private fun SelectionCycleLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(MaterialTheme.colorScheme.error, CircleShape)
        )
        Text(
            text = "Tap to cycle: Include \u2192 Exclude \u2192 Reset",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SelectionSearchEmptyState(
    searchQuery: String,
    showSelectedOnly: Boolean,
    onClearSearch: () -> Unit,
    onShowAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
        }

        Text(
            text = "No matches found",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        val detail = when {
            searchQuery.isNotBlank() && showSelectedOnly -> "No selected items match \"$searchQuery\""
            searchQuery.isNotBlank() -> "No items match \"$searchQuery\""
            else -> "No selected items to display"
        }
        Text(
            text = detail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        FilledTonalButton(
            onClick = if (showSelectedOnly && searchQuery.isBlank()) onShowAll else onClearSearch,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Text(if (showSelectedOnly && searchQuery.isBlank()) "Show all items" else "Clear search")
        }
    }
}
