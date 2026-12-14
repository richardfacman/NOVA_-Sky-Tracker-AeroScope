package com.example.skytracker.astronomy.mystery

import com.example.skytracker.astronomy.evidence.EvidenceItem
import com.example.skytracker.astronomy.sensor.ConfidenceLevel
import java.util.Locale
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sqrt

data class MysteryTrajectorySample(
    val azimuthDeg: Double,
    val elevationDeg: Double,
    val timestampMs: Long
)

data class CandidateScore(
    val candidateName: String,
    val evidenceScore: Int, // 0..100 sum
    val detail: String
)

data class MysteryClassificationResult(
    val topCandidateName: String?,
    val candidateScores: List<CandidateScore>,
    val isInsufficientEvidence: Boolean,
    val insufficientReason: String?,
    val evidenceList: List<EvidenceItem>
)

object MysterySkyClassifier {

    /**
     * Classifies a trajectory sample sequence based on Bayesian likelihood model in FORMULAS.md Section 13.
     */
    fun classifyTrajectory(
        samples: List<MysteryTrajectorySample>,
        sensorConfidence: ConfidenceLevel,
        isBlinking: Boolean
    ): MysteryClassificationResult {
        val now = System.currentTimeMillis()

        // Insufficient evidence check 1: Sample count < 3
        if (samples.size < 3) {
            return MysteryClassificationResult(
                topCandidateName = null,
                candidateScores = emptyList(),
                isInsufficientEvidence = true,
                insufficientReason = "Insufficient evidence: minimum 3 trajectory samples required (collected ${samples.size})",
                evidenceList = listOf(EvidenceItem("Trajectory Sampling", "Mystery Sky Sampler", "Samples collected: ${samples.size} (Minimum required: 3)", now))
            )
        }

        // Insufficient evidence check 2: Sensor confidence LOW
        if (sensorConfidence == ConfidenceLevel.LOW) {
            return MysteryClassificationResult(
                topCandidateName = null,
                candidateScores = emptyList(),
                isInsufficientEvidence = true,
                insufficientReason = "Insufficient evidence: compass sensor confidence is LOW — recalibrate phone in Figure-8 gesture",
                evidenceList = listOf(EvidenceItem("Sensor Confidence", "Sensor Fusion Engine", "Compass orientation confidence is LOW", now, quality = "LOW"))
            )
        }

        // Calculate angular velocity (deg/sec)
        val first = samples.first()
        val last = samples.last()
        val dtSec = maxOf(0.1, (last.timestampMs - first.timestampMs) / 1000.0)

        val dAz = last.azimuthDeg - first.azimuthDeg
        val dEl = last.elevationDeg - first.elevationDeg
        val totalDistanceDeg = sqrt(dAz * dAz + dEl * dEl)
        val angularRateDegPerSec = totalDistanceDeg / dtSec

        // Bayesian Likelihood calculations
        val lStar = exp(- (angularRateDegPerSec.pow(2)) / (2 * 0.05 * 0.05)) * (if (isBlinking) 0.05 else 0.95)
        val lSat = exp(- ((angularRateDegPerSec - 0.5).pow(2)) / (2 * 0.35 * 0.35)) * (if (isBlinking) 0.02 else 0.98)
        val lAircraft = exp(- ((angularRateDegPerSec - 0.8).pow(2)) / (2 * 0.60 * 0.60)) * (if (isBlinking) 0.95 else 0.20)
        val lOther = 0.10

        // Priors: Star = 0.40, Aircraft = 0.30, Sat = 0.20, Other = 0.10
        val pStar = 0.40 * lStar
        val pAircraft = 0.30 * lAircraft
        val pSat = 0.20 * lSat
        val pOther = 0.10 * lOther

        val totalP = pStar + pAircraft + pSat + pOther

        val scoreStar = (pStar / totalP * 100).toInt().coerceIn(0, 100)
        val scoreAircraft = (pAircraft / totalP * 100).toInt().coerceIn(0, 100)
        val scoreSat = (pSat / totalP * 100).toInt().coerceIn(0, 100)
        val scoreOther = (100 - (scoreStar + scoreAircraft + scoreSat)).coerceIn(0, 100)

        val candidateScores = listOf(
            CandidateScore("Aircraft (Overhead Flight)", scoreAircraft, "Angular rate ${String.format(Locale.US, "%.2f", angularRateDegPerSec)}°/s, Blinking: $isBlinking"),
            CandidateScore("Satellite (SGP4 Orbit)", scoreSat, "Angular rate ${String.format(Locale.US, "%.2f", angularRateDegPerSec)}°/s, Smooth track"),
            CandidateScore("Catalog Star / Planet", scoreStar, "Fixed celestial background frame"),
            CandidateScore("Other / Unidentified", scoreOther, "Residual probability margin")
        ).sortedByDescending { it.evidenceScore }

        val top = candidateScores[0]
        val second = candidateScores[1]

        // Insufficient evidence check 3: Top candidate does not beat second by margin >= 15
        if (top.evidenceScore - second.evidenceScore < 15) {
            return MysteryClassificationResult(
                topCandidateName = null,
                candidateScores = candidateScores,
                isInsufficientEvidence = true,
                insufficientReason = "Insufficient evidence: top score (${top.candidateName} ${top.evidenceScore}%) fails to beat runner-up (${second.candidateName} ${second.evidenceScore}%) by 15% margin",
                evidenceList = listOf(
                    EvidenceItem("Trajectory Rate", "Mystery Sky Sampler", "Rate: ${String.format(Locale.US, "%.2f", angularRateDegPerSec)}°/s across ${samples.size} samples", now),
                    EvidenceItem("Bayesian Evidence Scores", "Probabilistic Classifier", "Top: ${top.candidateName} (${top.evidenceScore}%) vs ${second.candidateName} (${second.evidenceScore}%)", now)
                )
            )
        }

        val evidenceList = listOf(
            EvidenceItem("Trajectory Sampling", "30Hz Orientation Pipeline", "Recorded ${samples.size} samples over ${String.format(Locale.US, "%.1f", dtSec)}s (Rate: ${String.format(Locale.US, "%.2f", angularRateDegPerSec)}°/s)", now),
            EvidenceItem("Blinking Feature", "Visual Observation Input", "Blinking strobes flag: $isBlinking", now),
            EvidenceItem("Bayesian Probability Model", "Deterministic Likelihood Classifier", "Leading match: ${top.candidateName} (${top.evidenceScore}% evidence score)", now)
        )

        return MysteryClassificationResult(
            topCandidateName = top.candidateName,
            candidateScores = candidateScores,
            isInsufficientEvidence = false,
            insufficientReason = null,
            evidenceList = evidenceList
        )
    }
}
