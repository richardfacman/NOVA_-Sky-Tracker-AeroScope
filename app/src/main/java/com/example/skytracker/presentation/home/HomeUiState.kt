package com.example.skytracker.presentation.home

import com.example.skytracker.astronomy.core.Horizontal
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.MoonPhaseDetails
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.provider.AircraftData
import com.example.skytracker.astronomy.provider.SatelliteData
import com.example.skytracker.astronomy.provider.WeatherData
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.network.ConnectivityStatus

data class VisibleStarInfo(
    val name: String,
    val magnitude: Float,
    val horizontal: Horizontal
)

data class VisiblePlanetInfo(
    val name: String,
    val distanceAu: Double,
    val horizontal: Horizontal
)

data class MoonSummaryInfo(
    val altitudeDeg: Double,
    val azimuthDeg: Double,
    val cardinalDirection: String,
    val illuminatedPercent: Int,
    val phaseName: String,
    val details: MoonPhaseDetails
)

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class NoLocation(
        val message: String = "Waiting for location..."
    ) : HomeUiState

    data class PermissionDenied(
        val explanation: String = "Location permission is required for auto-detecting your horizon.",
        val manualCities: List<Pair<String, Observer>> = listOf(
            "Dhaka, Bangladesh" to Observer(23.8103, 90.4125, 10.0),
            "Saidpur, Bangladesh" to Observer(25.7781, 88.8972, 35.0),
            "London, UK" to Observer(51.5074, -0.1278, 11.0),
            "New York, USA" to Observer(40.7128, -74.0060, 10.0)
        )
    ) : HomeUiState

    data class Error(
        val message: String
    ) : HomeUiState

    data class Success(
        val observer: Observer,
        val connectivityStatus: ConnectivityStatus,
        val compassHeadingDeg: Float,
        val cardinalDirection: String,
        val confidenceLevel: ConfidenceLevel,
        val moonData: DataEnvelope<MoonSummaryInfo>,
        val starsData: DataEnvelope<List<VisibleStarInfo>>,
        val planetsData: DataEnvelope<List<VisiblePlanetInfo>>,
        val satelliteData: DataEnvelope<List<SatelliteData>>?,
        val aircraftData: DataEnvelope<List<AircraftData>>?,
        val weatherData: DataEnvelope<WeatherData>?,
        val skyVisibilitySummary: String = "Not calculated yet (Prompt 13)",
        val lastRecomputedMillis: Long
    ) : HomeUiState
}
