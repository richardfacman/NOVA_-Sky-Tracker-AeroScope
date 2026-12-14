package com.example.skytracker.astronomy.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataEnvelopeTest {

    @Test
    fun testDataEnvelopePropertiesAndExpiration() {
        val now = 1000000L
        val validUntil = 1060000L // Valid for 60s

        val envelope = DataEnvelope(
            value = "test_payload",
            source = DataSource.SIMULATED,
            fetchedAtMillis = now,
            validUntilMillis = validUntil,
            note = "SIMULATED: Test envelope"
        )

        assertEquals("test_payload", envelope.value)
        assertEquals(DataSource.SIMULATED, envelope.source)
        assertEquals(now, envelope.fetchedAtMillis)
        assertEquals(validUntil, envelope.validUntilMillis)
        assertEquals("SIMULATED: Test envelope", envelope.note)

        // Valid before expiration
        assertFalse(envelope.isExpired(1030000L))

        // Expired after validUntil
        assertTrue(envelope.isExpired(1070000L))
    }
}
