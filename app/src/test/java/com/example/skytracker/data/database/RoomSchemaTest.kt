package com.example.skytracker.data.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RoomSchemaTest {

    @Test
    fun testObservationAndReceiptEntitySchemaMapping() {
        val obsId = "obs-test-01"
        val receiptId = "rc-test-01"

        val obs = ObservationEntity(
            id = obsId,
            targetId = "MOON",
            targetName = "Moon",
            objectType = "MOON",
            raDeg = 45.0,
            decDeg = 12.0,
            altitudeDeg = 60.0,
            azimuthDeg = 120.0,
            notes = "Waxing gibbous moon",
            timestamp = 1704067200000L,
            geohash = "wh50v",
            evidenceFingerprint = "sig-abc",
            visibilityScore = 90,
            confidenceLevel = "HIGH"
        )

        val receipt = ReceiptEntity(
            receiptId = receiptId,
            observationId = obsId,
            canonicalJson = "{\"test\":true}",
            sha256Hash = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
            sensorQuality = "30Hz Sensor Fusion OK",
            confidenceReasons = "Compass accuracy 3/3",
            dataSourcesWithAges = "Meeus Core (0ms)",
            hmacSignature = "sig-abc",
            createdAt = 1704067200000L
        )

        val item = ObservationWithReceipt(obs, receipt)

        assertNotNull("ObservationWithReceipt must map observation", item.observation)
        assertNotNull("ObservationWithReceipt must map receipt", item.receipt)
        assertEquals(obsId, item.observation.id)
        assertEquals(obsId, item.receipt!!.observationId)
        assertEquals(64, item.receipt!!.sha256Hash.length) // SHA-256 hex length = 64
    }
}
