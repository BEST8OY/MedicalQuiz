package com.medqb.app.shared.model

enum class SnackbarDuration {
    Short,
    Long,
    Indefinite,
}

sealed interface SnackbarMessage {
    val message: String

    data class Simple(override val message: String) : SnackbarMessage

    data class Action(
        override val message: String,
        val actionLabel: String,
        val duration: SnackbarDuration = SnackbarDuration.Long,
        val onActionPerformed: suspend () -> Unit,
    ) : SnackbarMessage
}

sealed interface SnackbarEvent {
    data class Show(val message: SnackbarMessage) : SnackbarEvent
    data object Dismiss : SnackbarEvent
}
