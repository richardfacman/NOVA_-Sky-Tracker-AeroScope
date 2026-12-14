package com.example.skytracker.network

import com.example.skytracker.astronomy.demo.DemoModeManager
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.provider.WeatherData
import com.example.skytracker.astronomy.provider.WeatherProvider
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class OpenMeteoWeatherProvider : WeatherProvider {

    private val cache = ConcurrentHashMap<String, DataEnvelope<WeatherData>>()

    override fun getWeather(stationId: String): DataEnvelope<WeatherData> {
        val parts = stationId.split(",")
        val lat = parts.getOrNull(0)?.toDoubleOrNull() ?: 23.8103
        val lon = parts.getOrNull(1)?.toDoubleOrNull() ?: 90.4125
        return fetchWeatherForLocation(lat, lon)
    }

    fun fetchWeatherForLocation(lat: Double, lon: Double): DataEnvelope<WeatherData> {
        val cacheKey = String.format(Locale.US, "%.2f,%.2f", lat, lon)
        val now = System.currentTimeMillis()

        val cached = cache[cacheKey]
        if (cached != null && now < cached.validUntilMillis) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            return cached.copy(
                source = source,
                note = "${source.name}: Open-Meteo weather observation (Age: ${(now - cached.fetchedAtMillis) / 1000}s)"
            )
        }

        return try {
            val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&hourly=cloud_cover,relative_humidity_2m,visibility&current_weather=true"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()

                val json = JSONObject(response)
                val currentWeather = json.optJSONObject("current_weather")
                val hourly = json.optJSONObject("hourly")

                val tempC = currentWeather?.optDouble("temperature", 20.0)?.toFloat() ?: 20f
                val cloudCovers = hourly?.optJSONArray("cloud_cover")
                val humidities = hourly?.optJSONArray("relative_humidity_2m")
                val visibilities = hourly?.optJSONArray("visibility")

                val cloudCover = cloudCovers?.optInt(0, 15) ?: 15
                val humidity = humidities?.optInt(0, 60) ?: 60
                val visibilityM = visibilities?.optInt(0, 10000) ?: 10000

                val weatherData = WeatherData(
                    stationId = cacheKey,
                    tempC = tempC,
                    cloudCoverPercent = cloudCover,
                    relativeHumidityPercent = humidity,
                    visibilityMeters = visibilityM,
                    flightCategory = if (cloudCover < 50 && visibilityM > 5000) "VFR" else "MVFR",
                    attributionText = "Weather data by Open-Meteo.com under CC BY 4.0"
                )

                val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.LIVE
                val envelope = DataEnvelope(
                    value = weatherData,
                    source = source,
                    fetchedAtMillis = now,
                    validUntilMillis = now + 1800000L, // 30 mins
                    note = "${source.name}: Open-Meteo REST API observation"
                )

                cache[cacheKey] = envelope
                envelope
            } else {
                fallbackCacheOrError(cacheKey, now)
            }
        } catch (_: Exception) {
            fallbackCacheOrError(cacheKey, now)
        }
    }

    private fun fallbackCacheOrError(cacheKey: String, now: Long): DataEnvelope<WeatherData> {
        val expired = cache[cacheKey]
        return if (expired != null) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            expired.copy(
                source = source,
                note = "${source.name} (EXPIRED): Stale Open-Meteo weather observation (Age: ${(now - expired.fetchedAtMillis) / 1000}s)"
            )
        } else {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            DataEnvelope(
                value = WeatherData(cacheKey, 20f, null, null, null, "UNAVAILABLE"),
                source = source,
                fetchedAtMillis = now,
                validUntilMillis = now,
                note = if (DemoModeManager.isDemoModeActive()) "SIMULATED: Demo Mode active" else "UNAVAILABLE: Open-Meteo API unreachable"
            )
        }
    }
}
