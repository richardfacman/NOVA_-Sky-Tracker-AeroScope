package com.example.skytracker.presentation.missions

import com.example.skytracker.data.database.MissionDao
import com.example.skytracker.data.database.MissionEntity
import com.example.skytracker.data.database.MissionProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class UserMissionState(
    val missionId: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val targetCount: Int,
    val currentProgress: Int,
    val isCompleted: Boolean
)

class MissionsRepository(private val missionDao: MissionDao) {

    val userMissions: Flow<List<UserMissionState>> = combine(
        missionDao.getAllMissions(),
        missionDao.getAllMissionProgress()
    ) { missions, progressList ->
        val progressMap = progressList.associateBy { it.missionId }
        missions.map { m ->
            val p = progressMap[m.id]
            UserMissionState(
                missionId = m.id,
                title = m.title,
                description = m.description,
                xpReward = m.xpReward,
                targetCount = m.targetCount,
                currentProgress = p?.currentProgress ?: 0,
                isCompleted = p?.isCompleted ?: false
            )
        }
    }

    suspend fun updateMissionProgress(missionId: String, progress: Int, targetCount: Int) {
        val isCompleted = progress >= targetCount
        val entity = MissionProgressEntity(
            missionId = missionId,
            currentProgress = Math.min(progress, targetCount),
            isCompleted = isCompleted,
            completedAt = if (isCompleted) System.currentTimeMillis() else null
        )
        missionDao.insertProgress(entity)
    }

    suspend fun seedInitialMissionsIfEmpty() {
        val defaultMissions = listOf(
            MissionEntity("m1", "First Light", "Observe your first celestial object with Sky Lens", 100, 1, "BEGINNER"),
            MissionEntity("m2", "Constellation Surveyor", "Identify 5 major constellations in one night", 250, 5, "EXPLORER"),
            MissionEntity("m3", "Night Hunter", "Maintain a 3-second stable lock on a celestial target", 150, 1, "EXPLORER"),
            MissionEntity("m4", "Satellite Hunter", "Track a passing artificial satellite using SGP4", 300, 1, "RESEARCHER"),
            MissionEntity("m5", "Lunar Cycle Tracker", "Observe 4 distinct lunar phases across a synodic month", 400, 4, "EXPLORER"),
            MissionEntity("m6", "Navigator Training", "Complete compass calibration and verify Polaris alignment", 200, 1, "BEGINNER")
        )
        missionDao.insertMissions(defaultMissions)
    }
}
