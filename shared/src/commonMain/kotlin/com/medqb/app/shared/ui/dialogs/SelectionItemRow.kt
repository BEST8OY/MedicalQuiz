package com.medqb.app.shared.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SelectionItem(
    label: String,
    state: ItemFilterState,
    shapes: ListItemShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (state) {
        ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.primaryContainer
        ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.errorContainer
        ItemFilterState.NEUTRAL -> MaterialTheme.colorScheme.surfaceContainer
    }

    val contentColor = when (state) {
        ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.onPrimaryContainer
        ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.onErrorContainer
        ItemFilterState.NEUTRAL -> MaterialTheme.colorScheme.onSurface
    }

    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                role = Role.Checkbox
                stateDescription = when (state) {
                    ItemFilterState.INCLUDED -> "Included"
                    ItemFilterState.EXCLUDED -> "Excluded"
                    ItemFilterState.NEUTRAL -> "Not selected"
                }
            },
        colors = ListItemDefaults.segmentedColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(
                        when (state) {
                            ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.primary
                            ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.error
                            ItemFilterState.NEUTRAL -> Color.Transparent
                        }
                    )
                    .border(
                        width = if (state == ItemFilterState.NEUTRAL) 1.5.dp else 0.dp,
                        color = if (state == ItemFilterState.NEUTRAL) MaterialTheme.colorScheme.outline else Color.Transparent,
                        shape = MaterialTheme.shapes.extraSmall,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when (state) {
                    ItemFilterState.INCLUDED -> Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                    ItemFilterState.EXCLUDED -> Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(14.dp),
                    )
                    ItemFilterState.NEUTRAL -> Unit
                }
            }
        },
        content = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (state != ItemFilterState.NEUTRAL) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            when (state) {
                ItemFilterState.INCLUDED -> {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clearAndSetSemantics {},
                    ) {
                        Text(
                            text = "INCLUDE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                ItemFilterState.EXCLUDED -> {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .clearAndSetSemantics {},
                    ) {
                        Text(
                            text = "EXCLUDE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                ItemFilterState.NEUTRAL -> Unit
            }
        }
    )
}
