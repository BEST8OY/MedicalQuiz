package com.medqb.app.shared.data

import com.medqb.app.shared.model.MediaDescription
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest

class MediaDescriptionRepositoryImplTest {

    @Test
    fun parsesValidEntriesSkipsBlanksDefaultsMissingTitleAndCachesResult() = runTest {
        val loadCalls = AtomicInteger(0)
        val payload = """
            [
              {"image_name": "ecg.png", "title": "Sinus Rhythm", "description": "Normal P waves"},
              {"image_name": "xray.png", "description": "Chest radiograph"},
              {"image_name": "   ", "title": "Blank name", "description": "Ignored"},
              {"image_name": "blank_desc.png", "title": "T", "description": "  "},
              {"image_name": "missing_desc.png", "title": "T"}
            ]
        """.trimIndent().encodeToByteArray()

        val repository = MediaDescriptionRepositoryImpl(
            ioDispatcher = StandardTestDispatcher(testScheduler),
            readDescriptionsBytes = {
                loadCalls.incrementAndGet()
                payload
            },
        )

        val first = repository.load()
        val second = repository.load()

        assertEquals(1, loadCalls.get())
        assertEquals(2, first.size)
        assertEquals(
            MediaDescription(
                imageName = "ecg.png",
                title = "Sinus Rhythm",
                description = "Normal P waves",
            ),
            first["ecg.png"],
        )
        assertEquals(
            MediaDescription(
                imageName = "xray.png",
                title = "",
                description = "Chest radiograph",
            ),
            first["xray.png"],
        )
        assertEquals(first, second)
    }

    @Test
    fun failureAndMalformedJsonReturnEmptyWithoutPoisoningCache() = runTest {
        val calls = AtomicInteger(0)
        val repository = MediaDescriptionRepositoryImpl(
            ioDispatcher = StandardTestDispatcher(testScheduler),
            readDescriptionsBytes = {
                when (calls.incrementAndGet()) {
                    1 -> throw IllegalStateException("IO error")
                    2 -> "not-json".encodeToByteArray()
                    else -> """[{"image_name": "ok.png", "title": "OK", "description": "Recovered"}]"""
                        .encodeToByteArray()
                }
            },
        )

        assertTrue(repository.load().isEmpty())
        assertTrue(repository.load().isEmpty())

        val recovered = repository.load()
        assertEquals(3, calls.get())
        assertEquals("Recovered", recovered["ok.png"]?.description)
    }

    @Test
    fun cancellationExceptionPropagatesInsteadOfReturningEmptyMap() = runTest {
        val repository = MediaDescriptionRepositoryImpl(
            ioDispatcher = StandardTestDispatcher(testScheduler),
            readDescriptionsBytes = { throw CancellationException("cancelled") },
        )

        assertFailsWith<CancellationException> {
            repository.load()
        }
    }
}
