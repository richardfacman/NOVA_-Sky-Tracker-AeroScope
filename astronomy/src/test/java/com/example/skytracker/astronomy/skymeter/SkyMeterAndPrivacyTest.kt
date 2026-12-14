package com.example.skytracker.astronomy.skymeter

import com.example.skytracker.astronomy.magnetic.MagneticMapEngine
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyMeterAndPrivacyTest {

    @Test
    fun testSkyMeterMathOnSyntheticImages() {
        // 1. Dark pristine night sky pixel ROI (luminance = 10 / 255)
        val darkPixels = IntArray(100) { 10 }
        val darkResult = SkyMeterEngine.analyzeSkyLuminance(darkPixels)

        assertEquals(10.0, darkResult.meanLuminanceRgb, 0.1)
        assertTrue("Dark sky index must be > 9.0", darkResult.relativeDarknessIndex > 9.0)
        assertTrue("Bortle range must state uncertainty", darkResult.estimatedBortleRange.contains("±1.5"))

        // 2. Bright urban sky pixel ROI (luminance = 200 / 255)
        val brightPixels = IntArray(100) { 200 }
        val brightResult = SkyMeterEngine.analyzeSkyLuminance(brightPixels)

        assertEquals(200.0, brightResult.meanLuminanceRgb, 0.1)
        assertTrue("Urban sky index must be < 3.0", brightResult.relativeDarknessIndex < 3.0)
    }

    @Test
    fun testConsentGatingNoUploadWhenDisabled() {
        val consentGranted = false
        val canUpload = MagneticMapEngine.canUploadTelemetry(consentGranted)

        assertFalse("Telemetry upload MUST be blocked when opt-in consent is disabled (false)", canUpload)

        val consentOptIn = true
        assertTrue("Telemetry upload permitted when opt-in consent is granted", MagneticMapEngine.canUploadTelemetry(consentOptIn))
    }

    @Test
    fun testMagneticAnomalyCalculation() {
        // Normal field ~45 uT (bx=30, by=30, bz=22.5) -> magnitude sqrt(900+900+506.25) = 48.02 uT
        val normalMeas = MagneticMapEngine.analyzeMagneticAnomaly(
            bx = 30f, by = 30f, bz = 22.5f,
            expectedFielduT = 45f,
            sensorConfidence = ConfidenceLevel.HIGH,
            coarseGeohash = "wh50v"
        )
        assertFalse("Normal field delta < 15 uT must not trigger anomaly", normalMeas.isAnomalyDetected)

        // Heavy anomaly (iron structure / magnetic interference) -> bx=80, by=80, bz=0 -> magnitude = 113.1 uT
        val anomalyMeas = MagneticMapEngine.analyzeMagneticAnomaly(
            bx = 80f, by = 80f, bz = 0f,
            expectedFielduT = 45f,
            sensorConfidence = ConfidenceLevel.HIGH,
            coarseGeohash = "wh50v"
        )
        assertTrue("Delta > 15 uT must trigger anomaly flag", anomalyMeas.isAnomalyDetected)
    }
}
