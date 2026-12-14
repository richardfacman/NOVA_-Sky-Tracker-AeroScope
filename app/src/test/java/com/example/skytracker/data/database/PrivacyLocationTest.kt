package com.example.skytracker.data.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyLocationTest {

    @Test
    fun testObservationEntityStoresCoarseGeohashAndNoExactCoordinates() {
        val obs = ObservationEntity(
            id = "obs-101",
            targetId = "HR2491",
            targetName = "Sirius",
            objectType = "STAR",
            raDeg = 101.28,
            decDeg = -16.71,
            altitudeDeg = 45.0,
            azimuthDeg = 180.0,
            notes = "Spotted bright Sirius",
            timestamp = System.currentTimeMillis(),
            geohash = "wh50v", // Geohash 5 (~5km grid cell)
            evidenceFingerprint = "hmac-sig-123"
        )

        // Verify geohash format (length 5)
        assertEquals(5, obs.geohash.length)

        // Verify no raw latitude/longitude fields exist in ObservationEntity
        val entityFields = ObservationEntity::class.java.declaredFields.map { it.name }
        assertFalse("ObservationEntity must NOT contain exact latitude field", entityFields.contains("latitude"))
        assertFalse("ObservationEntity must NOT contain exact longitude field", entityFields.contains("longitude"))
        assertFalse("ObservationEntity must NOT contain exact lat field", entityFields.contains("lat"))
        assertFalse("ObservationEntity must NOT contain exact lon field", entityFields.contains("lon"))
        assertTrue("ObservationEntity must contain coarse geohash field", entityFields.contains("geohash"))
    }
}
