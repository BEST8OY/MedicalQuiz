package com.medqb.app.shared.platform

import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VlcDiscoveryTest {

    @Test
    fun cachesFirstDiscoveryResultAcrossCalls() {
        val calls = AtomicInteger(0)
        val cache = VlcDiscoveryCache {
            calls.incrementAndGet()
            true
        }

        assertTrue(cache.isAvailable())
        assertTrue(cache.isAvailable())
        assertTrue(cache.isAvailable())
        assertEquals(1, calls.get())
        assertNull(cache.getLastError())
    }

    @Test
    fun capturesExceptionClearsOnRetryAndResetsProperly() {
        val calls = AtomicInteger(0)
        var shouldFail = true
        val cache = VlcDiscoveryCache {
            calls.incrementAndGet()
            if (shouldFail) throw IllegalStateException("libvlc missing")
            true
        }

        assertFalse(cache.isAvailable())
        assertFalse(cache.isAvailable())
        assertEquals(1, calls.get())
        assertEquals("libvlc missing", cache.getLastError())

        shouldFail = false
        assertTrue(cache.retry())
        assertEquals(2, calls.get())
        assertNull(cache.getLastError())

        cache.reset()
        assertNull(cache.getLastError())
        assertTrue(cache.isAvailable())
        assertEquals(3, calls.get())
    }

    @Test
    fun concurrentCallsRemainThreadSafeWithoutExceptions() {
        val calls = AtomicInteger(0)
        val cache = VlcDiscoveryCache {
            calls.incrementAndGet() % 2 == 0
        }
        val threadCount = 8
        val iterationsPerThread = 50
        val pool = Executors.newFixedThreadPool(threadCount)
        try {
            val startGate = CountDownLatch(1)
            val tasks = (0 until threadCount).map { worker ->
                Callable {
                    startGate.await(5, TimeUnit.SECONDS)
                    repeat(iterationsPerThread) { iter ->
                        when ((worker + iter) % 4) {
                            0 -> cache.isAvailable()
                            1 -> cache.retry()
                            2 -> cache.getLastError()
                            else -> cache.reset()
                        }
                    }
                }
            }
            startGate.countDown()
            val futures = tasks.map { pool.submit(it) }
            futures.forEach { it.get(10, TimeUnit.SECONDS) }
        } finally {
            pool.shutdownNow()
        }
    }
}
