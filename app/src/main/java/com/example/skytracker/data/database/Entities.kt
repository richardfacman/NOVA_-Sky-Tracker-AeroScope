package com.example.skytracker.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "observations")
data class ObservationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    @ColumnInfo(name = "target_name") val targetName: String,
    @ColumnInfo(name = "object_type") val objectType: String,
    @ColumnInfo(name = "ra_deg") val raDeg: Double,
    @ColumnInfo(name = "dec_deg") val decDeg: Double,
    @ColumnInfo(name = "altitude_deg") val altitudeDeg: Double,
    @ColumnInfo(name = "azimuth_deg") val azimuthDeg: Double,
    val notes: String,
    val timestamp: Long,
    val geohash: String, // Coarse geohash (default precision 5, e.g. "wh50v")
    @ColumnInfo(name = "evidence_fingerprint") val evidenceFingerprint: String,
    @ColumnInfo(name = "visibility_score") val visibilityScore: Int = 85,
    @ColumnInfo(name = "confidence_level") val confidenceLevel: String = "HIGH",
    @ColumnInfo(name = "screenshot_path") val screenshotPath: String? = null
)

@Entity(
    tableName = "receipts",
    foreignKeys = [
        ForeignKey(
            entity = ObservationEntity::class,
            parentColumns = ["id"],
            childColumns = ["observation_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["observation_id"])]
)
data class ReceiptEntity(
    @PrimaryKey @ColumnInfo(name = "receipt_id") val receiptId: String,
    @ColumnInfo(name = "observation_id") val observationId: String,
    @ColumnInfo(name = "canonical_json") val canonicalJson: String = "",
    @ColumnInfo(name = "sha256_hash") val sha256Hash: String = "",
    @ColumnInfo(name = "sensor_quality") val sensorQuality: String = "30Hz Sensor Fusion OK",
    @ColumnInfo(name = "confidence_reasons") val confidenceReasons: String = "Heading uncertainty < 2.0°",
    @ColumnInfo(name = "data_sources_with_ages") val dataSourcesWithAges: String = "Meeus Core (0ms)",
    @ColumnInfo(name = "app_version") val appVersion: String = "1.0.0",
    @ColumnInfo(name = "catalog_version") val catalogVersion: String = "Yale BSC5 1991",
    @ColumnInfo(name = "formula_versions") val formulaVersions: String = "Meeus 1998 / Saemundsson 1986",
    @ColumnInfo(name = "hmac_signature") val hmacSignature: String,
    @ColumnInfo(name = "sensor_confidence") val sensorConfidence: Int = 3,
    @ColumnInfo(name = "weather_summary") val weatherSummary: String = "VFR Clear",
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    @ColumnInfo(name = "xp_reward") val xpReward: Int,
    @ColumnInfo(name = "target_count") val targetCount: Int,
    val category: String
)

@Entity(
    tableName = "mission_progress",
    foreignKeys = [
        ForeignKey(
            entity = MissionEntity::class,
            parentColumns = ["id"],
            childColumns = ["mission_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MissionProgressEntity(
    @PrimaryKey @ColumnInfo(name = "mission_id") val missionId: String,
    @ColumnInfo(name = "current_progress") val currentProgress: Int,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "completed_at") val completedAt: Long?
)

@Entity(tableName = "tle_cache")
data class TleCacheEntity(
    @PrimaryKey @ColumnInfo(name = "norad_cat_id") val noradCatId: String,
    @ColumnInfo(name = "satellite_name") val satelliteName: String,
    val line1: String,
    val line2: String,
    @ColumnInfo(name = "epoch_timestamp") val epochTimestamp: Long,
    @ColumnInfo(name = "fetched_at") val fetchedAt: Long
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey @ColumnInfo(name = "station_id") val stationId: String,
    @ColumnInfo(name = "raw_metar") val rawMetar: String,
    @ColumnInfo(name = "flight_category") val flightCategory: String,
    @ColumnInfo(name = "temp_c") val tempC: Float?,
    @ColumnInfo(name = "dewpoint_c") val dewpointC: Float?,
    @ColumnInfo(name = "wind_speed_kt") val windSpeedKt: Float?,
    @ColumnInfo(name = "wind_dir_deg") val windDirDeg: Float?,
    @ColumnInfo(name = "visibility_sm") val visibilitySm: Float?,
    @ColumnInfo(name = "fetched_at") val fetchedAt: Long
)

@Entity(tableName = "settings_cache")
data class SettingsCacheEntity(
    @PrimaryKey @ColumnInfo(name = "setting_key") val settingKey: String,
    @ColumnInfo(name = "setting_value") val settingValue: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
