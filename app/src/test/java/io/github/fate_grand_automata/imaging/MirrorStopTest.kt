package io.github.fate_grand_automata.imaging

import io.github.fate_grand_automata.runner.stopAfterCaptureRelease
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MirrorStopTest {
    @Test
    fun `explicit projection stop wakes the reader and releases the display before foreground exit`() {
        val lock = Any()
        val readerWaiting = CountDownLatch(1)
        val firstFrame = CountDownLatch(1)
        val events = mutableListOf<String>()
        lateinit var stop: MirrorStop
        stop = MirrorStop(lock, firstFrame::countDown) {
            events += "release display"
            // A synchronous mirror callback must not dispose the borrowed image.
            if (!stop.requested) events += "dispose borrowed image"
        }
        val pool = Executors.newSingleThreadExecutor()
        try {
            val reader = pool.submit {
                synchronized(lock) {
                    readerWaiting.countDown()
                    check(firstFrame.await(5, TimeUnit.SECONDS))
                    check(stop.requested)
                    events += "reader awake"
                }
            }
            assertTrue(readerWaiting.await(5, TimeUnit.SECONDS))
            stop.stop()
            events += "foreground exit"
            reader.get(5, TimeUnit.SECONDS)
            stop.stop()
            assertEquals(listOf("reader awake", "release display", "foreground exit"), events)
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun `teardown can retry a failed display release`() {
        var attempts = 0
        val stop = MirrorStop(Any(), {}) { check(++attempts != 1) }
        var foreground = true
        val exitForeground = { foreground = false; true }
        assertFalse(stopAfterCaptureRelease(stop::stop, exitForeground))
        assertTrue(foreground)
        assertTrue(stop.requested)
        assertTrue(stopAfterCaptureRelease(stop::stop, exitForeground))
        assertFalse(foreground)
        stop.stop()
        assertEquals(2, attempts)
    }
}
