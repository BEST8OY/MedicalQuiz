package com.medqb.app.shared.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.model.FontScalePresets
import com.medqb.app.shared.ui.components.ContentMaxWidth
import com.medqb.app.shared.ui.components.ResponsiveContentContainer
import com.medqb.app.shared.ui.components.ToggleSegmentedListItem
import com.medqb.app.shared.ui.icons.AppIcons
import com.medqb.app.shared.ui.richtext.scaledBy

private data class FontScalePreset(
    val scale: Float,
    val shortLabel: String,
    val label: String,
)

private val fontScalePresetOptions = listOf(
    FontScalePreset(FontScalePresets.COMPACT, "0.9×", "Compact"),
    FontScalePreset(FontScalePresets.DEFAULT, "1.0×", "Default"),
    FontScalePreset(FontScalePresets.LARGE, "1.15×", "Large"),
    FontScalePreset(FontScalePresets.EXTRA_LARGE, "1.3×", "Extra large"),
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    showMetadata: Boolean,
    fontScalePreference: Float?,
    onShowMetadataToggle: (Boolean) -> Unit,
    onFontScaleChange: (Float?) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme

    val useSystemSize = fontScalePreference == null
    val currentScale = fontScalePreference ?: FontScalePresets.DEFAULT
    val selectedPreset = presetForScale(currentScale)

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(AppIcons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )
        },
    ) { padding ->
        ResponsiveContentContainer(
            maxWidth = ContentMaxWidth.Readable,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Section 1: Quiz Experience
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Quiz Experience",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp),
                    )

                    ToggleSegmentedListItem(
                        title = "Show metadata",
                        description = "Display subjects and systems after answering",
                        checked = showMetadata,
                        onCheckedChange = onShowMetadataToggle,
                    )
                }

                // Section 2: Appearance & Accessibility
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Appearance & Accessibility",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp),
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        ToggleSegmentedListItem(
                            title = "Use system font size",
                            description = "Match the font size to your device system settings",
                            checked = useSystemSize,
                            shapes = ListItemDefaults.segmentedShapes(
                                index = 0,
                                count = if (useSystemSize) 1 else 2,
                            ),
                            onCheckedChange = { checked ->
                                if (checked) {
                                    onFontScaleChange(null)
                                } else {
                                    onFontScaleChange(FontScalePresets.DEFAULT)
                                }
                            },
                        )

                        AnimatedVisibility(
                            visible = !useSystemSize,
                            enter = fadeIn(animationSpec = motionScheme.defaultEffectsSpec()) +
                                expandVertically(
                                    animationSpec = motionScheme.defaultSpatialSpec(),
                                    expandFrom = Alignment.Top,
                                ),
                            exit = fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                                shrinkVertically(
                                    animationSpec = motionScheme.defaultEffectsSpec(),
                                    shrinkTowards = Alignment.Top,
                                ),
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                shape = ListItemDefaults.segmentedShapes(index = 1, count = 2).shape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Text(
                                            text = "Reading text size",
                                            style = MaterialTheme.typography.titleSmallEmphasized,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = "${selectedPreset.label} · ${selectedPreset.shortLabel}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(
                                            ButtonGroupDefaults.ConnectedSpaceBetween,
                                        ),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        fontScalePresetOptions.forEachIndexed { index, preset ->
                                            val shapes = when (index) {
                                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                fontScalePresetOptions.lastIndex ->
                                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                            }
                                            ToggleButton(
                                                checked = preset.scale == selectedPreset.scale,
                                                onCheckedChange = {
                                                    if (preset.scale != currentScale) {
                                                        onFontScaleChange(preset.scale)
                                                    }
                                                },
                                                shapes = shapes,
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .semantics {
                                                        contentDescription = "${preset.label} ${preset.shortLabel}"
                                                    },
                                            ) {
                                                Text(
                                                    text = preset.shortLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }

                                    LivePreviewCard(currentScale = currentScale)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                            .semantics(mergeDescendants = true) {},
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = AppIcons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp),
                        )
                        Text(
                            text = "Custom typography sizes apply exclusively to medical questions, answers, and media rich text descriptions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LivePreviewCard(currentScale: Float) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "LIVE PREVIEW",
                style = MaterialTheme.typography.labelSmallEmphasized,
                color = MaterialTheme.colorScheme.secondary,
            )

            Text(
                text = "A 62-year-old female presents with progressive shortness of breath, bilateral ankle swelling, and orthopnea.",
                style = MaterialTheme.typography.bodyMediumEmphasized.scaledBy(currentScale),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                PreviewAnswerRow(
                    letter = "A",
                    label = "Congestive Heart Failure",
                    currentScale = currentScale,
                )
                PreviewAnswerRow(
                    letter = "B",
                    label = "Acute Pulmonary Embolism",
                    currentScale = currentScale,
                )
            }
        }
    }
}

@Composable
private fun PreviewAnswerRow(
    letter: String,
    label: String,
    currentScale: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraSmall,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(20.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.scaledBy(currentScale),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun presetForScale(scale: Float): FontScalePreset =
    fontScalePresetOptions.firstOrNull { it.scale == scale } ?: fontScalePresetOptions[1]
