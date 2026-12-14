package com.example.skytracker.astronomy.missions

import com.example.skytracker.astronomy.counterfactual.CounterfactualEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class MissionsAndCounterfactualTest {

    @Test
    fun testCountDistinctCalendarDaysAcrossTimezone() {
        val utc = TimeZone.getTimeZone("UTC")

        // 3 timestamps on same day Jan 1, 2024 (10:00, 14:00, 20:00 UTC)
        val sameDayTs = listOf(1704103200000L, 1704117600000L, 1704139200000L)
        val sameDayCount = MissionsEngine.countDistinctCalendarDays(sameDayTs, utc)
        assertEquals(1, sameDayCount)

        // 3 timestamps on 3 distinct days (Jan 1, Jan 3, Jan 5)
        val distinctDayTs = listOf(1704103200000L, 1704276000000L, 1704448800000L)
        val distinctDayCount = MissionsEngine.countDistinctCalendarDays(distinctDayTs, utc)
        assertEquals(3, distinctDayCount)
    }

    @Test
    fun testNavigatorTrainingPolarsTolerance() {
        // Dhaka Observer Lat = 23.8103°
        val validPass = MissionsEngine.evaluateNavigatorTraining(
            polarisAltitudeDeg = 23.8,
            observerLatitudeDeg = 23.8103,
            headingAccuracy = 3
        )
        assertTrue("Polaris altitude within 3° tolerance must pass Navigator training", validPass)

        val invalidPass = MissionsEngine.evaluateNavigatorTraining(
            polarisAltitudeDeg = 35.0, // Delta = 11.2° > 3.0°
            observerLatitudeDeg = 23.8103,
            headingAccuracy = 3
        )
        assertFalse("Delta > 3.0° must fail Navigator training", invalidPass)

        val lowAccuracyPass = MissionsEngine.evaluateNavigatorTraining(
            polarisAltitudeDeg = 23.8,
            observerLatitudeDeg = 23.8103,
            headingAccuracy = 1 // Low heading accuracy (1/3)
        )
        assertFalse("Low compass heading accuracy (1/3) must fail Navigator training", lowAccuracyPass)
    }

    @Test
    fun testCounterfactualVisibilityComparison() {
        val comp = CounterfactualEngine.compareVisibility(
            currentScore = 50,
            futureCloudCoverPercent = 0,
            futureMoonAltDeg = -10.0, // Subterranean moon
            futureMoonIlluminationPercent = 0,
            minutesDelay = 40
        )

        assertTrue("Future score with 0% clouds must improve over 50 pts", comp.futureScore > 50)
        assertTrue("Recommendation must suggest waiting for improved conditions", comp.recommendation.startsWith("WAIT"))
        assertTrue("Forecast note must state uncertainty ±5%", comp.forecastResolutionNote.contains("±5%"))
    }
}
