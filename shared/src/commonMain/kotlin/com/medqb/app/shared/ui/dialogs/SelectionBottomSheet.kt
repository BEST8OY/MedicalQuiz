package com.medqb.app.shared.ui.dialogs

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.Resource
import com.medqb.app.shared.model.Subject
import com.medqb.app.shared.model.System
import com.medqb.app.shared.ui.dialogs.components.BottomSheetHeader
import com.medqb.app.shared.ui.dialogs.components.FilterModalBottomSheet

enum class ItemFilterState {
    NEUTRAL,
    INCLUDED,
    EXCLUDED;

    fun next(): ItemFilterState = when (this) {
        NEUTRAL -> INCLUDED
        INCLUDED -> EXCLUDED
        EXCLUDED -> NEUTRAL
    }
}

/**
 * Selection bottom sheet for subjects filter.
 */
@Composable
fun SubjectFilterBottomSheet(
    resource: Resource<List<Subject>>,
    selectedIds: Set<Long>,
    excludedIds: Set<Long> = emptySet(),
    onApply: (included: Set<Long>, excluded: Set<Long>) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    SelectionBottomSheet(
        title = "Select subjects",
        searchPlaceholder = "Search subjects...",
        resource = resource,
        selectedIds = selectedIds,
        excludedIds = excludedIds,
        labelProvider = { it.name },
        idProvider = { it.id },
        countProvider = { it.count },
        emptyMessage = "No subjects found",
        onApply = onApply,
        onRetry = onRetry,
        onDismiss = onDismiss
    )
}

/**
 * Selection bottom sheet for systems filter.
 */
@Composable
fun SystemFilterBottomSheet(
    resource: Resource<List<System>>,
    selectedIds: Set<Long>,
    excludedIds: Set<Long> = emptySet(),
    onApply: (included: Set<Long>, excluded: Set<Long>) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    SelectionBottomSheet(
        title = "Select systems",
        searchPlaceholder = "Search systems...",
        resource = resource,
        selectedIds = selectedIds,
        excludedIds = excludedIds,
        labelProvider = { it.name },
        idProvider = { it.id },
        countProvider = { it.count },
        emptyMessage = "No systems found",
        onApply = onApply,
        onRetry = onRetry,
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SelectionBottomSheet(
    title: String,
    searchPlaceholder: String,
    resource: Resource<List<T>>,
    selectedIds: Set<Long>,
    excludedIds: Set<Long>,
    labelProvider: (T) -> String,
    idProvider: (T) -> Long,
    countProvider: (T) -> Int?,
    emptyMessage: String,
    onApply: (included: Set<Long>, excluded: Set<Long>) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    FilterModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Crossfade(
            targetState = resource,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            label = "selection_sheet_state"
        ) { res ->
            when (res) {
                Resource.Loading -> Column(modifier = Modifier.fillMaxWidth()) {
                    BottomSheetHeader(title = title)
                    SelectionLoadingBody()
                }
                is Resource.Error -> Column(modifier = Modifier.fillMaxWidth()) {
                    BottomSheetHeader(title = title)
                    SelectionErrorBody(
                        message = res.message,
                        onRetry = onRetry,
                        onDismiss = onDismiss
                    )
                }
                is Resource.Success -> {
                    val data = res.data
                    if (data.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            BottomSheetHeader(title = title)
                            SelectionEmptyBody(
                                message = emptyMessage,
                                onDismiss = onDismiss
                            )
                        }
                    } else {
                        SelectionListContent(
                            title = title,
                            searchPlaceholder = searchPlaceholder,
                            items = data,
                            selectedIds = selectedIds,
                            excludedIds = excludedIds,
                            labelProvider = labelProvider,
                            idProvider = idProvider,
                            countProvider = countProvider,
                            onApply = onApply,
                            onDismiss = onDismiss,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SelectionLoadingBody() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            LoadingIndicator(
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "Loading...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SelectionErrorBody(
    message: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Outlined.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FilledTonalButton(onClick = onDismiss) {
                Text("Close")
            }
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
private fun SelectionEmptyBody(
    message: String,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 200.dp)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Button(onClick = onDismiss) {
            Text("Close")
        }
    }
}
