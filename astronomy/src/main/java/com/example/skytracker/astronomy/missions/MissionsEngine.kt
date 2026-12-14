package com.example.skytracker.astronomy.missions

import java.util.Calendar
import java.util.TimeZone

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val targetCount: Int,
    val category: String, // "STARGAZING", "NAVIGATION", "SATELLITE", "MOON"
    val lessonGuideNote: String? = null
)

data class UserMissionProgress(
    val missionId: String,
    val currentProgress: Int,
    val isCompleted: Boolean,
    val completedAtMs: Long? = null
)

object MissionsEngine {

    val DEFINITIONS = listOf(
        MissionDefinition(
            id = "first_light",
            title = "First Light",
            description = "Log your first verified celestial observation record to Sky Journey.",
            xpReward = 100,
            targetCount = 1,
            category = "STARGAZING"
        ),
        MissionDefinition(
            id = "five_constellations",
            title = "Constellation Surveyor",
            description = "Identify and log 5 DISTINCT catalog objects with verifiable receipts.",
            xpReward = 250,
            targetCount = 5,
            category = "STARGAZING"
        ),
        MissionDefinition(
            id = "night_hunter",
            title = "Night Hunter",
            description = "Maintain a stable lock on a celestial target in Sky Lens AR for at least 3.0 seconds.",
            xpReward = 300,
            targetCount = 1,
            category = "STARGAZING"
        ),
        MissionDefinition(
            id = "satellite_hunter",
            title = "Orbital Satellite Hunter",
            description = "Track and log an active SGP4 propagated orbital satellite pass (ISS or Tiangong).",
            xpReward = 400,
            targetCount = 1,
            category = "SATELLITE"
        ),
        MissionDefinition(
            id = "moon_7_days",
            title = "Lunar Cycle Tracker",
            description = "Observe and log Moon observations on 7 DISTINCT calendar days in your local timezone.",
            xpReward = 500,
            targetCount = 7,
            category = "MOON"
        ),
        MissionDefinition(
            id = "navigator_polaris",
            title = "Celestial Navigator Training",
            description = "Locate Polaris (Dhruvatara) and verify that its measured altitude matches your local observer latitude within ±3.0° tolerance.",
            xpReward = 350,
            targetCount = 1,
            category = "NAVIGATION",
            lessonGuideNote = "GUIDED LESSON: Polaris lies directly above the northern rotational axis. Its altitude angle above the northern horizon equals your exact geographic latitude."
        )
    )

    /**
     * Calculates distinct calendar days in user local timezone from observation timestamps.
     */
    fun countDistinctCalendarDays(timestampsMs: List<Long>, timeZone: TimeZone = TimeZone.getDefault()): Int {
        val calendar = Calendar.getInstance(timeZone)
        val distinctDays = mutableSetOf<String>()

        for (ts in timestampsMs) {
            calendar.timeInMillis = ts
            val year = calendar.get(Calendar.YEAR)
            val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            distinctDays.add("$year-$dayOfYear")
        }

        return distinctDays.size
    }

    /**
     * Evaluates Navigator Training (Polaris altitude vs Observer latitude tolerance check).
     */
    fun evaluateNavigatorTraining(
        polarisAltitudeDeg: Double,
        observerLatitudeDeg: Double,
        headingAccuracy: Int
    ): Boolean {
        if (headingAccuracy < 2) return false // Requires stable heading accuracy (>= 2/3)
        val delta = kotlin.math.abs(polarisAltitudeDeg - observerLatitudeDeg)
        return delta <= 3.0 // Tolerance +/- 3.0 degrees
    }
}
