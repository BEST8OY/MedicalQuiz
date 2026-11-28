package com.medqb.app.shared.domain.media

import com.medqb.app.shared.domain.repository.MediaDescriptionRepository
import com.medqb.app.shared.model.MediaDescription

class ResolveMediaDescriptionUseCase(
    private val mediaDescriptionRepository: MediaDescriptionRepository,
) {
    suspend fun loadAll(): Map<String, MediaDescription> =
        mediaDescriptionRepository.load()

    suspend operator fun invoke(fileName: String): MediaDescription? =
        resolve(loadAll(), fileName)

    fun resolve(descriptions: Map<String, MediaDescription>, fileName: String): MediaDescription? =
        descriptions[fileName]
}
