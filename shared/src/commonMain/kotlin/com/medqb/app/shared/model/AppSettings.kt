package com.medqb.app.shared.model

data class AppSettings(
    val showMetadata: Boolean,
    val fontScalePreference: Float?,
    val isLoggingEnabled: Boolean,
    val submissionMode: SubmissionMode,
)
