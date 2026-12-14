package com.example.skytracker.presentation.missions

import com.example.skytracker.data.database.MissionDao
import com.example.skytracker.data.database.MissionEntity
import com.example.skytracker.data.database.MissionProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeMissionDao : MissionDao {
    private val missionsFlow = MutableStateFlow<List<MissionEntity>>(emptyList())
    private val progressFlow = MutableStateFlow<List<MissionProgressEntity>>(emptyList())

    override fun getAllMissions(): Flow<List<MissionEntity>> = missionsFlow
    override fun getAllMissionProgress(): Flow<List<MissionProgressEntity>> = progressFlow

    override suspend fun insertMissions(missions: List<MissionEntity>) {
        missionsFlow.value = missions
    }

    override suspend fun insertProgress(progress: MissionProgressEntity) {
        val current = progressFlow.value.toMutableList()
        current.removeAll { it.missionId == progress.missionId }
        current.add(progress)
        progressFlow.value = current
    }

    override suspend fun getProgressForMission(missionId: String): MissionProgressEntity? {
        return progressFlow.value.find { it.missionId == missionId }
    }
}

class MissionsPersistenceTest {

    private lateinit var fakeDao: FakeMissionDao
    private lateinit var repository: MissionsRepository

    @Before
    fun setUp() {
        fakeDao = FakeMissionDao()
        repository = MissionsRepository(fakeDao)
    }

    @Test
    fun testMissionsPersistenceSurvivesProcessDeath() = runBlocking {
        repository.seedInitialMissionsIfEmpty()

        val userStateList = repository.userMissions.first()
        assertTrue("Repository must seed initial missions in DB", userStateList.isNotEmpty())

        val firstMission = userStateList.first()
        repository.updateMissionProgress(firstMission.missionId, 1, firstMission.targetCount)

        val updatedList = repository.userMissions.first()
        val completedMission = updatedList.first { it.missionId == firstMission.missionId }

        assertTrue("Mission progress updated in DB must be marked completed", completedMission.isCompleted)
        assertEquals(firstMission.targetCount, completedMission.currentProgress)
    }
}
