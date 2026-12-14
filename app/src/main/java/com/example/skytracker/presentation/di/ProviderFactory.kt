package com.example.skytracker.presentation.di

import com.example.skytracker.astronomy.demo.DemoModeManager
import com.example.skytracker.astronomy.provider.AircraftProvider
import com.example.skytracker.astronomy.provider.MockAircraftProvider
import com.example.skytracker.astronomy.provider.MockSatelliteProvider
import com.example.skytracker.astronomy.provider.MockWeatherProvider
import com.example.skytracker.astronomy.provider.SatelliteProvider
import com.example.skytracker.astronomy.provider.WeatherProvider
import com.example.skytracker.network.AeroScopeAircraftProvider
import com.example.skytracker.network.CelesTrakSatelliteProvider
import com.example.skytracker.network.OpenMeteoWeatherProvider

object ProviderFactory {

    private val realWeatherProvider by lazy { OpenMeteoWeatherProvider() }
    private val realAircraftProvider by lazy { AeroScopeAircraftProvider() }
    private val realSatelliteProvider by lazy { CelesTrakSatelliteProvider() }

    private val mockWeatherProvider by lazy { MockWeatherProvider() }
    private val mockAircraftProvider by lazy { MockAircraftProvider() }
    private val mockSatelliteProvider by lazy { MockSatelliteProvider() }

    fun getWeatherProvider(): WeatherProvider {
        return if (DemoModeManager.isDemoModeActive()) mockWeatherProvider else realWeatherProvider
    }

    fun getAircraftProvider(): AircraftProvider {
        return if (DemoModeManager.isDemoModeActive()) mockAircraftProvider else realAircraftProvider
    }

    fun getSatelliteProvider(): SatelliteProvider {
        return if (DemoModeManager.isDemoModeActive()) mockSatelliteProvider else realSatelliteProvider
    }
}
