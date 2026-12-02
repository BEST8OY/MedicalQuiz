package com.medqb.app.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a text highlight within question content.
 * Highlights are stored per database and question, allowing multiple
 * highlighted ranges per question across question text and explanation.
 */
@Serializable
@SerialName("com.medqb.app.shared.model.TextHighlight")
data class TextHighlight(
    val id: Long = 0,
    val dbName: String,
    val questionId: Long,
    val section: HighlightSection,
    val blockKey: String = "",
    val startOffset: Int,
    val endOffset: Int,
    val highlightedText: String, // Store the actual text for validation on re-parse
    val color: HighlightColor = HighlightColor.YELLOW,
    val createdAt: Long
) {
    /**
     * Check if this highlight overlaps with another range.
     */
    fun overlaps(start: Int, end: Int): Boolean {
        return startOffset < end && endOffset > start
    }

    /**
     * Check if this highlight contains a specific offset.
     */
    fun contains(offset: Int): Boolean {
        return offset in startOffset until endOffset
    }
}

/**
 * Sections of a question that can be highlighted.
 */
@Serializable
@SerialName("com.medqb.app.shared.model.HighlightSection")
enum class HighlightSection {
    @SerialName("QUESTION")
    QUESTION,    // Main question text
    @SerialName("EXPLANATION")
    EXPLANATION; // Explanation/rationale text

    companion object {
        fun fromName(name: String): HighlightSection {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: QUESTION
        }
    }
}

/**
 * Predefined highlight colors for text highlighting.
 */
@Serializable
@SerialName("com.medqb.app.shared.model.HighlightColor")
enum class HighlightColor(val hex: String, val displayName: String) {
    @SerialName("YELLOW")
    YELLOW("#FFEB3B", "Yellow"),
    @SerialName("GREEN")
    GREEN("#4CAF50", "Green"),
    @SerialName("BLUE")
    BLUE("#2196F3", "Blue"),
    @SerialName("PINK")
    PINK("#E91E63", "Pink"),
    @SerialName("ORANGE")
    ORANGE("#FF9800", "Orange");

    companion object {
        fun fromHex(hex: String): HighlightColor {
            return entries.find { it.hex.equals(hex, ignoreCase = true) } ?: YELLOW
        }

        fun fromName(name: String): HighlightColor {
            return entries.find { it.name.equals(name, ignoreCase = true) } ?: YELLOW
        }
    }
}
