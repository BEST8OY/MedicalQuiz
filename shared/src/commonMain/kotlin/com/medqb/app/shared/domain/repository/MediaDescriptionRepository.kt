package com.medqb.app.shared.domain.repository

import com.medqb.app.shared.model.MediaDescription

/**
 * Provides the bundled media descriptions (title + description) shown in the
 * media viewer. Implementations cache the parsed payload.
 */
interface MediaDescriptionRepository {
    suspend fun load(): Map<String, MediaDescription>
}
