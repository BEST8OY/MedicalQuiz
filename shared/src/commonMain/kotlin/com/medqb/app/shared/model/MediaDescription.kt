package com.medqb.app.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("com.medqb.app.shared.model.MediaDescription")
data class MediaDescription(
    val imageName: String,
    val title: String,
    val description: String
)
