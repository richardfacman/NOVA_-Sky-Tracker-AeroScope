package com.example.skytracker.astronomy.visibility

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.LightPollutionData
import com.example.skytracker.astronomy.provider.WeatherData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyVisibilityScoreTest {

    private val dhaka = Observer(23.8103, 90.4125)
    private val jdNight = JulianDate.fromEpochMillis(1704067200000L) // Midnight UTC

    @Test
    fun testScoreMonotonicityWithCloudCover() {
        val lp = LightPollutionData(4, 20.5f)

        val weatherClear = WeatherData("KJFK", 20f, cloudCoverPercent = 10, relativeHumidityPercent = 50, visibilityMeters = 10000, flightCategory = "VFR")
        val weatherCloudy = WeatherData("KJFK", 20f, cloudCoverPercent = 80, relativeHumidityPercent = 50, visibilityMeters = 10000, flightCategory = "VFR")

        val scoreClear = SkyVisibilityEngine.calculateVisibilityScore(dhaka, jdNight, weatherClear, lp)
        val scoreCloudy = SkyVisibilityEngine.calculateVisibilityScore(dhaka, jdNight, weatherCloudy, lp)

        assertTrue("Clearer weather must yield higher or equal visibility score", scoreClear.score >= scoreCloudy.score)
    }

    @Test
    fun testMissingFactorHandlingReturnsPartialLabel() {
        val lp = LightPollutionData(3, 21.0f)

        // Null weather -> missing cloud cover, humidity, visibility distance
        val partialResult = SkyVisibilityEngine.calculateVisibilityScore(dhaka, jdNight, weather = null, lightPollution = lp)

        assertTrue("Missing weather factor must set isPartial = true", partialResult.isPartial)
        assertTrue("Qualifier label must contain 'Partial'", partialResult.qualifierLabel.contains("Partial"))
    }

    @Test
    fun testSlidingWindowFindsBest30MinInterval() {
        val startNight = 1704067200000L
        val endNight = startNight + (4 * 3600 * 1000L) // 4-hour night window

        val weather = WeatherData("KJFK", 18f, cloudCoverPercent = 20, relativeHumidityPercent = 60, visibilityMeters = 10000, flightCategory = "VFR")
        val lp = LightPollutionData(4, 20.5f)

        val window = SkyVisibilityEngine.findBest30MinWindow(dhaka, startNight, endNight, weather, lp)

        assertEquals(30 * 60 * 1000L, window.endTimeMillis - window.startTimeMillis)
        assertTrue("Average score in best window must be > 0", window.averageScore > 0)
    }
}
