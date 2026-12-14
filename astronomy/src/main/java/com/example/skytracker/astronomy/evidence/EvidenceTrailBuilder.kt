package com.example.skytracker.astronomy.evidence

import com.example.skytracker.astronomy.core.Observer
import java.util.Locale

object EvidenceTrailBuilder {

    fun buildSkyLensIdentification(
        targetName: String,
        objectType: String,
        catalogId: String,
        catalogVersion: String,
        observer: Observer,
        locationAgeMs: Long,
        altDeg: Double,
        azDeg: Double,
        pitchDeg: Float,
        headingUncertaintyDeg: Float,
        magneticAccuracy: Int,
        angularOffsetDeg: Double,
        confidenceScore: Float,
        rankedAlternatives: List<Pair<String, Int>>,
        timestampMillis: Long
    ): IdentificationResult {
        val evidenceList = listOf(
            EvidenceItem(
                claim = "Identified as $targetName ($catalogId)",
                source = "Yale Bright Star Catalogue ($catalogVersion)",
                detail = "Matched catalog ID $catalogId with magnitude filter",
                timestamp = timestampMillis,
                quality = "HIGH"
            ),
            EvidenceItem(
                claim = "Observer Horizon Baseline",
                source = "GPS / Network Location",
                detail = "Observer ${String.format(Locale.US, "%.4f", observer.latitudeDeg)}°N, ${String.format(Locale.US, "%.4f", observer.longitudeDeg)}°E (Location Age: ${locationAgeMs / 1000}s)",
                timestamp = timestampMillis - locationAgeMs,
                quality = if (locationAgeMs < 10000) "HIGH" else "MEDIUM"
            ),
            EvidenceItem(
                claim = "Computed Apparent Coordinates",
                source = "Meeus Astronomical Ephemeris Engine",
                detail = "Altitude ${String.format(Locale.US, "%.1f", altDeg)}°, Azimuth ${String.format(Locale.US, "%.1f", azDeg)}° (Refraction Corrected)",
                timestamp = timestampMillis,
                quality = "HIGH"
            ),
            EvidenceItem(
                claim = "Sensor Orientation & Gyro Fusion",
                source = "30Hz LPF Hardware Sensor Fusion",
                detail = "Magnetometer Accuracy $magneticAccuracy/3, Heading Uncertainty ±${String.format(Locale.US, "%.1f", headingUncertaintyDeg)}°, Camera Pitch ${pitchDeg.toInt()}°",
                timestamp = timestampMillis,
                quality = if (magneticAccuracy >= 2) "HIGH" else "LOW"
            ),
            EvidenceItem(
                claim = "Camera Line-of-Sight Alignment",
                source = "Screen-Center Ray Intersection",
                detail = "Angular separation from center ray: ${String.format(Locale.US, "%.2f", angularOffsetDeg)}°",
                timestamp = timestampMillis,
                quality = "HIGH"
            )
        )

        val whatWouldChange = if (magneticAccuracy < 2) {
            "Recalibrating the magnetometer using a Figure-8 gesture will improve heading accuracy."
        } else {
            "A shift in device orientation exceeding 3° or updating observer location would alter the ray intersection."
        }

        return IdentificationResult.create(
            targetName = targetName,
            objectType = objectType,
            confidenceScore = confidenceScore,
            evidenceList = evidenceList,
            rankedAlternatives = rankedAlternatives,
            whatWouldChangeThisAnswer = whatWouldChange
        )
    }

    // Hooks for future modules
    fun buildSatelliteEvidenceHook(satName: String, noradId: String, timestamp: Long): List<EvidenceItem> {
        return listOf(
            EvidenceItem("SGP4 Orbit Propagation", "CSpOC Space-Track NORAD TLE $noradId", "Propagated SGP4 orbital vectors for $satName", timestamp)
        )
    }

    fun buildAircraftEvidenceHook(callsign: String, modeS: String, timestamp: Long): List<EvidenceItem> {
        return listOf(
            EvidenceItem("ADS-B Flight Tracking", "OpenSky Network Receiver Network", "Mode-S Transponder $modeS ($callsign)", timestamp)
        )
    }

    fun buildHilalEvidenceHook(moonAgeHours: Double, crescentWidthArcmin: Double, timestamp: Long): List<EvidenceItem> {
        return listOf(
            EvidenceItem("Hilal Crescent Sighting", "Yallop & Odeh Criterion", "Moon Age ${String.format(Locale.US, "%.1f", moonAgeHours)}h, Width ${String.format(Locale.US, "%.2f", crescentWidthArcmin)}'", timestamp)
        )
    }

    fun buildMysterySkyEvidenceHook(probabilisticClass: String, entropy: Float, timestamp: Long): List<EvidenceItem> {
        return listOf(
            EvidenceItem("Mystery Sky Classifier", "Bayesian Classifier Engine", "Classified as $probabilisticClass (Entropy ${String.format(Locale.US, "%.2f", entropy)})", timestamp)
        )
    }
}
