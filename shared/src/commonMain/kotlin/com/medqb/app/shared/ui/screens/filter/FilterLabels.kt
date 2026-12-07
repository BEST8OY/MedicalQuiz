package com.medqb.app.shared.ui.screens.filter

import com.medqb.app.shared.model.DifficultyTier
import com.medqb.app.shared.model.StatusFilter

internal fun formatSelectionSubtitle(
    selectedCount: Int,
    excludedCount: Int,
    singular: String,
    plural: String,
): String {
    return when {
        selectedCount == 0 && excludedCount == 0 -> "All $plural"
        selectedCount > 0 && excludedCount == 0 -> if (selectedCount == 1) "1 $singular selected" else "$selectedCount selected"
        selectedCount == 0 && excludedCount > 0 -> if (excludedCount == 1) "All except 1 $singular" else "All except $excludedCount"
        else -> "$selectedCount selected \u2022 $excludedCount excluded"
    }
}

internal fun formatDifficultyLabel(selectedTiers: Set<DifficultyTier>): String {
    if (selectedTiers.isEmpty() || selectedTiers.size == DifficultyTier.entries.size) {
        return "All Difficulties"
    }
    if (selectedTiers.size > 2) {
        return "${selectedTiers.size} selected"
    }
    val sorted = selectedTiers.sortedBy { it.ordinal }
    return sorted.joinToString(", ") { it.displayName }
}

internal fun formatStatusFilterLabel(filter: StatusFilter): String {
    if (filter.isAll) return "All Questions"

    val base = if (filter.statuses.size <= 2) {
        filter.statuses
            .sortedBy { it.ordinal }
            .joinToString(" & ") { it.displayName }
    } else {
        "${filter.statuses.size} statuses"
    }

    return if (filter.usesAttemptScope) {
        "$base (${filter.scope.shortLabel})"
    } else {
        base
    }
}
