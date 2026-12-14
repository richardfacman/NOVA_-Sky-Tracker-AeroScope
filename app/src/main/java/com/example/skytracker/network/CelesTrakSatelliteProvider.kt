package com.example.skytracker.network

import com.example.skytracker.astronomy.demo.DemoModeManager
import com.example.skytracker.astronomy.model.DataEnvelope
import com.example.skytracker.astronomy.model.DataSource
import com.example.skytracker.astronomy.provider.SatelliteData
import com.example.skytracker.astronomy.provider.SatelliteProvider
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

class CelesTrakSatelliteProvider : SatelliteProvider {

    private val cache = ConcurrentHashMap<String, DataEnvelope<SatelliteData>>()

    override fun getSatelliteTLE(noradCatId: String): DataEnvelope<SatelliteData> {
        val now = System.currentTimeMillis()
        val cached = cache[noradCatId]

        if (cached != null && now < cached.validUntilMillis) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            return cached.copy(
                source = source,
                note = "${source.name}: CelesTrak GP/TLE dataset (Age: ${(now - cached.fetchedAtMillis) / 1000}s)"
            )
        }

        return try {
            val urlString = "https://celestrak.org/NORAD/elements/gp.php?CATNR=$noradCatId&FORMAT=tle"
            val connection = URL(urlString).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val reader = BufferedReader(InputStreamReader(connection.inputStream))
                val lines = reader.readLines()
                reader.close()

                if (lines.size >= 3) {
                    val satData = SatelliteData(
                        noradCatId = noradCatId,
                        name = lines[0].trim(),
                        line1 = lines[1].trim(),
                        line2 = lines[2].trim(),
                        epochTimestampMillis = now - 86400000L
                    )

                    val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.LIVE
                    val envelope = DataEnvelope(
                        value = satData,
                        source = source,
                        fetchedAtMillis = now,
                        validUntilMillis = now + 7200000L, // 2 hours
                        note = "${source.name}: CelesTrak GP/TLE REST API"
                    )

                    cache[noradCatId] = envelope
                    envelope
                } else {
                    fallbackCacheOrError(noradCatId, now)
                }
            } else {
                fallbackCacheOrError(noradCatId, now)
            }
        } catch (_: Exception) {
            fallbackCacheOrError(noradCatId, now)
        }
    }

    private fun fallbackCacheOrError(noradCatId: String, now: Long): DataEnvelope<SatelliteData> {
        val cached = cache[noradCatId]
        return if (cached != null) {
            val source = if (DemoModeManager.isDemoModeActive()) DataSource.SIMULATED else DataSource.CACHED
            cached.copy(
                source = source,
                note = "${source.name} (EXPIRED): CelesTrak GP/TLE dataset"
            )
        } else {
            if (DemoModeManager.isDemoModeActive()) {
                val issData = SatelliteData(
                    noradCatId = "25544",
                    name = "ISS (ZARYA)",
                    line1 = "1 25544U 98067A   24001.50000000  .00016717  00000-0  30000-3 0  9993",
                    line2 = "2 25544  51.6416 250.0000 0005000  0.0000 100.0000 15.49812345123456",
                    epochTimestampMillis = now - 86400000L * 2
                )
                DataEnvelope(
                    value = issData,
                    source = DataSource.SIMULATED,
                    fetchedAtMillis = now,
                    validUntilMillis = now,
                    note = "SIMULATED: Demo Mode active"
                )
            } else {
                val emptyData = SatelliteData(
                    noradCatId = noradCatId,
                    name = "UNAVAILABLE",
                    line1 = "",
                    line2 = "",
                    epochTimestampMillis = now
                )
                DataEnvelope(
                    value = emptyData,
                    source = DataSource.CACHED,
                    fetchedAtMillis = now,
                    validUntilMillis = now,
                    note = "UNAVAILABLE: CelesTrak satellite API unreachable"
                )
            }
        }
    }
}
