package com.medqb.app.shared.ui.screens.quiz.labs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.dialogs.components.MedQBModalBottomSheet

private const val ANALYTE_WEIGHT = 1.35f
private const val REFERENCE_WEIGHT = 1.25f
private const val SI_WEIGHT = 1.1f
private val TableCornerRadius = 12.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LabsBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    initialCategory: LabCategory = LabCategory.SERUM,
) {
    var selectedCategory by rememberSaveable { mutableStateOf(initialCategory) }

    MedQBModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("labs_bottom_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Normal Laboratory Values",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Standard clinical reference ranges",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("labs_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close lab values",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // 4 Tabs: Serum, Cerebrospinal, Blood, Urine and BMI
            val categories = remember { LabCategory.entries }
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedCategory.ordinal,
                edgePadding = 24.dp,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("labs_tab_row"),
            ) {
                categories.forEach { category ->
                    val selected = category == selectedCategory
                    Tab(
                        selected = selected,
                        onClick = { selectedCategory = category },
                        text = {
                            Text(
                                text = category.displayName,
                                style = if (selected) {
                                    MaterialTheme.typography.titleSmallEmphasized
                                } else {
                                    MaterialTheme.typography.titleSmall
                                },
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.testTag("labs_tab_${category.name.lowercase()}"),
                    )
                }
            }

            // Reference Table Content
            val sections = remember(selectedCategory) { LabReferenceData.sectionsFor(selectedCategory) }
            val listState = remember(selectedCategory) { LazyListState() }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .testTag("labs_table_${selectedCategory.name.lowercase()}"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                sections.forEachIndexed { sectionIndex, section ->
                    if (sectionIndex > 0) {
                        item(key = "section_spacer_$sectionIndex") {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    item(key = "section_header_${section.title}") {
                        LabTableHeaderRow(
                            analyteHeader = section.title,
                            referenceHeader = section.referenceHeader,
                            siHeader = section.siHeader,
                        )
                    }

                    var stripeIndex = 0
                    section.rows.forEachIndexed { rowIndex, row ->
                        if (row is LabTableRow.Entry && !row.isContinuation) {
                            stripeIndex++
                        }
                        val alternateBackground = stripeIndex % 2 == 0
                        val isLastInSection = rowIndex == section.rows.lastIndex
                        val isNextContinuation =
                            (section.rows.getOrNull(rowIndex + 1) as? LabTableRow.Entry)?.isContinuation == true

                        item(key = "${section.title}_row_$rowIndex") {
                            when (row) {
                                is LabTableRow.GroupHeader -> LabGroupHeaderRow(title = row.title)
                                is LabTableRow.Entry -> LabEntryRow(
                                    entry = row,
                                    alternateBackground = alternateBackground,
                                    showBottomDivider = !isLastInSection && !isNextContinuation,
                                    isLastInSection = isLastInSection,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabTableHeaderRow(
    analyteHeader: String,
    referenceHeader: String,
    siHeader: String,
) {
    val shape = RoundedCornerShape(topStart = TableCornerRadius, topEnd = TableCornerRadius)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = analyteHeader,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(ANALYTE_WEIGHT),
            )
            Text(
                text = referenceHeader,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(REFERENCE_WEIGHT),
            )
            Text(
                text = siHeader,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(SI_WEIGHT),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
private fun LabGroupHeaderRow(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Composable
private fun LabEntryRow(
    entry: LabTableRow.Entry,
    alternateBackground: Boolean,
    showBottomDivider: Boolean,
    isLastInSection: Boolean,
) {
    val backgroundColor = if (alternateBackground) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val shape = if (isLastInSection) {
        RoundedCornerShape(bottomStart = TableCornerRadius, bottomEnd = TableCornerRadius)
    } else {
        RoundedCornerShape(0.dp)
    }
    val topPadding = if (entry.isContinuation) 2.dp else 8.dp
    val bottomPadding = when {
        isLastInSection -> 10.dp
        showBottomDivider -> 8.dp
        else -> 2.dp
    }

    val cellTextStyle = MaterialTheme.typography.bodySmall.copy(
        hyphens = Hyphens.Auto,
        lineBreak = LineBreak.Paragraph,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(backgroundColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = topPadding, bottom = bottomPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                text = entry.analyte,
                style = cellTextStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(ANALYTE_WEIGHT)
                    .padding(start = if (entry.isIndented && !entry.isContinuation) 12.dp else 0.dp),
            )
            Text(
                text = entry.referenceRange,
                style = cellTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(REFERENCE_WEIGHT)
                    .padding(start = if (entry.isIndented && entry.isContinuation) 12.dp else 0.dp),
            )
            Text(
                text = entry.siReference,
                style = cellTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(SI_WEIGHT),
            )
        }
        if (showBottomDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        }
    }
}
