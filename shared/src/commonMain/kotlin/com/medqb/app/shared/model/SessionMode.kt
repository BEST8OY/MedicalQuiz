package com.medqb.app.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Controls how questions behave and when answers/explanations are revealed during a session.
 */
@Serializable
@SerialName("com.medqb.app.shared.model.SessionMode")
enum class SessionMode(
    val label: String,
    val description: String,
) {
    @SerialName("INSTANT")
    INSTANT(
        label = "Instant",
        description = "Reveal answer immediately on selection",
    ),

    @SerialName("MANUAL")
    MANUAL(
        label = "Manual",
        description = "Select an option, then tap Submit",
    ),

    @SerialName("STUDY")
    STUDY(
        label = "Study",
        description = "Pre-answered with explanations shown; not logged",
    ),
}
