package com.example.skytracker.astronomy.core

object DeltaT {
    /**
     * Estimates Delta T (TT - UT1) in seconds for a given year.
     */
    fun estimateSeconds(year: Int): Double {
        return when {
            year in 2005..2050 -> {
                val t = year - 2000
                62.92 + 0.32217 * t + 0.005589 * t * t
            }
            year in 1800..2004 -> {
                val t = year - 2000
                102.3 + 123.5 * (t / 100.0) + 42.5 * (t / 100.0) * (t / 100.0)
            }
            else -> 69.0 // Baseline fallback
        }
    }
}
