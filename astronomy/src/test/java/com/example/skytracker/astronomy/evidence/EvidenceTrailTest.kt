package com.example.skytracker.astronomy.evidence

import com.example.skytracker.astronomy.core.Observer
import com.example.skytracker.astronomy.receipt.CanonicalReceiptData
import com.example.skytracker.astronomy.receipt.ReceiptBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EvidenceTrailTest {

    private val dhaka = Observer(23.8103, 90.4125)

    @Test(expected = IllegalArgumentException::class)
    fun testIdentificationResultRequiresNonEmptyEvidence() {
        IdentificationResult.create(
            targetName = "Sirius",
            objectType = "STAR",
            confidenceScore = 0.95f,
            evidenceList = emptyList(), // Empty list MUST throw IllegalArgumentException
            whatWouldChangeThisAnswer = "Shift in heading"
        )
    }

    @Test
    fun testEvidenceFormattingAndSerialization() {
        val now = System.currentTimeMillis()
        val result = EvidenceTrailBuilder.buildSkyLensIdentification(
            targetName = "Sirius",
            objectType = "STAR",
            catalogId = "HR2491",
            catalogVersion = "Yale BSC5 Rev 5 1991",
            observer = dhaka,
            locationAgeMs = 1200L,
            altDeg = 45.2,
            azDeg = 180.1,
            pitchDeg = 30f,
            headingUncertaintyDeg = 1.5f,
            magneticAccuracy = 3,
            angularOffsetDeg = 0.8,
            confidenceScore = 0.95f,
            rankedAlternatives = listOf("Procyon" to 12, "Betelgeuse" to 5),
            timestampMillis = now
        )

        assertEquals("Sirius", result.targetName)
        assertEquals(5, result.evidenceList.size)
        assertTrue("Evidence list must contain catalog match", result.evidenceList.any { it.source.contains("Yale BSC5") })
        assertTrue("Evidence list must contain sensor fusion quality", result.evidenceList.any { it.source.contains("Sensor Fusion") })
    }

    @Test
    fun testReceiptContainsEvidenceList() {
        val now = System.currentTimeMillis()
        val receiptData = CanonicalReceiptData(
            receiptId = "rc-101",
            observationId = "obs-101",
            targetName = "Sirius",
            objectType = "STAR",
            timestamp = now,
            coarseGeohash = "wh50v",
            altitudeDeg = 45.2,
            azimuthDeg = 180.1,
            visibilityScore = 85,
            sensorQuality = "30Hz Sensor Fusion OK, Mag Acc: 3/3",
            confidenceReasons = "Heading uncertainty < 1.5 deg",
            dataSourcesWithAges = "Meeus Core (0ms), Open-Meteo (12m)",
            identificationEvidence = "Verified 5 evidence claims (Yale BSC5, GPS, Meeus, Sensor Fusion, Line-of-sight)"
        )

        val json = ReceiptBuilder.buildCanonicalJson(receiptData)
        val hash = ReceiptBuilder.computeSha256Hash(json)

        assertTrue("Canonical JSON must contain evidence string", json.contains("identificationEvidence"))
        assertEquals(64, hash.length)
    }
}
