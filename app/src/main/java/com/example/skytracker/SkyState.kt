package com.example.skytracker

import java.util.*

/**
 * Central State Model for Sky Tracker.
 * Represents a single point-in-time snapshot of sensors and celestial math.
 */
data class SkyState(
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0,
    val gpsAccuracy: Float = 0f,
    val gpsStatus: GpsStatus = GpsStatus.SEARCHING,
    
    val magneticHeading: Float = 0f,
    val trueHeading: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val declination: Float = 0f,
    val cardinalDirection: String = "N",
    
    val selectedTarget: String = "SIRIUS",
    val targetAzimuth: Double = 0.0,
    val targetAltitude: Double = 0.0,
    val targetVisibility: Boolean = false,
    
    val headingError: Float = 0f,
    val altitudeError: Float = 0f,
    val targetDistance: Float = 0f,
    val isLocked: Boolean = false,
    
    val sensorConfidence: Int = 0,
    val magneticAccuracy: Int = 0,
    val integrityWarning: Boolean = false,
    val anomalyType: AnomalyType = AnomalyType.NORMAL,
    
    val moonAzimuth: Double = 0.0,
    val moonAltitude: Double = 0.0,
    val moonPhase: Double = 0.0,
    val moonPhaseName: String = "",
    
    val activeWaypoint: String = "",
    val waypointBearing: Double = 0.0,
    val waypointDistance: Double = 0.0,
    
    val skyFingerprint: String = "00-00-00-00",
    val networkState: NetworkState = NetworkState.OFFLINE,
    
    val tonightBest: List<Pair<CelestialObject, Int>> = emptyList()
)

enum class AnomalyType {
    NORMAL, SENSOR_ERROR, DATA_ERROR, UNKNOWN
}

enum class NetworkState {
    ONLINE, OFFLINE, SYNCING, STALE
}

enum class GpsStatus {
    SEARCHING, READY, DEGRADED, LOST
}
