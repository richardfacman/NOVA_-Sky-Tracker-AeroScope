package com.example.skytracker.astronomy.demo

object SatelliteFeatureFlag {
    @Volatile
    var SATELLITES_VERIFIED: Boolean = false

    @Volatile
    var SATELLITES_LEO_VERIFIED: Boolean = true

    fun isSatelliteFeatureEnabled(): Boolean = SATELLITES_VERIFIED

    fun isLeoSatelliteFeatureEnabled(): Boolean = SATELLITES_LEO_VERIFIED

    fun isSupportedOrbitalPeriod(periodMinutes: Double): Boolean = periodMinutes < 225.0
}
