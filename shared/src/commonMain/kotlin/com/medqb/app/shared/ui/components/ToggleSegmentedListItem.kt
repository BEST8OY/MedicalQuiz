package com.medqb.app.shared.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics

/**
 * Reusable M3 Expressive [SegmentedListItem] with a trailing [Switch] and switch semantics.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ToggleSegmentedListItem(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shapes: ListItemShapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
    leadingContent: (@Composable () -> Unit)? = null,
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    val supportingColor = if (enabled) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }

    SegmentedListItem(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        shapes = shapes,
        verticalAlignment = Alignment.CenterVertically,
        leadingContent = leadingContent,
        content = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
        },
        supportingContent = {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
            )
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
            )
        },
        colors = ListItemDefaults.segmentedColors(
            containerColor = containerColor,
            selectedContainerColor = containerColor,
            disabledContainerColor = containerColor,
            contentColor = contentColor,
            selectedContentColor = contentColor,
            disabledContentColor = contentColor,
            supportingContentColor = supportingColor,
            selectedSupportingContentColor = supportingColor,
            disabledSupportingContentColor = supportingColor,
        ),
        modifier = modifier
            .fillMaxWidth()
            .semantics { role = Role.Switch },
    )
}
