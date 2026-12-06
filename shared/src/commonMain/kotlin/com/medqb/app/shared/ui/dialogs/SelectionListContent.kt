package com.medqb.app.shared.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.adaptive.LocalAdaptiveLayoutInfo
import com.medqb.app.shared.ui.dialogs.components.BottomSheetActions
import com.medqb.app.shared.ui.dialogs.components.BottomSheetHeader
import com.medqb.app.shared.ui.state.LongSetSaver
import com.medqb.app.shared.ui.theme.exitSpatialSpec

private data class SelectionEntry<T>(
    val item: T,
    val displayLabel: String,
)

private data class SelectionGroup<T>(
    val parent: String?,
    val entries: List<SelectionEntry<T>>,
)

/**
 * Splits a `"Parent (Subtopic)"` label when balanced outer parentheses wrap the trailing subtopic.
 * Returns `null` for plain names or strings with unbalanced/mid-string parentheses.
 */
internal fun splitParentSubtopic(label: String): Pair<String, String>? {
    if (!label.endsWith(")")) return null
    val openIndex = label.indexOf(" (")
    if (openIndex <= 0) return null

    var depth = 0
    for (i in (openIndex + 1) until label.length) {
        when (label[i]) {
            '(' -> depth++
            ')' -> {
                depth--
                if (depth < 0) return null
                if (depth == 0 && i < label.lastIndex) return null
            }
        }
    }
    if (depth != 0) return null

    val parent = label.substring(0, openIndex).trim()
    val subtopic = label.substring(openIndex + 2, label.lastIndex).trim()
    if (parent.isEmpty() || subtopic.isEmpty()) return null
    return parent to subtopic
}

private fun <T> buildSelectionGroups(
    allItems: List<T>,
    filteredItems: List<T>,
    labelProvider: (T) -> String,
    idProvider: (T) -> Long,
): List<SelectionGroup<T>> {
    val parsedById = HashMap<Long, Pair<String, String>>(allItems.size)
    val parentCounts = HashMap<String, Int>()
    for (item in allItems) {
        val parsed = splitParentSubtopic(labelProvider(item)) ?: continue
        parsedById[idProvider(item)] = parsed
        parentCounts[parsed.first] = (parentCounts[parsed.first] ?: 0) + 1
    }

    val grouped = LinkedHashMap<String?, MutableList<SelectionEntry<T>>>()
    for (item in filteredItems) {
        val parsed = parsedById[idProvider(item)]
        val useGroup = parsed != null && (parentCounts[parsed.first] ?: 0) >= 2
        val parent = if (useGroup) parsed.first else null
        val displayLabel = if (useGroup) parsed.second else labelProvider(item)
        grouped.getOrPut(parent) { mutableListOf() }.add(
            SelectionEntry(item = item, displayLabel = displayLabel)
        )
    }
    return grouped.map { (parent, entries) -> SelectionGroup(parent = parent, entries = entries) }
}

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
    searchPlaceholder: String = "Search",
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
    val searchState = rememberTextFieldState()
    val searchQuery by remember(searchState) { derivedStateOf { searchState.text.toString() } }

    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val adaptive = LocalAdaptiveLayoutInfo.current
    val listState = rememberLazyListState()
    val motionScheme = MaterialTheme.motionScheme

    val hasActiveSelections = currentIncluded.isNotEmpty() || currentExcluded.isNotEmpty()

    val isSearching = searchQuery.isNotBlank()
    val filteredItems = remember(items, searchQuery) {
        if (!isSearching) items
        else items.filter { item ->
            labelProvider(item).contains(searchQuery, ignoreCase = true)
        }
    }
    val groupedSections = remember(items, filteredItems) {
        buildSelectionGroups(
            allItems = items,
            filteredItems = filteredItems,
            labelProvider = labelProvider,
            idProvider = idProvider,
        )
    }

    val visibleIds = remember(filteredItems) {
        filteredItems.map { idProvider(it) }.toSet()
    }
    val areAllVisibleIncluded = visibleIds.isNotEmpty() &&
        visibleIds.all { it in currentIncluded }

    // Scroll to the top whenever the search query changes so newly matched rows are immediately visible.
    LaunchedEffect(searchQuery) {
        listState.scrollToItem(0)
    }

    // Preserve the sheet's unfiltered list height while searching so the search bar and
    // header do not collapse and jump down the screen as match counts shrink.
    var stableListHeightPx by remember(items, adaptive.windowHeight, adaptive.isCompactHeight) {
        mutableIntStateOf(0)
    }

    val showTopDivider by remember { derivedStateOf { listState.canScrollBackward } }
    val showBottomDivider by remember { derivedStateOf { listState.canScrollForward } }
    val topDividerAlpha by animateFloatAsState(
        targetValue = if (showTopDivider) 1f else 0f,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "selection_top_divider_alpha",
    )
    val bottomDividerAlpha by animateFloatAsState(
        targetValue = if (showBottomDivider) 1f else 0f,
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "selection_bottom_divider_alpha",
    )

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
            trailingContent = {
                TextButton(
                    onClick = {
                        currentIncluded = currentIncluded + visibleIds
                        currentExcluded = currentExcluded - visibleIds
                    },
                    enabled = visibleIds.isNotEmpty() && !areAllVisibleIncluded,
                    modifier = Modifier.testTag("selection_include_all_button"),
                ) {
                    Text(
                        text = if (isSearching) "Include visible (${visibleIds.size})" else "Include all",
                        maxLines = 1,
                    )
                }
            },
        )

        SelectionSearchBar(
            state = searchState,
            placeholder = searchPlaceholder,
            onSearchSubmit = { focusManager.clearFocus() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
        )

        SelectionCycleLegend(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
        )

        if (isSearching && filteredItems.isNotEmpty()) {
            Text(
                text = "${filteredItems.size} of ${items.size} matching",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 28.dp, vertical = 2.dp)
                    .testTag("selection_match_count"),
            )
        }

        val dividerColor = MaterialTheme.colorScheme.outlineVariant
        HorizontalDivider(
            color = dividerColor.copy(alpha = dividerColor.alpha * topDividerAlpha),
        )

        val stableMinHeightDp = if (isSearching && stableListHeightPx > 0) {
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
                    if (!isSearching && size.height > stableListHeightPx) {
                        stableListHeightPx = size.height
                    }
                },
        ) {
            if (filteredItems.isEmpty()) {
                SelectionSearchEmptyState(
                    searchQuery = searchQuery,
                    onClearSearch = { searchState.clearText() },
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
                    groupedSections.forEachIndexed { groupIndex, group ->
                        if (group.parent != null) {
                            item(
                                key = "header_${group.parent}",
                                contentType = "section_header",
                            ) {
                                Text(
                                    text = group.parent,
                                    style = MaterialTheme.typography.labelMediumEmphasized,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = if (groupIndex == 0) 4.dp else 14.dp,
                                            bottom = 6.dp,
                                            start = 4.dp,
                                            end = 4.dp,
                                        ),
                                )
                            }
                        }

                        itemsIndexed(
                            items = group.entries,
                            key = { _, entry -> idProvider(entry.item) },
                            contentType = { _, _ -> "selection_item" },
                        ) { index, entry ->
                            val itemId = idProvider(entry.item)
                            val state = when {
                                itemId in currentIncluded -> ItemFilterState.INCLUDED
                                itemId in currentExcluded -> ItemFilterState.EXCLUDED
                                else -> ItemFilterState.NEUTRAL
                            }

                            SelectionItem(
                                label = entry.displayLabel,
                                state = state,
                                count = countProvider(entry.item),
                                shapes = ListItemDefaults.segmentedShapes(
                                    index = index,
                                    count = group.entries.size,
                                ),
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
        }

        HorizontalDivider(
            color = dividerColor.copy(alpha = dividerColor.alpha * bottomDividerAlpha),
        )

        BottomSheetActions(
            onCancel = onDismiss,
            onApply = { onApply(currentIncluded, currentExcluded) },
            leadingContent = {
                TextButton(
                    onClick = {
                        currentIncluded = emptySet()
                        currentExcluded = emptySet()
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun SelectionSearchBar(
    state: TextFieldState,
    placeholder: String,
    onSearchSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    TextField(
        state = state,
        modifier = modifier.testTag("selection_search_field"),
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MaterialTheme.typography.bodyMedium,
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
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = state.text.isNotEmpty(),
                enter = fadeIn(motionScheme.fastEffectsSpec()) + scaleIn(motionScheme.defaultSpatialSpec()),
                exit = fadeOut(motionScheme.fastEffectsSpec()) + scaleOut(exitSpatialSpec()),
            ) {
                IconButton(onClick = { state.clearText() }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { onSearchSubmit() },
        shape = SearchBarDefaults.inputFieldShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
        ),
    )
}

@Composable
private fun SelectionCycleLegend(modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "Tap to cycle: Include, Exclude, Reset"
        },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Tap to cycle:",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LegendStateChip(state = ItemFilterState.INCLUDED, label = "Include")
        Text(
            text = "\u2192",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LegendStateChip(state = ItemFilterState.EXCLUDED, label = "Exclude")
        Text(
            text = "\u2192",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LegendStateChip(state = ItemFilterState.NEUTRAL, label = "Reset")
    }
}

@Composable
private fun LegendStateChip(
    state: ItemFilterState,
    label: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterStateIndicatorBox(
            state = state,
            boxSize = 12.dp,
            iconSize = 9.dp,
            borderWidth = 1.5.dp,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SelectionSearchEmptyState(
    searchQuery: String,
    onClearSearch: () -> Unit,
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

        Text(
            text = "No items match \"$searchQuery\"",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        FilledTonalButton(
            onClick = onClearSearch,
            modifier = Modifier.padding(top = 4.dp),
        ) {
            Text("Clear search")
        }
    }
}
