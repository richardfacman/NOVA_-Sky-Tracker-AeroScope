package com.example.skytracker.astronomy.time

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockTest {

    @Test
    fun testSystemClockReturnsCurrentTimestamp() {
        val systemClock = SystemClock()
        val time = systemClock.currentTimeMillis()
        assertTrue(time > 0L)
    }

    @Test
    fun testFakeClockTimeManipulation() {
        val fakeClock = FakeClock(1000L)
        assertEquals(1000L, fakeClock.currentTimeMillis())

        fakeClock.advanceBy(500L)
        assertEquals(1500L, fakeClock.currentTimeMillis())

        fakeClock.setTime(5000L)
        assertEquals(5000L, fakeClock.currentTimeMillis())
    }
}
