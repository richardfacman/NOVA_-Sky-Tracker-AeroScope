package com.example.skytracker

/**
 * NOVA Sky Missions — Scientific Gamification & Progression System.
 * Manages observation missions, XP rewards, levels, badges, and observation streaks.
 */
object SkyMissionsManager {

    val INITIAL_MISSIONS = listOf(
        SkyMission(
            id = "MISSION_FIRST_STAR",
            title = "First Light",
            description = "Identify your first bright star using AI Sky Lens.",
            xpReward = 100,
            isCompleted = false,
            targetCount = 1,
            currentProgress = 0
        ),
        SkyMission(
            id = "MISSION_NIGHT_HUNTER",
            title = "Night Hunter",
            description = "Observe Sirius, Betelgeuse, and Rigel in a single session.",
            xpReward = 250,
            isCompleted = false,
            targetCount = 3,
            currentProgress = 0
        ),
        SkyMission(
            id = "MISSION_SATELLITE_HUNTER",
            title = "Orbital Tracker",
            description = "Track an ISS or orbital satellite pass across your zenith.",
            xpReward = 300,
            isCompleted = false,
            targetCount = 1,
            currentProgress = 0
        ),
        SkyMission(
            id = "MISSION_MOON_HUNTER",
            title = "Lunar Observer",
            description = "Log 3 consecutive days of Moon observation.",
            xpReward = 200,
            isCompleted = false,
            targetCount = 3,
            currentProgress = 1
        ),
        SkyMission(
            id = "MISSION_NAVIGATOR",
            title = "True North Navigator",
            description = "Calibrate compass and lock target within 1.5° heading accuracy.",
            xpReward = 400,
            isCompleted = false,
            targetCount = 1,
            currentProgress = 0
        )
    )

    fun calculateLevelTitle(level: Int): String = when {
        level <= 1 -> "Stargazer"
        level == 2 -> "Sky Explorer"
        level == 3 -> "Night Navigator"
        level == 4 -> "Orbital Specialist"
        else -> "Master Astrometrician"
    }

    fun getXpForNextLevel(currentLevel: Int): Int = currentLevel * 500

    fun checkMissionCompletion(
        missions: List<SkyMission>,
        targetId: String,
        isLocked: Boolean
    ): Pair<List<SkyMission>, Int> {
        var xpEarned = 0
        val updated = missions.map { mission ->
            if (mission.isCompleted) return@map mission

            var newProgress = mission.currentProgress
            var completed = false

            when (mission.id) {
                "MISSION_FIRST_STAR" -> {
                    if (isLocked) {
                        newProgress = 1
                        completed = true
                    }
                }
                "MISSION_NIGHT_HUNTER" -> {
                    if (isLocked && (targetId == "SIRIUS" || targetId == "BETELGEUSE" || targetId == "RIGEL")) {
                        newProgress = (newProgress + 1).coerceAtMost(3)
                        if (newProgress >= 3) completed = true
                    }
                }
                "MISSION_SATELLITE_HUNTER" -> {
                    if (isLocked && targetId == "ISS") {
                        newProgress = 1
                        completed = true
                    }
                }
                "MISSION_NAVIGATOR" -> {
                    if (isLocked) {
                        newProgress = 1
                        completed = true
                    }
                }
            }

            if (completed && !mission.isCompleted) {
                xpEarned += mission.xpReward
            }

            mission.copy(currentProgress = newProgress, isCompleted = completed)
        }

        return Pair(updated, xpEarned)
    }
}
