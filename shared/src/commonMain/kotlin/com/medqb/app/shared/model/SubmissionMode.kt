package com.medqb.app.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("com.medqb.app.shared.model.SubmissionMode")
enum class SubmissionMode {
    @SerialName("INSTANT")
    INSTANT,

    @SerialName("MANUAL")
    MANUAL,
}
