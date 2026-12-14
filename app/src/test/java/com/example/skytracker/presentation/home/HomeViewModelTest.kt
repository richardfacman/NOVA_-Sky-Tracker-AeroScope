package com.example.skytracker.presentation.home

import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.provider.MockAircraftProvider
import com.example.skytracker.astronomy.provider.MockSatelliteProvider
import com.example.skytracker.astronomy.provider.MockWeatherProvider
import com.example.skytracker.astronomy.time.FakeClock
import com.example.skytracker.network.FakeConnectivityMonitor
import com.example.skytracker.network.ConnectivityStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeClock = FakeClock(1000000L)
    private val fakeConnectivity = FakeConnectivityMonitor(ConnectivityStatus.ONLINE)
    private val mockWeather = MockWeatherProvider()
    private val mockAircraft = MockAircraftProvider()
    private val mockSatellite = MockSatelliteProvider()

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HomeViewModel(
            clock = fakeClock,
            connectivityMonitor = fakeConnectivity,
            weatherProvider = mockWeather,
            aircraftProvider = mockAircraft,
            satelliteProvider = mockSatellite,
            computationDispatcher = UnconfinedTestDispatcher(testDispatcher.scheduler)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialStateIsNoLocation() {
        val state = viewModel.uiState.value
        assertTrue("Initial state must be NoLocation or Loading", state is HomeUiState.NoLocation || state is HomeUiState.Loading)
    }

    @Test
    fun testPermissionDeniedState() {
        viewModel.setPermissionDenied(true)
        val state = viewModel.uiState.value
        assertTrue("State must be PermissionDenied", state is HomeUiState.PermissionDenied)
        val deniedState = state as HomeUiState.PermissionDenied
        assertTrue("Manual cities list must not be empty", deniedState.manualCities.isNotEmpty())
    }

    @Test
    fun testUpdateObserverComputesSuccessState() = runTest {
        val observer = Observer(23.8103, 90.4125) // Dhaka
        viewModel.updateObserver(observer)

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue("State must be Success", state is HomeUiState.Success)
        val success = state as HomeUiState.Success

        assertEquals(23.8103, success.observer.latitudeDeg, 0.001)
        assertEquals(90.4125, success.observer.longitudeDeg, 0.001)

        // Verify computed Moon data
        assertTrue("Moon illuminated percent must be between 0 and 100", success.moonData.value.illuminatedPercent in 0..100)

        // Verify visible stars
        assertTrue("Visible stars list must not be empty for Dhaka", success.starsData.value.isNotEmpty())

        // Verify satellite data is null ("Satellite data not loaded")
        assertEquals(null, success.satelliteData)

        // Verify aircraft data carries SIMULATED badge
        assertEquals("SIMULATED: Mock aircraft telemetry dataset", success.aircraftData?.note)
    }
}
