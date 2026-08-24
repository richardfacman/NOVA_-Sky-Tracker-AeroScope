package com.example.skytracker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SkyViewModel : ViewModel() {
    private val _state = MutableLiveData<SkyState>(SkyState())
    val state: LiveData<SkyState> = _state

    private val sensorFusionEngine = SensorFusionEngine()
    private var currentTargetId = "SIRIUS"

    fun updateAccelerometer(values: FloatArray) {
        sensorFusionEngine.updateAccelerometer(values)
        updateOrientation()
    }

    fun updateMagnetometer(values: FloatArray) {
        sensorFusionEngine.updateMagnetometer(values)
        updateOrientation()
    }

    fun updateLocation(lat: Double, lon: Double, alt: Double, accuracy: Float) {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(
            latitude = lat,
            longitude = lon,
            altitude = alt,
            gpsAccuracy = accuracy,
            gpsStatus = if (accuracy < 10) GpsStatus.READY else GpsStatus.DEGRADED
        )
        updateCelestialMath()
    }

    fun selectTarget(id: String) {
        currentTargetId = id
        updateCelestialMath()
    }

    fun saveCurrentWaypoint(name: String) {
        val currentState = _state.value ?: return
        WaypointManager.saveWaypoint(name, currentState.latitude, currentState.longitude)
        updateNavigation()
    }

    private fun updateNavigation() {
        val currentState = _state.value ?: return
        val waypoints = WaypointManager.getWaypoints()
        if (waypoints.isNotEmpty()) {
            val last = waypoints.last()
            val (dist, bearing) = WaypointManager.calculateNavigation(
                currentState.latitude, currentState.longitude, last
            )
            _state.value = currentState.copy(
                activeWaypoint = last.name,
                waypointBearing = bearing,
                waypointDistance = dist
            )
        }
    }

    private fun updateOrientation() {
        val currentState = _state.value ?: return
        val orientation = sensorFusionEngine.calculateState(
            currentState.latitude, 
            currentState.longitude, 
            currentState.altitude
        )
        
        _state.value = currentState.copy(
            magneticHeading = orientation.magneticHeading,
            trueHeading = orientation.trueHeading,
            pitch = orientation.pitch,
            roll = orientation.roll,
            declination = orientation.declination,
            cardinalDirection = AstronomyEngine.getCardinalDirection(orientation.trueHeading),
            magneticAccuracy = currentState.magneticAccuracy,
            sensorConfidence = ConfidenceEngine.calculateSystemConfidence(
                currentState.gpsAccuracy,
                currentState.gpsStatus,
                currentState.magneticAccuracy,
                System.currentTimeMillis() - currentState.timestamp
            )
        )
        performSkyIntelligence()
    }

    private fun performSkyIntelligence() {
        val currentState = _state.value ?: return
        val (hasAnomaly, anomalyType) = DataIntegrityEngine.checkIntegrity(currentState)
        val fingerprint = DataIntegrityEngine.generateSkyFingerprint(currentState)

        _state.value = currentState.copy(
            integrityWarning = hasAnomaly,
            anomalyType = anomalyType,
            skyFingerprint = fingerprint
        )
        updateErrors()
    }

    private fun updateErrors() {
        val currentState = _state.value ?: return
        
        // Target tracking errors
        val headingError = (currentState.targetAzimuth.toFloat() - currentState.trueHeading + 540) % 360 - 180
        val altitudeError = currentState.targetAltitude.toFloat() - currentState.pitch
        
        // Spherical distance to target
        val distance = AstronomyEngine.calculateAngularDistance(
            currentState.pitch.toDouble(),
            currentState.trueHeading.toDouble(),
            currentState.targetAltitude,
            currentState.targetAzimuth
        ).toFloat()

        _state.value = currentState.copy(
            headingError = headingError,
            altitudeError = altitudeError,
            targetDistance = distance,
            isLocked = distance < 3.0f && currentState.targetVisibility
        )
    }

    fun updateMagneticAccuracy(accuracy: Int) {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(magneticAccuracy = accuracy)
    }

    private fun updateCelestialMath() {
        val currentState = _state.value ?: return
        val target = CelestialCatalog.getById(currentTargetId)
        val timeMs = System.currentTimeMillis()
        val jd = (timeMs / 86400000.0) + 2440587.5

        // Target Math
        val (alt, az) = AstronomyEngine.calculateAltAz(
            target.ra, 
            target.dec, 
            currentState.latitude, 
            currentState.longitude,
            timeMs
        )
        
        // Moon Math
        val (moonRa, moonDec) = MoonEngine.calculateMoonPosition(jd)
        val (moonAlt, moonAz) = AstronomyEngine.calculateAltAz(
            moonRa, moonDec, currentState.latitude, currentState.longitude, timeMs
        )
        val phase = MoonEngine.calculateMoonPhase(jd)
        val isMoonVisibleNow = AstronomyEngine.isVisible(moonAlt)

        // Intelligence: Ranking (Tonight's Best)
        val rankings = AstronomyEngine.rankObjects(
            currentState.latitude, currentState.longitude, isMoonVisibleNow, timeMs
        )
        
        _state.value = currentState.copy(
            selectedTarget = target.name,
            targetAltitude = alt,
            targetAzimuth = az,
            targetVisibility = AstronomyEngine.isVisible(alt),
            moonAltitude = moonAlt,
            moonAzimuth = moonAz,
            moonPhase = phase,
            moonPhaseName = MoonEngine.getPhaseName(phase),
            tonightBest = rankings
        )
    }

    private fun calculateConfidence(state: SkyState, orientation: OrientationState): Int {
        var score = 100
        if (state.gpsAccuracy > 30) score -= 20
        if (state.gpsStatus == GpsStatus.SEARCHING) score -= 30
        
        // Use orientation data to detect potential magnetometer issues
        // (e.g. if pitch/roll are extreme or if the vector length is off)
        if (orientation.magneticHeading == 0f) score -= 10
        
        return score.coerceIn(0, 100)
    }
}
