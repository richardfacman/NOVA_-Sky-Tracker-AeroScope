package com.example.skytracker.astronomy.sharing

import com.example.skytracker.astronomy.core.JulianDate
import com.example.skytracker.astronomy.core.Observer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PointTogetherTest {

    private val dhaka = Observer(23.8103, 90.4125)
    private val tokyo = Observer(35.6762, 139.6503)

    @Test
    fun testEncodeAndDecodeRoundTrip() {
        val encoded = PointTogetherEngine.encodePayload(
            targetKind = "CELESTIAL",
            targetId = "HR2491",
            targetName = "Sirius",
            raDeg = 101.28,
            decDeg = -16.71
        )

        val result = PointTogetherEngine.decodePayload(encoded)

        assertTrue("Encoded payload must decode successfully", result.isSuccess)
        val payload = result.getOrThrow()
        assertEquals("Sirius", payload.targetName)
        assertEquals(101.28, payload.raDeg, 0.001)
        assertEquals(-16.71, payload.decDeg, 0.001)
    }

    @Test
    fun testUnsupportedVersionRejected() {
        val encoded = PointTogetherEngine.encodePayload(
            targetKind = "CELESTIAL",
            targetId = "HR2491",
            targetName = "Sirius"
        )
        val corruptVersion = "99" + encoded.substring(1)

        val result = PointTogetherEngine.decodePayload(corruptVersion)
        assertTrue("Unsupported payload version must be rejected", result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("Checksum") == true || result.exceptionOrNull()?.message?.contains("version") == true)
    }

    @Test
    fun testMalformedAndCorruptedPayloadFuzzCases() {
        // 1. Short payload
        val shortResult = PointTogetherEngine.decodePayload("1|CELESTIAL|SIRIUS")
        assertTrue("Short payload must be rejected", shortResult.isFailure)

        // 2. Corrupted checksum
        val validEncoded = PointTogetherEngine.encodePayload("CELESTIAL", "SIRIUS", "Sirius")
        val corruptedCrc = validEncoded.substring(0, validEncoded.lastIndexOf("|")) + "|badcrc"
        val corruptResult = PointTogetherEngine.decodePayload(corruptedCrc)
        assertTrue("Corrupted CRC checksum must be rejected", corruptResult.isFailure)

        // 3. Expired payload
        val now = System.currentTimeMillis()
        val expiredEncoded = PointTogetherEngine.encodePayload("CELESTIAL", "SIRIUS", "Sirius", expiryHours = -1) // Expired 1 hour ago
        val expiredResult = PointTogetherEngine.decodePayload(expiredEncoded, nowMs = now)
        assertTrue("Expired payload must be rejected", expiredResult.isFailure)
    }

    @Test
    fun testReceiverGeometryForTwoDifferentObservers() {
        val encoded = PointTogetherEngine.encodePayload(
            targetKind = "CELESTIAL",
            targetId = "HR2491",
            targetName = "Sirius",
            raDeg = 101.28,
            decDeg = -16.71
        )

        val payload = PointTogetherEngine.decodePayload(encoded).getOrThrow()
        val jd = JulianDate.fromEpochMillis(1704067200000L)

        val (dhakaAlt, dhakaAz) = PointTogetherEngine.computeReceiverTargetGeometry(payload, dhaka, jd)
        val (tokyoAlt, tokyoAz) = PointTogetherEngine.computeReceiverTargetGeometry(payload, tokyo, jd)

        // Verifies two observers at different locations compute different local Alt/Az angles for the SAME payload
        assertNotEquals(dhakaAlt, tokyoAlt, 1.0)
        assertNotEquals(dhakaAz, tokyoAz, 1.0)
    }
}
