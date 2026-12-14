package com.example.skytracker.network

import com.example.skytracker.astronomy.demo.DemoModeManager
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.provider.AircraftData
import com.example.skytracker.astronomy.provider.AircraftProvider
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class AeroScopeAircraftProvider(
    private val baseUrl: String = "https://aeroscope-ai.vercel.app"
) : AircraftProvider {

    private val cache = ConcurrentHashMap<String, DataEnvelope<List<AircraftData>>>()

    override fun getNearbyAircraft(lat: Double, lon: Double): DataEnvelope<List<AircraftData>> {
        val cacheKey = String.format(Locale.US, "%.2f,%.2f", lat, lon)
        val now = System.currentTimeMillis()

        val cached = cache[cacheKey]
        if (cached != null && now < cached.validUntilMillis) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            return DataEnvelope(
                value = cached.value,
                source = source,
                fetchedAtMillis = cached.fetchedAtMillis,
                validUntilMillis = cached.validUntilMillis,
                note = "${source.name}: AeroScope aircraft telemetry (Age: ${(now - cached.fetchedAtMillis) / 1000}s)"
            )
        }

        return try {
            val urlString = "$baseUrl/api/nova/aircraft/nearby?lat=$lat&lon=$lon&radiusKm=50"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 4000
            connection.readTimeout = 4000

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val response = reader.readText()
                reader.close()

                val json = JSONObject(response)
                val dataArray = json.optJSONArray("data")
                val isSimulatedPayload = json.optString("source") == "SIMULATED" || DemoModeManager.isDemoModeActive()

                val aircraftList = mutableListOf<AircraftData>()
                if (dataArray != null) {
                    for (i in 0 until dataArray.length()) {
                        val obj = dataArray.getJSONObject(i)
                        aircraftList.add(
                            AircraftData(
                                id = obj.optString("id", "ac-$i"),
                                callsign = obj.optString("callsign", "UNK"),
                                lat = obj.optDouble("lat", lat),
                                lon = obj.optDouble("lon", lon),
                                altitudeFt = obj.optInt("altitudeFt", 30000),
                                speedKt = obj.optInt("groundSpeedKt", 450),
                                headingDeg = obj.optDouble("headingDeg", 0.0).toFloat()
                            )
                        )
                    }
                }

                val source = if (isSimulatedPayload) DataSource.SIMULATED else DataSource.LIVE
                val envelope = DataEnvelope<List<AircraftData>>(
                    value = aircraftList.toList(),
                    source = source,
                    fetchedAtMillis = now,
                    validUntilMillis = now + 15000L, // 15s cache
                    note = if (isSimulatedPayload) "SIMULATED: Demo Mode active" else "LIVE: AeroScope REST API"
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

    private fun fallbackCacheOrError(cacheKey: String, now: Long): DataEnvelope<List<AircraftData>> {
        val cached = cache[cacheKey]
        return if (cached != null) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            DataEnvelope(
                value = cached.value,
                source = source,
                fetchedAtMillis = cached.fetchedAtMillis,
                validUntilMillis = cached.validUntilMillis,
                note = "${source.name}: Stale aircraft telemetry (Aircraft data temporarily unavailable)"
            )
        } else {
            if (DemoModeManager.isDemoModeActive()) {
                val mockList = listOf(
                    AircraftData("a001", "UAE202", 23.84, 90.45, 38000, 480, 270f),
                    AircraftData("a002", "BAW117", 23.76, 90.39, 35000, 450, 110f)
                )
                DataEnvelope(
                    value = mockList,
                    source = DataSource.SIMULATED,
                    fetchedAtMillis = now,
                    validUntilMillis = now + 15000L,
                    note = "SIMULATED: Demo Mode active"
                )
            } else {
                DataEnvelope(
                    value = emptyList(),
                    source = DataSource.CACHED,
                    fetchedAtMillis = now,
                    validUntilMillis = now,
                    note = "UNAVAILABLE: AeroScope aircraft API unreachable"
                )
            }
        }
    }
}
