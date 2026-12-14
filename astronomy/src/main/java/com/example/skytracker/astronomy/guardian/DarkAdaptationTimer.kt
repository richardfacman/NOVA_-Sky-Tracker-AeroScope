package com.example.skytracker.astronomy.guardian

data class DarkAdaptationState(
    val elapsedSeconds: Long,
    val adaptationPercentage: Int, // 0..100%
    val isFullyDarkAdapted: Boolean,
    val sourceCitation: String = "Rhoades & Blaustein (2012), Visual Adaptation Mechanics (20-30 min adaptation window)",
    val brightWarningText: String = "⚠ DARK ADAPTATION WARNING: Switching to camera or bright mode will reset your 20-minute eye dark-adaptation timer."
)

object DarkAdaptationTimer {

    const val FULL_ADAPTATION_SECONDS = 1200L // 20 minutes (1200 seconds)

    fun calculateState(startTimeMs: Long, nowMs: Long): DarkAdaptationState {
        val elapsedSec = (nowMs - startTimeMs).coerceAtLeast(0L) / 1000L
        val percent = ((elapsedSec.toDouble() / FULL_ADAPTATION_SECONDS) * 100.0).toInt().coerceIn(0, 100)

        return DarkAdaptationState(
            elapsedSeconds = elapsedSec,
            adaptationPercentage = percent,
            isFullyDarkAdapted = elapsedSec >= FULL_ADAPTATION_SECONDS
        )
    }
}
