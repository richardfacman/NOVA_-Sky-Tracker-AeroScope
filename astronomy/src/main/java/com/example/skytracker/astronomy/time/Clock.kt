package com.example.skytracker.astronomy.time

interface Clock {
    fun currentTimeMillis(): Long
}

class SystemClock : Clock {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

class FakeClock(private var initialTimeMillis: Long = 0L) : Clock {
    override fun currentTimeMillis(): Long = initialTimeMillis

    fun advanceBy(millis: Long) {
        initialTimeMillis += millis
    }

    fun setTime(millis: Long) {
        initialTimeMillis = millis
    }
}
