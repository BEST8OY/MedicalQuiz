package com.medqb.app.shared.model

data class DatabaseOpenFailure(
    val dbName: String,
    val message: String,
)
