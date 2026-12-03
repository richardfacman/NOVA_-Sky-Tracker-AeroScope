package com.example.skytracker

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SkyViewModel : ViewModel() {
    private val _state = MutableLiveData(SkyState())
    val state: LiveData<SkyState> = _state

    private val sensorFusionEngine = SensorFusionEngine()
    private var currentTargetId = "SIRIUS"

    init {
        val currentState = _state.value ?: SkyState()
        _state.value = currentState.copy(
            activeMissions = SkyMissionsManager.INITIAL_MISSIONS
        )
    }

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
        val awareness = EarthIntelligenceEngine.fetchAwarenessData(lat, lon)

        val simulatedAircraft = listOf(
            OverheadAircraft("FL-892", "UAE202", "Emirates", 38000, 470, 285f, 4.2, isSimulated = true),
            OverheadAircraft("FL-310", "BAW117", "British Airways", 35000, 450, 110f, 7.8, isSimulated = true)
        )

        val satellitePasses = listOf(
            SatellitePass("ISS", "ISS (Zarya)", "09:42 PM", 68, "09:48 PM", isVisibleNow = true),
            SatellitePass("TIANGONG", "Tiangong Station", "11:15 PM", 42, "11:20 PM", isVisibleNow = false)
        )

        _state.value = currentState.copy(
            latitude = lat,
            longitude = lon,
            altitude = alt,
            gpsAccuracy = accuracy,
            gpsStatus = if (accuracy < 10) GpsStatus.READY else GpsStatus.DEGRADED,
            overheadAircraftList = simulatedAircraft,
            overheadAircraftCount = simulatedAircraft.size,
            satellitePasses = satellitePasses,
            visibleSatellitesCount = satellitePasses.count { it.isVisibleNow },
            surfaceTemp = awareness.surfaceTemp,
            cloudCover = awareness.cloudCover,
            terrainElevation = alt
        )
        updateCelestialMath()
        updateSkyForecast()
    }

    fun selectTarget(id: String) {
        currentTargetId = id
        updateCelestialMath()
    }

    fun setUserMode(mode: UserMode) {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(userMode = mode)
    }

    fun toggleNightMode() {
        cycleNightMode()
    }

    fun cycleNightMode() {
        val currentState = _state.value ?: return
        val modes = NightMode.entries
        val nextMode = modes[(currentState.nightMode.ordinal + 1) % modes.size]
        _state.value = currentState.copy(nightMode = nextMode)
    }

    fun toggleDemoMode() {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(isDemoMode = !currentState.isDemoMode)
    }

    fun toggleMysterySkyMode() {
        val currentState = _state.value ?: return
        val isActive = !currentState.isMysteryModeActive
        val mysteryResult = if (isActive) {
            AstronomyEngine.classifyMysteryObject(
                angularVelocityDegPerSec = 0.12f,
                isFlashing = false,
                aircraftOverheadCount = currentState.overheadAircraftCount,
                sensorConfidenceScore = currentState.sensorConfidenceScore
            )
        } else null

        _state.value = currentState.copy(
            isMysteryModeActive = isActive,
            mysteryClassification = mysteryResult
        )
    }

    fun requestAiExplanationForTarget() {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(isAiLoading = true)

        val explanation = when (currentState.selectedTargetId) {
            "SIRIUS" -> "Sirius (the Dog Star) is the brightest star in Earth's night sky, located 8.6 light-years away in Canis Major. Its extreme brightness is due to its intrinsic luminosity and close proximity to our Solar System."
            "POLARIS" -> "Polaris is the North Star, located directly above Earth's northern axis. It serves as a fixed celestial compass point because its position changes minimally throughout the night."
            "BETELGEUSE" -> "Betelgeuse is a massive red supergiant star in Orion. If placed at the center of our Solar System, its surface would extend beyond the orbit of Jupiter!"
            "ISS" -> "The International Space Station orbits Earth at 28,000 km/h (~400 km altitude). It appears as a bright, steady, non-flashing point moving across the sky."
            else -> "${currentState.selectedTargetName} is a prominent celestial target visible from your local horizon."
        }

        _state.value = currentState.copy(
            isAiLoading = false,
            lensAiExplanation = explanation
        )
    }

    fun saveCurrentObservation(notes: String = "Observed via AI Sky Lens") {
        val currentState = _state.value ?: return
        val newObs = SkyObservation(
            objectName = currentState.selectedTargetName,
            objectType = currentState.selectedTargetType.name,
            direction = currentState.cardinalDirection,
            altitude = currentState.targetAltitude,
            weatherSummary = "${currentState.visibilityQualifier} (${currentState.skyVisibilityScore}%)",
            confidenceScore = currentState.sensorConfidenceScore,
            notes = notes
        )
        val updatedObs = currentState.savedObservations + newObs
        _state.value = currentState.copy(savedObservations = updatedObs)
    }

    fun shiftSkyTwinTime(offsetHours: Int) {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(skyTwinTimeOffsetHours = offsetHours)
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
        
        val timeAge = System.currentTimeMillis() - currentState.timestamp
        val (confScore, confInfo) = ConfidenceEngine.calculateSystemConfidence(
            currentState.gpsAccuracy,
            currentState.gpsStatus,
            currentState.magneticAccuracy,
            timeAge
        )

        _state.value = currentState.copy(
            magneticHeading = orientation.magneticHeading,
            trueHeading = orientation.trueHeading,
            pitch = orientation.pitch,
            roll = orientation.roll,
            declination = orientation.declination,
            cardinalDirection = AstronomyEngine.getCardinalDirection(orientation.trueHeading),
            sensorConfidenceScore = confScore,
            confidenceLevel = confInfo.first,
            confidenceReason = confInfo.second,
            magneticInterferenceWarning = confScore < 40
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
        
        val headingError = ((currentState.targetAzimuth.toFloat() - currentState.trueHeading + 540) % 360) - 180
        val altitudeError = currentState.targetAltitude.toFloat() - currentState.pitch
        
        val distance = AstronomyEngine.calculateAngularDistance(
            currentState.pitch.toDouble(),
            currentState.trueHeading.toDouble(),
            currentState.targetAltitude,
            currentState.targetAzimuth
        ).toFloat()

        val isLocked = distance < 3.0f && currentState.targetVisibility

        var currentMissions = currentState.activeMissions
        var totalXp = currentState.currentXp
        if (isLocked) {
            val (updatedMissions, xpEarned) = SkyMissionsManager.checkMissionCompletion(
                currentMissions, currentState.selectedTargetId, isLocked
            )
            currentMissions = updatedMissions
            totalXp += xpEarned
        }

        _state.value = currentState.copy(
            headingError = headingError,
            altitudeError = altitudeError,
            targetDistance = distance,
            angularDistance = distance,
            isLocked = isLocked,
            activeMissions = currentMissions,
            currentXp = totalXp
        )
    }

    fun updateMagneticAccuracy(accuracy: Int) {
        val currentState = _state.value ?: return
        _state.value = currentState.copy(magneticAccuracy = accuracy)
    }

    private fun updateSkyForecast() {
        val currentState = _state.value ?: return
        val (score, qualifier) = AstronomyEngine.calculateSkyVisibilityScore(
            cloudCoverPercent = currentState.cloudCover,
            moonIlluminationPercent = currentState.moonIlluminationPercent,
            moonAltitude = currentState.moonAltitude,
            bortleCategory = currentState.bortleScaleCategory
        )

        val story = "Tonight offers $qualifier ($score%) observation conditions. Moon is at ${currentState.moonPhaseName} phase. Best objects: Sirius, Orion, and Betelgeuse."

        _state.value = currentState.copy(
            skyVisibilityScore = score,
            visibilityQualifier = qualifier,
            tonightSkyStory = story,
            bestObservationWindow = "9:30 PM - 10:15 PM"
        )
    }

    private fun updateCelestialMath() {
        val currentState = _state.value ?: return
        val target = CelestialCatalog.getById(currentTargetId)

        val timeMs = System.currentTimeMillis() + (currentState.skyTwinTimeOffsetHours * 3600000L)
        val jd = (timeMs / 86400000.0) + 2440587.5

        val (alt, az) = AstronomyEngine.calculateAltAz(
            target.ra, target.dec, currentState.latitude, currentState.longitude, timeMs
        )
        val isBlocked = EarthIntelligenceEngine.isObjectBlocked(alt, currentState.terrainElevation)

        val (moonRa, moonDec) = MoonEngine.calculateMoonPosition(jd)
        val (moonAlt, moonAz) = AstronomyEngine.calculateAltAz(
            moonRa, moonDec, currentState.latitude, currentState.longitude, timeMs
        )
        val phase = MoonEngine.calculateMoonPhase(jd)
        val isMoonVisibleNow = AstronomyEngine.isVisible(moonAlt)

        val (issRa, issDec) = SatelliteEngine.calculateSatellitePosition("ISS", jd)
        val (issAlt, issAz) = AstronomyEngine.calculateAltAz(
            issRa, issDec, currentState.latitude, currentState.longitude, timeMs
        )

        val rankings = AstronomyEngine.rankObjects(
            currentState.latitude, currentState.longitude, isMoonVisibleNow, timeMs
        )
        val visibleStars = rankings.filter { it.second > 0 }.map { (star, _) ->
            val (starAlt, starAz) = AstronomyEngine.calculateAltAz(star.ra, star.dec, currentState.latitude, currentState.longitude, timeMs)
            star.name to (starAlt to starAz)
        }

        val classification = ProbabilisticClassification(
            primaryType = target.type,
            objectName = target.name,
            confidencePercent = if (currentState.sensorConfidenceScore > 70) 96 else 65,
            altAz = Pair(alt, az),
            visibility = AstronomyEngine.getVisibilityDescriptor(85),
            interestingFact = "Prominent object in the current horizon quadrant."
        )

        val homeSummary = "Moon (${(phase * 100).toInt()}% ${MoonEngine.getPhaseName(phase)}) at ${alt.toInt()}° altitude. ${visibleStars.size} stars visible. ${currentState.overheadAircraftCount} aircraft overhead. Visibility: ${currentState.visibilityQualifier}."

        _state.value = currentState.copy(
            selectedTarget = target.name,
            selectedTargetId = target.id,
            selectedTargetName = target.name,
            selectedTargetType = target.type,
            targetAltitude = alt,
            targetAzimuth = az,
            targetVisibility = AstronomyEngine.isVisible(alt) && !isBlocked,
            moonAltitude = moonAlt,
            moonAzimuth = moonAz,
            moonPhase = phase,
            moonPhaseName = MoonEngine.getPhaseName(phase),
            moonIlluminationPercent = (phase * 100).toInt(),
            issPosition = issAlt to issAz,
            issStatus = SatelliteEngine.getSatelliteStatus("ISS"),
            tonightBest = rankings,
            visibleStars = visibleStars,
            visibleStarsCount = visibleStars.size,
            lensClassification = classification,
            homeSummaryText = homeSummary
        )
    }
}
