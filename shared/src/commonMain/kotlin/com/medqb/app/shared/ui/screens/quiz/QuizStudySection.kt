package com.medqb.app.shared.ui.screens.quiz

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.ui.icons.AppIcons
import com.medqb.app.shared.ui.icons.DoctorAvatarVectors
import com.medqb.app.shared.ui.richtext.RichText
import com.medqb.app.shared.ui.richtext.rememberRichTextPalette
import com.medqb.app.shared.ui.theme.exitSpatialSpec

internal val DoctorAvatars = DoctorAvatarVectors.all

/**
 * Maps a [questionId] and per-session [doctorAvatarSeed] to a deterministic, well-mixed index in
 * `0 until poolSize` using SplitMix64 bit-mixing so sequential/strided IDs distribute evenly
 * within a session while shuffling across different quiz sessions.
 */
internal fun doctorAvatarIndex(
    questionId: Long,
    doctorAvatarSeed: Long = 0L,
    poolSize: Int = DoctorAvatars.size,
): Int {
    if (questionId == 0L || poolSize <= 1) return 0
    var z = (questionId xor doctorAvatarSeed) + 0x9E3779B97F4A7C15uL.toLong()
    z = (z xor (z ushr 30)) * 0xBF58476D1CE4E5B9uL.toLong()
    z = (z xor (z ushr 27)) * 0x94D049BB133111EBuL.toLong()
    z = z xor (z ushr 31)
    return ((z ushr 1) % poolSize).toInt()
}

/**
 * Connected M3 Expressive study tools section positioned between the Question and Answer options.
 *
 * Consists of:
 * 1. A connected [ButtonGroup] with balanced peer styling:
 *    - Key Info (toggleable item)
 *    - Attending Tip (toggleable item)
 *    - Labs (toggleable item)
 * 2. An Attending's Tip [Card] showing a per-session doctor avatar on the upper left
 *    and the formatted rich-text clinical pearl next to it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuizStudySection(
    questionId: Long = 0L,
    doctorAvatarSeed: Long = 0L,
    hasKeyInfo: Boolean = true,
    isKeyInfoActive: Boolean,
    onToggleKeyInfo: () -> Unit,
    hasAttendingTip: Boolean,
    isAttendingTipActive: Boolean,
    onToggleAttendingTip: () -> Unit,
    hasLabs: Boolean = true,
    onOpenLabs: () -> Unit,
    hintHtml: String? = null,
    linkHandler: (String) -> Unit = {},
    mediaClick: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    if (!hasKeyInfo && !hasAttendingTip && !hasLabs) return

    val motionScheme = MaterialTheme.motionScheme
    val defaultEffectsSpec = motionScheme.defaultEffectsSpec<Float>()
    val defaultSpatialSpec = motionScheme.defaultSpatialSpec<IntSize>()

    val avatar = remember(questionId, doctorAvatarSeed) {
        DoctorAvatars[doctorAvatarIndex(questionId, doctorAvatarSeed)]()
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasKeyInfo || hasAttendingTip) {
                ButtonGroup(
                    overflowIndicator = {
                        ButtonGroupDefaults.OverflowIndicator(menuState = it)
                    },
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio,
                ) {
                    if (hasKeyInfo) {
                        toggleableItem(
                            checked = isKeyInfoActive,
                            label = "Key info",
                            onCheckedChange = { onToggleKeyInfo() },
                            weight = 1f,
                            icon = {
                                Icon(
                                    imageVector = if (isKeyInfoActive) AppIcons.Filled.VpnKey else AppIcons.Outlined.VpnKey,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .testTag("quiz_action_key_info")
                                )
                            }
                        )
                    }

                    if (hasAttendingTip) {
                        toggleableItem(
                            checked = isAttendingTipActive,
                            label = "Attending tip",
                            onCheckedChange = { onToggleAttendingTip() },
                            weight = 1.25f,
                            icon = {
                                Icon(
                                    imageVector = if (isAttendingTipActive) AppIcons.Filled.Lightbulb else AppIcons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .testTag("quiz_action_attending_tip")
                                )
                            }
                        )
                    }
                }
            }

            if (hasLabs) {
                val isOnlyButton = !hasKeyInfo && !hasAttendingTip
                FilledTonalButton(
                    onClick = onOpenLabs,
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                    modifier = Modifier
                        .then(if (isOnlyButton) Modifier.weight(1f) else Modifier)
                        .testTag("quiz_action_labs"),
                ) {
                    Icon(
                        imageVector = AppIcons.Outlined.Science,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(ButtonDefaults.IconSpacing))
                    Text(
                        text = "Labs",
                        maxLines = 1,
                    )
                }
            }
        }

        // Attending's Tip Card
        AnimatedVisibility(
            visible = isAttendingTipActive && !hintHtml.isNullOrBlank(),
            enter = fadeIn(animationSpec = defaultEffectsSpec) +
                expandVertically(
                    animationSpec = defaultSpatialSpec,
                    expandFrom = Alignment.Top
                ),
            exit = fadeOut(animationSpec = motionScheme.fastEffectsSpec()) +
                shrinkVertically(
                    animationSpec = exitSpatialSpec(stiffness = Spring.StiffnessMedium),
                    shrinkTowards = Alignment.Top
                ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .testTag("attending_tip_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Image(
                        imageVector = avatar,
                        contentDescription = "Attending doctor avatar",
                        modifier = Modifier
                            .size(width = 48.dp, height = 53.dp)
                            .testTag("attending_doctor_avatar"),
                        contentScale = ContentScale.Fit
                    )

                    val hintPalette = rememberRichTextPalette(
                        dictionaryText = MaterialTheme.colorScheme.secondary,
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        RichText(
                            html = hintHtml.orEmpty(),
                            onLinkClick = linkHandler,
                            onMediaWithOwnerClick = mediaClick,
                            mediaOwnerPrefix = "q$questionId:hint",
                            showSelectedHighlight = isKeyInfoActive,
                            palette = hintPalette
                        )
                    }
                }
            }
        }
    }
}
