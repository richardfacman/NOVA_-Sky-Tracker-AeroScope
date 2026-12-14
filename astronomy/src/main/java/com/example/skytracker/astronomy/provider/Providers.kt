package com.example.skytracker.astronomy.provider

import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource

data class WeatherData(
    val stationId: String,
    val tempC: Float,
    val cloudCoverPercent: Int?,
    val relativeHumidityPercent: Int?,
    val visibilityMeters: Int?,
    val flightCategory: String,
    val attributionText: String = "Weather data by Open-Meteo.com under CC BY 4.0"
)

data class AircraftData(
    val id: String,
    val callsign: String,
    val lat: Double,
    val lon: Double,
    val altitudeFt: Int,
    val speedKt: Int,
    val headingDeg: Float
)

data class SatelliteData(
    val noradCatId: String,
    val name: String,
    val line1: String,
    val line2: String,
    val epochTimestampMillis: Long = System.currentTimeMillis() - 86400000L * 2
)

data class TerrainData(
    val elevationMeters: Double,
    val horizonAngleDeg: Double
)

data class LightPollutionData(
    val bortleClass: Int,
    val sqmValue: Float
)

interface WeatherProvider {
    fun getWeather(stationId: String): DataEnvelope<WeatherData>
}

interface AircraftProvider {
    fun getNearbyAircraft(lat: Double, lon: Double): DataEnvelope<List<AircraftData>>
}

interface SatelliteProvider {
    fun getSatelliteTLE(noradCatId: String): DataEnvelope<SatelliteData>
}

interface TerrainProvider {
    fun getElevation(lat: Double, lon: Double): DataEnvelope<TerrainData>
}

interface LightPollutionProvider {
    fun getBortleClass(lat: Double, lon: Double): DataEnvelope<LightPollutionData>
}

// Mock Implementations (All marked DataSource.SIMULATED with explicit note)

class MockWeatherProvider : WeatherProvider {
    override fun getWeather(stationId: String): DataEnvelope<WeatherData> {
        val now = System.currentTimeMillis()
        return DataEnvelope(
            value = WeatherData(stationId, 18.5f, 15, 60, 10000, "VFR"),
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = now + 1800000L,
            note = "SIMULATED: Mock weather observation dataset"
        )
    }
}

class MockAircraftProvider : AircraftProvider {
    override fun getNearbyAircraft(lat: Double, lon: Double): DataEnvelope<List<AircraftData>> {
        val now = System.currentTimeMillis()
        val mockAircraft = listOf(
            AircraftData("a001", "UAE202", lat + 0.05, lon + 0.05, 38000, 480, 270f),
            AircraftData("a002", "BAW117", lat - 0.08, lon - 0.02, 35000, 450, 110f)
        )
        return DataEnvelope(
            value = mockAircraft,
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = now + 15000L,
            note = "SIMULATED: Mock aircraft telemetry dataset"
        )
    }
}

class MockSatelliteProvider : SatelliteProvider {
    override fun getSatelliteTLE(noradCatId: String): DataEnvelope<SatelliteData> {
        val now = System.currentTimeMillis()
        val mockTle = SatelliteData(
            noradCatId = noradCatId,
            name = "ISS (ZARYA)",
            line1 = "1 25544U 98067A   24001.50000000  .00016717  00000-0  30000-3 0  9993",
            line2 = "2 25544  51.6416 250.0000 0005000  0.0000 100.0000 15.49812345123456",
            epochTimestampMillis = now - 86400000L * 2
        )
        return DataEnvelope(
            value = mockTle,
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = now + 86400000L,
            note = "SIMULATED: Mock TLE orbital parameter dataset"
        )
    }
}

class MockTerrainProvider : TerrainProvider {
    override fun getElevation(lat: Double, lon: Double): DataEnvelope<TerrainData> {
        val now = System.currentTimeMillis()
        return DataEnvelope(
            value = TerrainData(15.0, 2.0),
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = now + 86400000L * 30,
            note = "SIMULATED: Mock elevation horizon profile dataset"
        )
    }
}

class MockLightPollutionProvider : LightPollutionProvider {
    override fun getBortleClass(lat: Double, lon: Double): DataEnvelope<LightPollutionData> {
        val now = System.currentTimeMillis()
        return DataEnvelope(
            value = LightPollutionData(4, 20.5f),
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = now + 86400000L * 30,
            note = "SIMULATED: Mock Bortle scale light pollution dataset"
        )
    }
}
