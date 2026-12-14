package com.example.skytracker.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytracker.astronomy.catalog.StarCatalog
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.ephemeris.Planet
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.provider.AircraftProvider
import com.example.skytracker.astronomy.provider.MockLightPollutionProvider
import com.example.skytracker.astronomy.provider.SatelliteProvider
import com.example.skytracker.astronomy.provider.WeatherProvider
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import com.example.skytracker.astronomy.time.Clock
import com.example.skytracker.astronomy.visibility.SkyVisibilityEngine
import com.example.skytracker.network.ConnectivityMonitor
import com.example.skytracker.network.ConnectivityStatus
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(
    private val clock: Clock,
    private val connectivityMonitor: ConnectivityMonitor,
    private val weatherProvider: WeatherProvider,
    private val aircraftProvider: AircraftProvider,
    private val satelliteProvider: SatelliteProvider,
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var currentObserver: Observer? = null
    private var lastRecomputeTimeBucket: Long = -1L
    private var isPermissionDenied: Boolean = false

    fun updateObserver(observer: Observer) {
        currentObserver = observer
        isPermissionDenied = false
        recomputeSkyDataIfNeeded(force = true)
    }

    fun setPermissionDenied(denied: Boolean) {
        isPermissionDenied = denied
        if (denied && currentObserver == null) {
            _uiState.value = HomeUiState.PermissionDenied()
        }
    }

    fun selectManualCity(cityObserver: Observer) {
        updateObserver(cityObserver)
    }

    fun refreshData() {
        recomputeSkyDataIfNeeded(force = true)
    }

    private fun recomputeSkyDataIfNeeded(force: Boolean = false) {
        val observer = currentObserver
        if (observer == null) {
            if (isPermissionDenied) {
                _uiState.value = HomeUiState.PermissionDenied()
            } else {
                _uiState.value = HomeUiState.NoLocation()
            }
            return
        }

        val currentTime = clock.currentTimeMillis()
        val timeBucket = currentTime / (5 * 60 * 1000L) // 5-minute bucket policy

        if (!force && timeBucket == lastRecomputeTimeBucket && _uiState.value is HomeUiState.Success) {
            return
        }

        lastRecomputeTimeBucket = timeBucket

        viewModelScope.launch {
            val successState = withContext(computationDispatcher) {
                computeHomeSuccessState(observer, currentTime)
            }
            _uiState.value = successState
        }
    }

    private fun computeHomeSuccessState(observer: Observer, currentTime: Long): HomeUiState.Success {
        val jd = JulianDate.fromEpochMillis(currentTime)

        // 1. Moon
        val moonEq = AstroEngine.calculateMoonPosition(jd, observer)
        val moonHoriz = AstroEngine.equatorialToHorizontal(moonEq, observer, jd, withRefraction = true)
        val moonPhase = AstroEngine.calculateMoonPhaseDetails(jd)
        val cardinalDir = getCardinalDirection(moonHoriz.azimuthDeg)

        val moonSummary = MoonSummaryInfo(
            altitudeDeg = moonHoriz.altitudeDeg,
            azimuthDeg = moonHoriz.azimuthDeg,
            cardinalDirection = cardinalDir,
            illuminatedPercent = moonPhase.illuminatedPercent,
            phaseName = moonPhase.phaseName,
            details = moonPhase
        )

        val moonEnvelope = DataEnvelope(
            value = moonSummary,
            source = DataSource.COMPUTED,
            fetchedAtMillis = currentTime,
            validUntilMillis = currentTime + 300000L,
            note = "COMPUTE: Real-time offline Meeus lunar ephemeris"
        )

        // 2. Stars
        val visibleStars = StarCatalog.STARS.mapNotNull { star ->
            val horiz = AstroEngine.equatorialToHorizontal(star.toEquatorial(), observer, jd)
            if (horiz.altitudeDeg > 0.0) {
                VisibleStarInfo(star.name, star.vMag, horiz)
            } else null
        }.sortedBy { it.magnitude }.take(5)

        val starsEnvelope = DataEnvelope(
            value = visibleStars,
            source = DataSource.COMPUTED,
            fetchedAtMillis = currentTime,
            validUntilMillis = currentTime + 300000L,
            note = "COMPUTE: Catalog stars above local horizon"
        )

        // 3. Planets
        val visiblePlanets = Planet.entries.mapNotNull { planet ->
            val eq = AstroEngine.calculatePlanetPosition(planet, jd)
            val horiz = AstroEngine.equatorialToHorizontal(eq, observer, jd)
            if (horiz.altitudeDeg > 0.0) {
                VisiblePlanetInfo(planet.name, eq.distanceAu, horiz)
            } else null
        }

        val planetsEnvelope = DataEnvelope(
            value = visiblePlanets,
            source = DataSource.COMPUTED,
            fetchedAtMillis = currentTime,
            validUntilMillis = currentTime + 300000L,
            note = "COMPUTE: Geocentric planetary ephemeris"
        )

        // 4. Weather & Aircraft & Light Pollution
        val weatherEnv = try {
            weatherProvider.getWeather("KJFK")
        } catch (_: Exception) { null }

        val aircraftEnv = try {
            aircraftProvider.getNearbyAircraft(observer.latitudeDeg, observer.longitudeDeg)
        } catch (_: Exception) { null }

        val isOnline = connectivityMonitor.status.value == ConnectivityStatus.ONLINE

        // 5. Sky Visibility Score (Real calculation via SkyVisibilityEngine)
        val lightPollution = MockLightPollutionProvider().getBortleClass(observer.latitudeDeg, observer.longitudeDeg).value
        val visResult = SkyVisibilityEngine.calculateVisibilityScore(
            observer = observer,
            julianDate = jd,
            weather = if (isOnline) weatherEnv?.value else null,
            lightPollution = lightPollution
        )

        return HomeUiState.Success(
            observer = observer,
            connectivityStatus = connectivityMonitor.status.value,
            compassHeadingDeg = 180f,
            cardinalDirection = "S",
            confidenceLevel = ConfidenceLevel.HIGH,
            moonData = moonEnvelope,
            starsData = starsEnvelope,
            planetsData = planetsEnvelope,
            satelliteData = null, // "Satellite data not loaded" (no fake TLEs)
            aircraftData = if (isOnline) aircraftEnv else null,
            weatherData = if (isOnline) weatherEnv else null,
            skyVisibilitySummary = "${visResult.score}/100 — ${visResult.qualifierLabel}",
            lastRecomputedMillis = currentTime
        )
    }

    private fun getCardinalDirection(azimuthDeg: Double): String {
        val directions = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val index = (((azimuthDeg + 22.5) % 360.0) / 45.0).toInt().coerceIn(0, 7)
        return directions[index]
    }
}
