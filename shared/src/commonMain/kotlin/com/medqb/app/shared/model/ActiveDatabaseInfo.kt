package com.medqb.app.shared.model

/**
 * Lightweight identity of the active question bank database.
 *
 * Each open/switch assigns a monotonically increasing [instanceId] so reopening
 * the same database name is distinguishable from the prior connection instance.
 */
data class ActiveDatabaseInfo(
    val name: String,
    val instanceId: Long,
)
