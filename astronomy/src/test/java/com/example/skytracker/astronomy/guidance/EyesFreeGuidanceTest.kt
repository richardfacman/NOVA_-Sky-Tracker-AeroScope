package com.example.skytracker.astronomy.guidance

import com.example.skytracker.astronomy.guardian.DarkAdaptationTimer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EyesFreeGuidanceTest {

    @Test
    fun testGuidanceErrorMapping() {
        val guidance = EyesFreeGuidanceEngine.calculateGuidance(
            targetAzimuthDeg = 200.0,
            targetAltitudeDeg = 40.0,
            phoneHeadingDeg = 180f,
            phonePitchDeg = 30f
        )

        assertEquals(20.0, guidance.azimuthErrorDeg, 0.1)
        assertEquals(10.0, guidance.altitudeErrorDeg, 0.1)
        assertFalse(guidance.isOnTarget)
        assertTrue("TalkBack announcement must state turn right and up", guidance.talkBackAnnouncement.contains("20 degrees right, 10 up"))
        assertTrue("Stereo pan must be positive for right turn", guidance.stereoPan > 0f)
    }

    @Test
    fun testOnTargetConfirmation() {
        val guidance = EyesFreeGuidanceEngine.calculateGuidance(
            targetAzimuthDeg = 180.5,
            targetAltitudeDeg = 30.0,
            phoneHeadingDeg = 180.0f,
            phonePitchDeg = 30.2f
        )

        assertTrue("Error <= 2° must trigger on-target confirmation", guidance.isOnTarget)
        assertEquals("On Target!", guidance.talkBackAnnouncement)
    }

    @Test
    fun testDarkAdaptationTimerProgress() {
        val now = System.currentTimeMillis()
        val tenMinsAgo = now - (600 * 1000L)

        val state10 = DarkAdaptationTimer.calculateState(tenMinsAgo, now)
        assertEquals(50, state10.adaptationPercentage)
        assertFalse(state10.isFullyDarkAdapted)

        val twentyMinsAgo = now - (1200 * 1000L)
        val state20 = DarkAdaptationTimer.calculateState(twentyMinsAgo, now)
        assertEquals(100, state20.adaptationPercentage)
        assertTrue(state20.isFullyDarkAdapted)
    }
}
