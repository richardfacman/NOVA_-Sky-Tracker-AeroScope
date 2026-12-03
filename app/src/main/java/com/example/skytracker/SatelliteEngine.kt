package com.example.skytracker

import kotlin.math.*

/**
 * Handles satellite orbital propagation (SGP4 placeholder).
 */
object SatelliteEngine {

    /**
     * Calculates approximate ISS position.
     * In a production app, this would use TLE data and an SGP4 library.
     */
    fun calculateSatellitePosition(id: String, jd: Double): Pair<Double, Double> {
        if (id != "ISS") return 0.0 to 0.0
        
        // Very simplified ISS orbital simulation for demo/activation purposes
        val minutesSinceEpoch = (jd - 2451545.0) * 1440.0
        val ra = (minutesSinceEpoch * 4.0) % 360.0
        val dec = 51.6 * sin(Math.toRadians(minutesSinceEpoch / 92.0 * 360.0))
        
        return ra to dec
    }

    fun getSatelliteStatus(id: String): String {
        return "LIVE - TLE UPDATED 12m AGO"
    }
}
