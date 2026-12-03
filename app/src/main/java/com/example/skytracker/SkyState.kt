package com.example.skytracker

import java.util.UUID

/**
 * NOVA — Central Reactive State Model.
 * Manages spatial intelligence, sensor fusion, astronomical calculations,
 * AI classification, sky missions, and environment models.
 */
data class SkyState(
    val timestamp: Long = System.currentTimeMillis(),
    val isOffline: Boolean = false,
    val userMode: UserMode = UserMode.BEGINNER,

    // Position & Environment Context
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0,
    val locationName: String = "Current Horizon",
    val gpsAccuracy: Float = 0f,
    val gpsStatus: GpsStatus = GpsStatus.SEARCHING,
    val cloudCover: Int = 12,
    val surfaceTemp: Float = 24.5f,
    val airTracks: Int = 12,
    val seaTracks: Int = 4,
    val terrainElevation: Double = 0.0,
    val isTargetBlocked: Boolean = false,

    // Orientation & Sensor Fusion
    val magneticHeading: Float = 0f,
    val trueHeading: Float = 0f,
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val declination: Float = 0f,
    val cardinalDirection: String = "N",
    val sensorConfidenceScore: Int = 0,
    val confidenceLevel: ConfidenceLevel = ConfidenceLevel.LOW,
    val confidenceReason: String = "Initializing sensors...",
    val magneticAccuracy: Int = 0,
    val magneticInterferenceWarning: Boolean = false,
    val integrityWarning: Boolean = false,
    val anomalyType: AnomalyType = AnomalyType.NORMAL,
    val skyFingerprint: String = "00-00-00-00",

    // Night Mode & Guardian HUD
    val nightMode: NightMode = NightMode.DAY,
    val batteryPercentage: Int = 100,
    val isDemoMode: Boolean = false,

    // Core Home: "WHAT'S ABOVE YOU?"
    val visibleStarsCount: Int = 0,
    val visiblePlanetsCount: Int = 0,
    val visibleSatellitesCount: Int = 0,
    val overheadAircraftCount: Int = 0,
    val moonAltitude: Double = 0.0,
    val moonAzimuth: Double = 0.0,
    val moonPhase: Double = 0.0,
    val moonPhaseName: String = "New Moon",
    val moonIlluminationPercent: Int = 0,
    val homeSummaryText: String = "Analyzing the sky above you...",

    // AI Sky Lens & "WHAT AM I LOOKING AT?"
    val selectedTargetId: String = "SIRIUS",
    val selectedTargetName: String = "Sirius",
    val selectedTargetType: ObjectType = ObjectType.STAR,
    val selectedTarget: String = "Sirius",
    val targetAzimuth: Double = 0.0,
    val targetAltitude: Double = 0.0,
    val targetDistanceStr: String = "8.6 ly",
    val targetMagnitude: Float = -1.46f,
    val targetVisibility: Boolean = false,
    val headingError: Float = 0f,
    val altitudeError: Float = 0f,
    val targetDistance: Float = 0f,
    val angularDistance: Float = 0f,
    val isLocked: Boolean = false,
    val lensClassification: ProbabilisticClassification? = null,
    val lensAiExplanation: String? = null,
    val isAiLoading: Boolean = false,

    // Mystery Sky Mode: "WHAT IS THAT?"
    val isMysteryModeActive: Boolean = false,
    val mysteryClassification: MysteryAnalysisResult? = null,
    
    // Tonight's Sky AI Forecast
    val skyVisibilityScore: Int = 85,
    val visibilityQualifier: String = "Excellent",
    val tonightSkyStory: String = "Clear dark skies expected tonight. Sirius and Orion offer prime viewing.",
    val bestObservationWindow: String = "9:30 PM - 10:15 PM",
    
    // Light Pollution & Bortle Scale
    val bortleScaleCategory: Int = 4,
    val lightPollutionDescription: String = "Suburban Sky (Bortle 4) — Good viewing for bright stars and planets.",

    // Navigation & Waypoints
    val activeWaypoint: String = "",
    val waypointBearing: Double = 0.0,
    val waypointDistance: Double = 0.0,

    // Satellites
    val issPosition: Pair<Double, Double> = 0.0 to 0.0,
    val issStatus: String = "LIVE - TLE UPDATED 12m AGO",
    val satellitePasses: List<SatellitePass> = emptyList(),

    // Sky Missions & Scientific Gamification
    val currentXp: Int = 450,
    val userLevel: Int = 2,
    val streakDays: Int = 3,
    val activeMissions: List<SkyMission> = emptyList(),
    
    // Sky Memory (Observation Journal)
    val savedObservations: List<SkyObservation> = emptyList(),
    
    // Overhead Aircraft (AeroScope Integration)
    val overheadAircraftList: List<OverheadAircraft> = emptyList(),
    val isFlightDataSimulated: Boolean = true,
    
    // Personal Sky Twin
    val skyTwinTimeOffsetHours: Int = 0,
    val skyTwinCustomLocation: String? = null,

    // Global Sky Explorer
    val activeGlobalObserverCount: Int = 12421,

    // Catalog & Rankings
    val visibleStars: List<Pair<String, Pair<Double, Double>>> = emptyList(),
    val tonightBest: List<Pair<CelestialObject, Int>> = emptyList()
)

enum class UserMode {
    BEGINNER, EXPLORER, RESEARCHER
}

enum class ConfidenceLevel {
    HIGH, MEDIUM, LOW
}

enum class NightMode {
    DAY, TWILIGHT, NIGHT, ULTRA_DIM_RED
}

enum class AnomalyType {
    NORMAL, SENSOR_ERROR, DATA_ERROR, UNKNOWN
}

enum class GpsStatus {
    SEARCHING, READY, DEGRADED, LOST
}

data class ProbabilisticClassification(
    val primaryType: ObjectType,
    val objectName: String,
    val confidencePercent: Int,
    val altAz: Pair<Double, Double>,
    val visibility: String,
    val interestingFact: String
)

data class MysteryAnalysisResult(
    val aircraftProbability: Int,
    val satelliteProbability: Int,
    val meteorOrOtherProbability: Int,
    val recommendation: String,
    val isEvidenceSufficient: Boolean
)

data class SkyMission(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val isCompleted: Boolean,
    val targetCount: Int = 1,
    val currentProgress: Int = 0
)

data class SkyObservation(
    val id: String = UUID.randomUUID().toString(),
    val objectName: String,
    val objectType: String,
    val timestamp: Long = System.currentTimeMillis(),
    val direction: String,
    val altitude: Double,
    val weatherSummary: String,
    val confidenceScore: Int,
    val notes: String
)

data class OverheadAircraft(
    val flightId: String,
    val callsign: String,
    val airline: String,
    val altitudeFt: Int,
    val speedKts: Int,
    val headingDeg: Float,
    val distanceKm: Double,
    val isSimulated: Boolean = true
)

data class SatellitePass(
    val satelliteId: String,
    val name: String,
    val riseTime: String,
    val peakAltitudeDeg: Int,
    val setTime: String,
    val isVisibleNow: Boolean
)
