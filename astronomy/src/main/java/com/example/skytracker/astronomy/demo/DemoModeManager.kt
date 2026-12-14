package com.example.skytracker.astronomy.demo

object DemoModeManager {

    private var isDemoModeEnabled = false

    fun setDemoMode(enabled: Boolean) {
        isDemoModeEnabled = enabled
    }

    fun isDemoModeActive(): Boolean = isDemoModeEnabled

    /**
     * Enforces that LIVE badges can NEVER be displayed while Demo Mode is active.
     */
    fun resolveBadgeLabel(originalSource: String): String {
        return if (isDemoModeEnabled) "SIMULATED" else originalSource
    }

    /**
     * Filters observations, excluding Demo Mode created data by default for Research Exports.
     */
    fun filterResearchObservations(
        allObservations: List<Pair<String, Boolean>> // Pair(ObservationId, isDemoData)
    ): List<String> {
        return allObservations.filter { !it.second }.map { it.first }
    }
}
