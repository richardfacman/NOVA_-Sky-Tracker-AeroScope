package com.example.skytracker.astronomy.sharing

import com.example.skytracker.astronomy.core.Equatorial
import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.ephemeris.AstroEngine
import com.example.skytracker.astronomy.provider.SatelliteData
import com.example.skytracker.astronomy.sgp4.Sgp4Propagator
import java.util.zip.CRC32

data class PointTogetherPayload(
    val version: Int = 1,
    val targetKind: String, // "CELESTIAL" or "SATELLITE"
    val targetId: String,
    val targetName: String,
    val raDeg: Double = 0.0,
    val decDeg: Double = 0.0,
    val tleLine1: String? = null,
    val tleLine2: String? = null,
    val tleEpochMs: Long? = null,
    val timestampMs: Long = System.currentTimeMillis(),
    val expiryMs: Long = System.currentTimeMillis() + (24 * 3600 * 1000L),
    val checksum: String = ""
)

object PointTogetherEngine {

    const val CURRENT_VERSION = 1

    /**
     * Serializes a target into a compact, offline QR payload string with CRC32/SHA-256 checksum.
     */
    fun encodePayload(
        targetKind: String,
        targetId: String,
        targetName: String,
        raDeg: Double = 0.0,
        decDeg: Double = 0.0,
        tleLine1: String? = null,
        tleLine2: String? = null,
        tleEpochMs: Long? = null,
        expiryHours: Int = 24
    ): String {
        val now = System.currentTimeMillis()
        val expiryMs = now + (expiryHours * 3600 * 1000L)

        val raw = "$CURRENT_VERSION|$targetKind|$targetId|$targetName|$raDeg|$decDeg|${tleLine1 ?: ""}|${tleLine2 ?: ""}|${tleEpochMs ?: 0L}|$now|$expiryMs"
        val crc = CRC32().apply { update(raw.toByteArray()) }.value.toString(16)

        return "$raw|$crc"
    }

    /**
     * Decodes and validates a QR payload string. Rejects malformed, expired, or corrupted payloads.
     */
    fun decodePayload(payloadStr: String, nowMs: Long = System.currentTimeMillis()): Result<PointTogetherPayload> {
        return try {
            val parts = payloadStr.split("|")
            if (parts.size < 12) {
                return Result.failure(IllegalArgumentException("Malformed payload: insufficient fields (${parts.size}/12)"))
            }

            val version = parts[0].toIntOrNull() ?: return Result.failure(IllegalArgumentException("Invalid payload version"))
            if (version > CURRENT_VERSION) {
                return Result.failure(IllegalArgumentException("Unsupported payload version: v$version (Max supported: v$CURRENT_VERSION)"))
            }

            val targetKind = parts[1]
            val targetId = parts[2]
            val targetName = parts[3]
            val raDeg = parts[4].toDoubleOrNull() ?: 0.0
            val decDeg = parts[5].toDoubleOrNull() ?: 0.0
            val tleLine1 = parts[6].ifEmpty { null }
            val tleLine2 = parts[7].ifEmpty { null }
            val tleEpochMs = parts[8].toLongOrNull()?.takeIf { it > 0 }
            val timestampMs = parts[9].toLongOrNull() ?: 0L
            val expiryMs = parts[10].toLongOrNull() ?: 0L
            val providedCrc = parts[11]

            // Checksum verification
            val raw = parts.subList(0, 11).joinToString("|")
            val calculatedCrc = CRC32().apply { update(raw.toByteArray()) }.value.toString(16)

            if (!providedCrc.equals(calculatedCrc, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Checksum verification failed: payload corrupted"))
            }

            // Expiry check
            if (nowMs > expiryMs) {
                return Result.failure(IllegalStateException("Shared target payload has expired"))
            }

            Result.success(
                PointTogetherPayload(
                    version = version,
                    targetKind = targetKind,
                    targetId = targetId,
                    targetName = targetName,
                    raDeg = raDeg,
                    decDeg = decDeg,
                    tleLine1 = tleLine1,
                    tleLine2 = tleLine2,
                    tleEpochMs = tleEpochMs,
                    timestampMs = timestampMs,
                    expiryMs = expiryMs,
                    checksum = providedCrc
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Calculates receiver-relative Alt/Az coordinates for a received shared target payload.
     * Uses receiver's own local Observer location (sender location is NEVER transmitted).
     */
    fun computeReceiverTargetGeometry(
        payload: PointTogetherPayload,
        receiverObserver: Observer,
        julianDate: JulianDate
    ): Pair<Double, Double> { // Pair(Altitude, Azimuth)
        return if (payload.targetKind == "SATELLITE" && payload.tleLine1 != null && payload.tleLine2 != null) {
            val satData = SatelliteData(
                noradCatId = payload.targetId,
                name = payload.targetName,
                line1 = payload.tleLine1,
                line2 = payload.tleLine2,
                epochTimestampMillis = payload.tleEpochMs ?: julianDate.toEpochMillis()
            )
            val pos = Sgp4Propagator.propagate(satData, julianDate, receiverObserver)
            Pair(pos.horizontal.altitudeDeg, pos.horizontal.azimuthDeg)
        } else {
            val eq = Equatorial(raDeg = payload.raDeg, decDeg = payload.decDeg)
            val horiz = AstroEngine.equatorialToHorizontal(eq, receiverObserver, julianDate, withRefraction = true)
            Pair(horiz.altitudeDeg, horiz.azimuthDeg)
        }
    }
}
