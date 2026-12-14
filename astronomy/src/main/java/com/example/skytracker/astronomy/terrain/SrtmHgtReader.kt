package com.example.skytracker.astronomy.terrain

import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

enum class TerrainState {
    TERRAIN_LOADED,
    TERRAIN_NOT_LOADED,
    USER_TRACED_ONLY
}

class SrtmHgtReader {

    private val loadedTiles = mutableMapOf<String, ShortArray>()
    private val tileResolutionMap = mutableMapOf<String, Int>()

    /**
     * Imports and parses an SRTM .hgt tile from an input stream or file bytes.
     */
    fun parseHgtTileStream(tileName: String, inputStream: InputStream): Boolean {
        return try {
            val bytes = inputStream.readBytes()
            val sampleCount = when (bytes.size) {
                2884802 -> 1201 // SRTM3 (3 arc-second)
                25934402 -> 3601 // SRTM1 (1 arc-second)
                else -> return false
            }

            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
            val shorts = ShortArray(sampleCount * sampleCount)
            for (i in shorts.indices) {
                shorts[i] = buffer.short
            }

            val normalizedKey = tileName.uppercase().substringBefore(".")
            loadedTiles[normalizedKey] = shorts
            tileResolutionMap[normalizedKey] = sampleCount
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Looks up elevation in meters at lat/lon using bilinear interpolation.
     */
    fun getElevationMeters(lat: Double, lon: Double): Short? {
        val latFloor = floor(lat).toInt()
        val lonFloor = floor(lon).toInt()

        val latChar = if (latFloor >= 0) 'N' else 'S'
        val lonChar = if (lonFloor >= 0) 'E' else 'W'

        val latStr = String.format("%c%02d", latChar, Math.abs(latFloor))
        val lonStr = String.format("%c%03d", lonChar, Math.abs(lonFloor))
        val tileKey = "$latStr$lonStr"

        val shorts = loadedTiles[tileKey] ?: return null
        val N = tileResolutionMap[tileKey] ?: 1201

        val row = (1.0 - (lat - floor(lat))) * (N - 1)
        val col = (lon - floor(lon)) * (N - 1)

        val r0 = row.toInt().coerceIn(0, N - 2)
        val c0 = col.toInt().coerceIn(0, N - 2)
        val rFrac = row - r0
        val cFrac = col - c0

        val z00 = shorts[r0 * N + c0].toInt()
        val z01 = shorts[r0 * N + (c0 + 1)].toInt()
        val z10 = shorts[(r0 + 1) * N + c0].toInt()
        val z11 = shorts[(r0 + 1) * N + (c0 + 1)].toInt()

        if (z00 == -32768 || z01 == -32768 || z10 == -32768 || z11 == -32768) {
            return null // Void data
        }

        val interpolated = (1 - rFrac) * ((1 - cFrac) * z00 + cFrac * z01) +
                rFrac * ((1 - cFrac) * z10 + cFrac * z11)

        return interpolated.toInt().toShort()
    }

    fun isTileLoadedForLocation(lat: Double, lon: Double): Boolean {
        return getElevationMeters(lat, lon) != null
    }

    /**
     * Ray-marches 360 azimuth rays out to maxDistanceKm from observer location.
     */
    fun rayMarchHorizonProfile(
        obsLat: Double,
        obsLon: Double,
        obsElevationM: Double = 10.0,
        maxDistanceKm: Double = 50.0,
        stepKm: Double = 0.5
    ): HorizonProfile? {
        if (!isTileLoadedForLocation(obsLat, obsLon)) return null

        val horizonAngles = FloatArray(360)
        val rEarthM = 6371000.0

        for (azIdx in 0 until 360) {
            val azRad = Math.toRadians(azIdx.toDouble())
            var maxApparentAlt = -90.0
            var dKm = stepKm

            while (dKm <= maxDistanceKm) {
                val dMeters = dKm * 1000.0
                val lat0Rad = Math.toRadians(obsLat)
                val lon0Rad = Math.toRadians(obsLon)
                val dOverR = dMeters / rEarthM

                val targetLatRad = asin(sin(lat0Rad) * cos(dOverR) + cos(lat0Rad) * sin(dOverR) * cos(azRad))
                val targetLonRad = lon0Rad + atan2(sin(azRad) * sin(dOverR) * cos(lat0Rad), cos(dOverR) - sin(lat0Rad) * sin(targetLatRad))

                val tLat = Math.toDegrees(targetLatRad)
                val tLon = Math.toDegrees(targetLonRad)

                val terrainH = getElevationMeters(tLat, tLon)?.toDouble() ?: 0.0

                val apparentAlt = HorizonEngine.calculateApparentElevationAngle(obsElevationM, dMeters, terrainH)
                if (apparentAlt > maxApparentAlt) {
                    maxApparentAlt = apparentAlt
                }

                dKm += stepKm
            }

            horizonAngles[azIdx] = Math.max(0.0, maxApparentAlt).toFloat()
        }

        return HorizonProfile(
            elevationAnglesDeg = horizonAngles,
            sourceNote = "Real SRTM DEM Ray-Marched Horizon Profile"
        )
    }
}
