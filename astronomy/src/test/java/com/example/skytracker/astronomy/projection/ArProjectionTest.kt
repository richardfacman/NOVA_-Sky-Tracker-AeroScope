package com.example.skytracker.astronomy.projection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArProjectionTest {

    private val fov = CameraFov(horizontalDeg = 60f, verticalDeg = 45f)
    private val width = 1080f
    private val height = 1920f

    @Test
    fun testCenterObjectProjectsToScreenCenter() {
        val heading = 180f
        val pitch = 30f

        val point = ArProjection.projectToScreen(
            targetAltDeg = 30.0,
            targetAzDeg = 180.0,
            trueHeadingDeg = heading,
            pitchDeg = pitch,
            fov = fov,
            screenWidthPx = width,
            screenHeightPx = height
        )

        assertNotNull("Center object must project to screen point", point)
        assertEquals(width / 2f, point!!.x, 1.0f)
        assertEquals(height / 2f, point.y, 1.0f)
    }

    @Test
    fun testBehindCameraObjectIsRejected() {
        val heading = 0f
        val pitch = 0f

        // Object due South (180° Az) when heading is North (0°)
        val point = ArProjection.projectToScreen(
            targetAltDeg = 0.0,
            targetAzDeg = 180.0,
            trueHeadingDeg = heading,
            pitchDeg = pitch,
            fov = fov,
            screenWidthPx = width,
            screenHeightPx = height
        )

        assertNull("Object behind camera plane must return null", point)
    }

    @Test
    fun testAzimuthWrapAroundZeroDegrees() {
        val heading = 359.5f
        val pitch = 0f

        // Target at 0.5° Azimuth when heading is 359.5° (1° offset)
        val point = ArProjection.projectToScreen(
            targetAltDeg = 0.0,
            targetAzDeg = 0.5,
            trueHeadingDeg = heading,
            pitchDeg = pitch,
            fov = fov,
            screenWidthPx = width,
            screenHeightPx = height
        )

        assertNotNull("Object wrapping around 0° Azimuth must project", point)
        assertTrue("X coordinate must be to the right of center", point!!.x > width / 2f)
    }

    @Test
    fun testCandidateScoreDecreasesWithDistance() {
        val scoreClose = ArProjection.calculateCandidateScore(
            angularSeparationDeg = 0.5,
            magnitude = -1.46f, // Sirius
            headingUncertaintyDeg = 2.0f
        )

        val scoreFar = ArProjection.calculateCandidateScore(
            angularSeparationDeg = 4.0,
            magnitude = -1.46f,
            headingUncertaintyDeg = 2.0f
        )

        assertTrue("Closer object must score higher than farther object", scoreClose > scoreFar)
    }
}
