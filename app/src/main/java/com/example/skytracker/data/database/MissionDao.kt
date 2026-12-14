package com.example.skytracker.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MissionDao {

    @Query("SELECT * FROM missions")
    fun getAllMissions(): kotlinx.coroutines.flow.Flow<List<MissionEntity>>

    @Query("SELECT * FROM mission_progress")
    fun getAllMissionProgress(): kotlinx.coroutines.flow.Flow<List<MissionProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMissions(missions: List<MissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: MissionProgressEntity)

    @Query("SELECT * FROM mission_progress WHERE mission_id = :missionId")
    suspend fun getProgressForMission(missionId: String): MissionProgressEntity?
}
