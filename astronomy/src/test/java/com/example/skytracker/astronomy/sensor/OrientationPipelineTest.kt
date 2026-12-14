package com.example.skytracker.astronomy.sensor

import com.example.skytracker.astronomy.integrity.DataIntegrityEngine
import com.example.skytracker.astronomy.integrity.LocationFix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OrientationPipelineTest {

    @Test
    fun test0To360DegreeAngleWrapAroundSmoothing() {
        // Test wrap-around from 359° to 1°
        val smoothed = OrientationMath.smoothAngleDeg(newAngleDeg = 1f, oldAngleDeg = 359f, alpha = 0.5f)
        assertEquals("Wrap-around smoothing must interpolate through 360°/0°, giving 0°", 0f, smoothed, 0.5f)
    }

    @Test
    fun testRotationMatrixRemappingHandBuiltUprightAndFlat() {
        val identityMatrix = floatArrayOf(
            1f, 0f, 0f,
            0f, 1f, 0f,
            0f, 0f, 1f
        )

        val uprightMatrix = OrientationMath.remapCoordinateSystemMatrix(
            inR = identityMatrix, X = 1, Y = 3
        )
        assertNotNull(uprightMatrix)
        assertEquals(9, uprightMatrix.size)

        val (heading, pitch, roll) = OrientationMath.rotationMatrixToEulerAnglesDeg(uprightMatrix)
        assertTrue("Euler pitch must be computed without NaN", !pitch.isNaN())
    }

    @Test
    fun testGeomagneticFieldAnomalyCalculation() {
        val measuredMagnitudeuT = 75f // Severe magnetic distortion (75 uT vs 45 uT expected)
        val expectedMagnitudeuT = 45f

        val anomalyuT = OrientationMath.calculateMagneticAnomalyuT(measuredMagnitudeuT, expectedMagnitudeuT)
        assertEquals(30f, anomalyuT, 0.1f)
        assertTrue("Magnetic anomaly > 25 uT indicates severe interference", anomalyuT > 25f)
    }

    @Test
    fun testGpsJumpDetectionInIntegrityEngine() {
        val now = System.currentTimeMillis()
        val fix1 = LocationFix(23.8103, 90.4125, now - 5000L) // 5 seconds ago
        val fix2 = LocationFix(25.7781, 88.8972, now) // Saidpur (~250km away in 5s = 50,000 m/s!)

        val integrity = DataIntegrityEngine.evaluateIntegrity(fix2, fix1, now)

        assertTrue("GPS jump of 250km in 5 seconds must trigger isGpsJump", integrity.isGpsJump)
        assertFalse("Gps jump fix must be marked invalid", integrity.isValid)
        assertTrue("Integrity evaluation must include GPS jump reason", integrity.reasons.any { it.contains("GPS jump") })
    }

    @Test
    fun testClockSanityCheck() {
        val invalidClockNow = 100000000000L // Year 1973 (< 2020 threshold)
        val fix = LocationFix(23.8103, 90.4125, invalidClockNow)

        val integrity = DataIntegrityEngine.evaluateIntegrity(fix, null, invalidClockNow)

        assertFalse("Year 1973 clock must fail sanity check", integrity.isClockSanityValid)
        assertFalse("Invalid clock fix must be marked invalid", integrity.isValid)
    }
}
