package com.example.skytracker

import kotlin.math.*

/**
 * Lunar position and phase calculator.
 */
object MoonEngine {

    /**
     * Approximate Moon RA/Dec (Degrees)
     */
    fun calculateMoonPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451543.5
        
        // Moon orbital elements (approximate)
        val L = (218.316 + 13.176396 * d) % 360
        val M = (134.963 + 13.064993 * d) % 360
        val F = (93.272 + 13.229350 * d) % 360
        
        val lon = L + 6.289 * sin(Math.toRadians(M))
        val lat = 5.128 * sin(Math.toRadians(F))
        
        // Convert ecliptic to equatorial
        val obq = 23.439 - 0.0000004 * d
        val ra = atan2(sin(Math.toRadians(lon)) * cos(Math.toRadians(obq)) - tan(Math.toRadians(lat)) * sin(Math.toRadians(obq)), cos(Math.toRadians(lon)))
        val dec = asin(sin(Math.toRadians(lat)) * cos(Math.toRadians(obq)) + cos(Math.toRadians(lat)) * sin(Math.toRadians(obq)) * sin(Math.toRadians(lon)))
        
        return Pair(Math.toDegrees(ra), Math.toDegrees(dec))
    }

    fun calculateMoonPhase(jd: Double): Double {
        val d = jd - 2451550.1 // Reference New Moon
        val period = 29.530588853
        return ((d / period) % 1.0).let { if (it < 0) it + 1.0 else it }
    }

    fun getPhaseName(phase: Double): String = when {
        phase < 0.03 || phase > 0.97 -> "New Moon"
        phase < 0.22 -> "Waxing Crescent"
        phase < 0.28 -> "First Quarter"
        phase < 0.47 -> "Waxing Gibbous"
        phase < 0.53 -> "Full Moon"
        phase < 0.72 -> "Waning Gibbous"
        phase < 0.78 -> "Third Quarter"
        else -> "Waning Crescent"
    }
}
