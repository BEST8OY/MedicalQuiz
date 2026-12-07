package com.medqb.app.shared.ui.dialogs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val CheckboxCornerShape = RoundedCornerShape(2.dp)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SelectionItem(
    label: String,
    state: ItemFilterState,
    shapes: ListItemShapes,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
) {
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>()

    val containerColor by animateColorAsState(
        targetValue = when (state) {
            ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.primaryContainer
            ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.errorContainer
            ItemFilterState.NEUTRAL -> MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = effectsSpec,
        label = "selection_item_container",
    )

    val contentColor by animateColorAsState(
        targetValue = when (state) {
            ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.onPrimaryContainer
            ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.onErrorContainer
            ItemFilterState.NEUTRAL -> MaterialTheme.colorScheme.onSurface
        },
        animationSpec = effectsSpec,
        label = "selection_item_content",
    )

    val supportingColor by animateColorAsState(
        targetValue = when (state) {
            ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.onPrimaryContainer
            ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.onErrorContainer
            ItemFilterState.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = effectsSpec,
        label = "selection_item_supporting",
    )

    SegmentedListItem(
        selected = state != ItemFilterState.NEUTRAL,
        onClick = onClick,
        shapes = shapes,
        verticalAlignment = Alignment.CenterVertically,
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
            selectedContainerColor = containerColor,
            contentColor = contentColor,
            selectedContentColor = contentColor,
            supportingContentColor = supportingColor,
            selectedSupportingContentColor = supportingColor,
        ),
        leadingContent = {
            FilterStateIndicatorBox(state = state)
        },
        content = {
            Text(
                text = label,
                style = if (state != ItemFilterState.NEUTRAL) {
                    MaterialTheme.typography.bodyLargeEmphasized
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = if (count != null && count > 0) {
            {
                Text(
                    text = if (count == 1) "1 question" else "$count questions",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        } else {
            null
        },
    )
}

/**
 * M3-proportioned (18dp, 2dp corner) tri-state indicator shared between list rows and the inline legend.
 */
@Composable
internal fun FilterStateIndicatorBox(
    state: ItemFilterState,
    modifier: Modifier = Modifier,
    boxSize: Dp = 18.dp,
    iconSize: Dp = 14.dp,
    borderWidth: Dp = 2.dp,
) {
    Box(
        modifier = modifier
            .size(boxSize)
            .clip(CheckboxCornerShape)
            .background(
                when (state) {
                    ItemFilterState.INCLUDED -> MaterialTheme.colorScheme.primary
                    ItemFilterState.EXCLUDED -> MaterialTheme.colorScheme.error
                    ItemFilterState.NEUTRAL -> Color.Transparent
                }
            )
            .border(
                width = if (state == ItemFilterState.NEUTRAL) borderWidth else 0.dp,
                color = if (state == ItemFilterState.NEUTRAL) MaterialTheme.colorScheme.outline else Color.Transparent,
                shape = CheckboxCornerShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            ItemFilterState.INCLUDED -> Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(iconSize),
            )
            ItemFilterState.EXCLUDED -> Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onError,
                modifier = Modifier.size(iconSize),
            )
            ItemFilterState.NEUTRAL -> Unit
        }
    }
}
