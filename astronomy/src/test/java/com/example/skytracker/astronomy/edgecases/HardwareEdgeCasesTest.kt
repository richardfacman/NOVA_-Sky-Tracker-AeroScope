package com.example.skytracker.astronomy.edgecases

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.astronomy.sensor.SensorFusionEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class HardwareEdgeCasesTest {

    @Test
    fun test1_GpsSignalLossFallback() {
        val lastKnownLocationAgeMs = 120000L // 2 minutes old
        val accuracy = 3 // High magnetometer accuracy

        val level = SensorFusionEngine.evaluateConfidenceLevel(accuracy, lastKnownLocationAgeMs)
        assertEquals("Location older than 60s must lower confidence to MEDIUM or LOW", ConfidenceLevel.MEDIUM, level)
    }

    @Test
    fun test2_SevereMagneticInterference() {
        val uncalibratedAccuracy = 0 // Magnetometer accuracy 0/3
        val freshLocationAgeMs = 1000L

        val level = SensorFusionEngine.evaluateConfidenceLevel(uncalibratedAccuracy, freshLocationAgeMs)
        assertEquals("Magnetometer accuracy 0 must flag LOW confidence", ConfidenceLevel.LOW, level)
    }

    @Test
    fun test3_PolesCoordinateTransformation() {
        val northPole = Observer(90.0, 0.0) // North Pole
        val jd = JulianDate.fromEpochMillis(1704067200000L)
        val eq = Equatorial(raDeg = 180.0, decDeg = 45.0)

        val horiz = AstroEngine.equatorialToHorizontal(eq, northPole, jd, withRefraction = false)

        assertNotNull(horiz)
        assertFalse("Altitude must not be NaN at North Pole", horiz.altitudeDeg.isNaN())
        assertFalse("Azimuth must not be NaN at North Pole", horiz.azimuthDeg.isNaN())
        assertEquals(45.0, horiz.altitudeDeg, 0.01) // At pole, Alt = Dec
    }

    @Test
    fun test4_EquatorCoordinateTransformation() {
        val equator = Observer(0.0, 0.0)
        val jd = JulianDate.fromEpochMillis(1704067200000L)
        val eq = Equatorial(raDeg = 0.0, decDeg = 0.0)

        val horiz = AstroEngine.equatorialToHorizontal(eq, equator, jd, withRefraction = false)

        assertNotNull(horiz)
        assertFalse("Altitude must not be NaN at Equator", horiz.altitudeDeg.isNaN())
        assertFalse("Azimuth must not be NaN at Equator", horiz.azimuthDeg.isNaN())
    }

    @Test
    fun test5_ZenithCulminationSingularity() {
        val observer = Observer(23.8103, 90.4125)
        val jd = JulianDate.fromEpochMillis(1704067200000L)

        // Star directly above observer's zenith (Dec = Lat, HA = 0)
        val lst = AstroEngine.calculateLst(jd, observer.longitudeDeg)
        val zenithEq = Equatorial(raDeg = lst, decDeg = observer.latitudeDeg)

        val horiz = AstroEngine.equatorialToHorizontal(zenithEq, observer, jd, withRefraction = false)

        assertNotNull(horiz)
        assertEquals(90.0, horiz.altitudeDeg, 0.1) // Direct Zenith
        assertFalse("Zenith altitude must not be NaN", horiz.altitudeDeg.isNaN())
    }

    @Test
    fun test6_DayNightSolarTransition() {
        val observer = Observer(23.8103, 90.4125)
        val jdDay = JulianDate.fromEpochMillis(1704096000000L) // Daytime epoch
        val sunDay = AstroEngine.calculateSunPosition(jdDay)
        val horizDay = AstroEngine.equatorialToHorizontal(sunDay, observer, jdDay)

        assertTrue("Daytime Sun altitude must be evaluated without NaN", !horizDay.altitudeDeg.isNaN())
    }

    @Test
    fun test7_DateTimezoneAndDstShift() {
        val epochMs = 1704067200000L
        val jd1 = JulianDate.fromEpochMillis(epochMs)

        // Change default timezone simulation
        val originalTz = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            val jd2 = JulianDate.fromEpochMillis(epochMs)
            assertEquals("Julian Date must remain 100% identical regardless of local timezone setting", jd1.jd, jd2.jd, 0.000001)
        } finally {
            TimeZone.setDefault(originalTz)
        }
    }

    @Test
    fun test8_NetworkDisconnectionOfflineFallback() {
        val now = System.currentTimeMillis()
        val envelope = DataEnvelope(
            value = "Offline Starlight Data",
            source = DataSource.COMPUTED,
            fetchedAtMillis = now,
            validUntilMillis = now + 60000L,
            note = "COMPUTED: Offline Ephemeris"
        )

        assertNotNull(envelope.value)
        assertEquals(DataSource.COMPUTED, envelope.source)
        assertFalse("Fresh computed data must not be expired", envelope.isExpired(now))
    }

    @Test
    fun test9_StaleTelemetryExpiry() {
        val now = System.currentTimeMillis()
        val staleTimestamp = now - 90000L // 90 seconds ago

        val envelope = DataEnvelope(
            value = "Telemetry Vector",
            source = DataSource.CACHED,
            fetchedAtMillis = staleTimestamp,
            validUntilMillis = now - 30000L, // Expired 30 seconds ago
            note = "CACHED: Stale Telemetry"
        )

        assertTrue("Telemetry with validUntilMillis < now must be flagged as expired", envelope.isExpired(now))
    }
}
