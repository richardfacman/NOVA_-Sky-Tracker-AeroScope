package com.example.skytracker.network

import com.example.skytracker.astronomy.demo.DemoModeManager
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.presentation.di.ProviderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ProviderIntegrationTest {

    @Before
    fun setUp() {
        DemoModeManager.setDemoMode(false)
    }

    @Test
    fun testDemoModeOffNeverRendersSimulatedBadgeForLiveOrCachedData() {
        DemoModeManager.setDemoMode(false)
        val weatherProvider = ProviderFactory.getWeatherProvider()

        val envelope = weatherProvider.getWeather("23.8103,90.4125")

        assertNotNull(envelope)
        assertFalse(
            "Demo Mode OFF must never produce SIMULATED badge on live/cached telemetry",
            envelope.source == DataSource.SIMULATED && envelope.note.contains("Demo Mode active")
        )
    }

    @Test
    fun testDemoModeOnAlwaysRendersSimulatedBadge() {
        DemoModeManager.setDemoMode(true)
        val weatherProvider = ProviderFactory.getWeatherProvider()
        val aircraftProvider = ProviderFactory.getAircraftProvider()
        val satelliteProvider = ProviderFactory.getSatelliteProvider()

        val wEnvelope = weatherProvider.getWeather("23.8103,90.4125")
        val aEnvelope = aircraftProvider.getNearbyAircraft(23.8103, 90.4125)
        val sEnvelope = satelliteProvider.getSatelliteTLE("25544")

        assertEquals("Demo Mode ON must force Weather to SIMULATED", DataSource.SIMULATED, wEnvelope.source)
        assertEquals("Demo Mode ON must force Aircraft to SIMULATED", DataSource.SIMULATED, aEnvelope.source)
        assertEquals("Demo Mode ON must force Satellite to SIMULATED", DataSource.SIMULATED, sEnvelope.source)
    }

    @Test
    fun testWeatherProviderFailureStatesNoComputedOrSimulated() {
        DemoModeManager.setDemoMode(false)
        val realWeather = OpenMeteoWeatherProvider()

        // 1. Timeout / Host Failure (No Cache)
        val envelope = realWeather.fetchWeatherForLocation(999.0, 999.0)
        assertNotNull(envelope)
        assertFalse("Failure state must NEVER return COMPUTED", envelope.source == DataSource.COMPUTED)
        assertFalse("Failure state must NEVER return SIMULATED when Demo Mode is OFF", envelope.source == DataSource.SIMULATED)
        assertTrue("Note must specify UNAVAILABLE", envelope.note.contains("UNAVAILABLE"))
    }

    @Test
    fun testAircraftProviderFailureStatesNoComputedOrSimulated() {
        DemoModeManager.setDemoMode(false)
        val realAircraft = AeroScopeAircraftProvider(baseUrl = "https://invalid-host-name-for-testing.local")

        // 1. Host Failure (No Cache)
        val envelope = realAircraft.getNearbyAircraft(23.8103, 90.4125)
        assertNotNull(envelope)
        assertFalse("Failure state must NEVER return COMPUTED", envelope.source == DataSource.COMPUTED)
        assertFalse("Failure state must NEVER return SIMULATED when Demo Mode is OFF", envelope.source == DataSource.SIMULATED)
        assertTrue("Note must specify UNAVAILABLE", envelope.note.contains("UNAVAILABLE"))
    }

    @Test
    fun testSatelliteProviderFailureStatesNoComputedOrSimulated() {
        DemoModeManager.setDemoMode(false)
        val realSatellite = CelesTrakSatelliteProvider()

        // 1. Invalid NORAD ID / Host Failure (No Cache)
        val envelope = realSatellite.getSatelliteTLE("invalid_norad_id_99999")
        assertNotNull(envelope)
        assertFalse("Failure state must NEVER return COMPUTED", envelope.source == DataSource.COMPUTED)
        assertFalse("Failure state must NEVER return SIMULATED when Demo Mode is OFF", envelope.source == DataSource.SIMULATED)
        assertTrue("Note must specify UNAVAILABLE", envelope.note.contains("UNAVAILABLE"))
    }
}
