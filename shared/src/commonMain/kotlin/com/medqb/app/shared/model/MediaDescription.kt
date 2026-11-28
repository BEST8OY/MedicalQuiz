package com.medqb.app.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class MediaDescription(
    val imageName: String,
    val title: String,
    val description: String
)
