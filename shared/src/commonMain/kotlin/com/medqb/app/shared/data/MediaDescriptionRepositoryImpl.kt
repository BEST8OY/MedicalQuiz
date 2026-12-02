package com.medqb.app.shared.data

import com.medqb.app.shared.domain.repository.MediaDescriptionRepository
import com.medqb.app.shared.model.MediaDescription
import com.medqb.app.shared.platform.Logger
import kotlin.concurrent.Volatile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal class MediaDescriptionRepositoryImpl(
    private val ioDispatcher: CoroutineDispatcher,
    private val readDescriptionsBytes: suspend () -> ByteArray,
) : MediaDescriptionRepository {
    @Volatile
    private var cachedDescriptions: Map<String, MediaDescription>? = null
    private val mutex = Mutex()

    override suspend fun load(): Map<String, MediaDescription> {
        cachedDescriptions?.let { return it }

        return withContext(ioDispatcher) {
            mutex.withLock {
                cachedDescriptions?.let { return@withLock it }

                try {
                    val bytes = readDescriptionsBytes()
                    val jsonString = bytes.decodeToString()

                    val array = Json.parseToJsonElement(jsonString).jsonArray
                    val entries = mutableMapOf<String, MediaDescription>()

                    for (element in array) {
                        val obj = element.jsonObject
                        val imageName = obj["image_name"]?.jsonPrimitive?.contentOrNull ?: continue
                        val description = obj["description"]?.jsonPrimitive?.contentOrNull ?: continue

                        if (imageName.isBlank() || description.isBlank()) continue

                        val title = obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty()

                        entries[imageName] = MediaDescription(
                            imageName = imageName,
                            title = title,
                            description = description
                        )
                    }
                    cachedDescriptions = entries
                    entries
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logger.e("MediaDescriptionRepository", "Failed to load media descriptions", e)
                    emptyMap()
                }
            }
        }
    }
}
