package com.example.skytracker.astronomy.mystery

import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MysterySkyClassifierTest {

    private val now = System.currentTimeMillis()

    @Test
    fun testAircraftTrajectoryClassifiesAsAircraft() {
        val samples = listOf(
            MysteryTrajectorySample(180.0, 30.0, now),
            MysteryTrajectorySample(180.4, 30.2, now + 1000L),
            MysteryTrajectorySample(180.8, 30.4, now + 2000L),
            MysteryTrajectorySample(181.2, 30.6, now + 3000L)
        )

        val result = MysterySkyClassifier.classifyTrajectory(samples, ConfidenceLevel.HIGH, isBlinking = true)

        assertFalse("Aircraft trajectory must not return insufficient evidence", result.isInsufficientEvidence)
        assertEquals("Aircraft (Overhead Flight)", result.topCandidateName)
    }

    @Test
    fun testSatelliteTrajectoryClassifiesAsSatellite() {
        val samples = listOf(
            MysteryTrajectorySample(180.0, 40.0, now),
            MysteryTrajectorySample(180.25, 40.1, now + 1000L),
            MysteryTrajectorySample(180.50, 40.2, now + 2000L),
            MysteryTrajectorySample(180.75, 40.3, now + 3000L)
        )

        val result = MysterySkyClassifier.classifyTrajectory(samples, ConfidenceLevel.HIGH, isBlinking = false)

        assertFalse("Satellite trajectory must not return insufficient evidence", result.isInsufficientEvidence)
        assertEquals("Satellite (SGP4 Orbit)", result.topCandidateName)
    }

    @Test
    fun testFixedStarClassifiesAsCatalogStar() {
        val samples = listOf(
            MysteryTrajectorySample(180.00, 45.00, now),
            MysteryTrajectorySample(180.00, 45.00, now + 1000L),
            MysteryTrajectorySample(180.01, 45.00, now + 2000L),
            MysteryTrajectorySample(180.01, 45.01, now + 3000L)
        )

        val result = MysterySkyClassifier.classifyTrajectory(samples, ConfidenceLevel.HIGH, isBlinking = false)

        assertFalse("Fixed star trajectory must not return insufficient evidence", result.isInsufficientEvidence)
        assertEquals("Catalog Star / Planet", result.topCandidateName)
    }

    @Test
    fun testShortTrackReturnsInsufficientEvidence() {
        val samples = listOf(
            MysteryTrajectorySample(180.0, 30.0, now),
            MysteryTrajectorySample(180.4, 30.2, now + 1000L) // Only 2 samples (< 3)
        )

        val result = MysterySkyClassifier.classifyTrajectory(samples, ConfidenceLevel.HIGH, isBlinking = true)

        assertTrue("Fewer than 3 samples must return insufficient evidence", result.isInsufficientEvidence)
        assertNull(result.topCandidateName)
    }

    @Test
    fun testLowSensorConfidenceReturnsInsufficientEvidence() {
        val samples = listOf(
            MysteryTrajectorySample(180.0, 30.0, now),
            MysteryTrajectorySample(180.4, 30.2, now + 1000L),
            MysteryTrajectorySample(180.8, 30.4, now + 2000L)
        )

        val result = MysterySkyClassifier.classifyTrajectory(samples, ConfidenceLevel.LOW, isBlinking = true)

        assertTrue("LOW sensor confidence must return insufficient evidence", result.isInsufficientEvidence)
        assertNull(result.topCandidateName)
    }

    @Test
    fun testNoDataReturnsInsufficientEvidence() {
        val result = MysterySkyClassifier.classifyTrajectory(emptyList(), ConfidenceLevel.HIGH, isBlinking = false)

        assertTrue("No data must return insufficient evidence", result.isInsufficientEvidence)
        assertNull(result.topCandidateName)
    }
}
