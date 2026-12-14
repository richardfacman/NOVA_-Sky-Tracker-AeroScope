package com.example.skytracker.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ObservationEntity::class,
        ReceiptEntity::class,
        MissionEntity::class,
        MissionProgressEntity::class,
        TleCacheEntity::class,
        WeatherCacheEntity::class,
        SettingsCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NovaDatabase : RoomDatabase() {
    abstract fun observationDao(): ObservationDao
    abstract fun missionDao(): MissionDao
}
