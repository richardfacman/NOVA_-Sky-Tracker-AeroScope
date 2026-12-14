package com.example.skytracker.astronomy.receipt

import java.security.MessageDigest

data class CanonicalReceiptData(
    val receiptId: String,
    val observationId: String,
    val targetName: String,
    val objectType: String,
    val timestamp: Long,
    val coarseGeohash: String,
    val altitudeDeg: Double,
    val azimuthDeg: Double,
    val visibilityScore: Int,
    val sensorQuality: String,
    val confidenceReasons: String,
    val dataSourcesWithAges: String,
    val appVersion: String = "1.0.0",
    val catalogVersion: String = "Yale BSC5 1991",
    val formulaVersions: String = "Meeus 1998 / Saemundsson 1986",
    val identificationEvidence: String = "Prompt 15 Cryptographic Evidence Verification Stub"
)

object ReceiptBuilder {

    fun buildCanonicalJson(data: CanonicalReceiptData): String {
        return """
        {
          "receiptId": "${data.receiptId}",
          "observationId": "${data.observationId}",
          "targetName": "${data.targetName}",
          "objectType": "${data.objectType}",
          "timestamp": ${data.timestamp},
          "coarseGeohash": "${data.coarseGeohash}",
          "altitudeDeg": ${data.altitudeDeg},
          "azimuthDeg": ${data.azimuthDeg},
          "visibilityScore": ${data.visibilityScore},
          "sensorQuality": "${data.sensorQuality}",
          "confidenceReasons": "${data.confidenceReasons}",
          "dataSourcesWithAges": "${data.dataSourcesWithAges}",
          "versions": {
            "app": "${data.appVersion}",
            "catalog": "${data.catalogVersion}",
            "formulas": "${data.formulaVersions}"
          },
          "identificationEvidence": "${data.identificationEvidence}"
        }
        """.trimIndent()
    }

    fun computeSha256Hash(canonicalJson: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(canonicalJson.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
