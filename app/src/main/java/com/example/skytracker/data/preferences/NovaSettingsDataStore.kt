package com.example.skytracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_settings")

data class NovaUserSettings(
    val userMode: String = "BEGINNER",
    val language: String = "en",
    val shareTelemetry: Boolean = false,    // DEFAULTS TO OFF
    val shareGeohash: Boolean = false,      // DEFAULTS TO OFF
    val enableGlobalExplorer: Boolean = false, // DEFAULTS TO OFF
    val notifMasterSwitch: Boolean = true,
    val quietHoursEnabled: Boolean = true,
    val quietHoursStartHour: Int = 0,
    val quietHoursEndHour: Int = 6,

    // LABS FLAGS (ALL DEFAULT TO FALSE / OFF)
    val labHilal: Boolean = false,
    val labPhotoSolver: Boolean = false,
    val labRealTerrain: Boolean = false,
    val labPointTogether: Boolean = false,
    val labSkyMeter: Boolean = false,
    val labMagneticMap: Boolean = false,
    val labGlobalExplorer: Boolean = false
)

class NovaSettingsDataStore(private val context: Context) {

    companion object {
        val KEY_USER_MODE = stringPreferencesKey("user_mode")
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_SHARE_TELEMETRY = booleanPreferencesKey("share_telemetry")
        val KEY_SHARE_GEOHASH = booleanPreferencesKey("share_geohash")
        val KEY_ENABLE_GLOBAL_EXPLORER = booleanPreferencesKey("enable_global_explorer")
        val KEY_NOTIF_MASTER_SWITCH = booleanPreferencesKey("notif_master_switch")
        val KEY_QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val KEY_QUIET_HOURS_START = intPreferencesKey("quiet_hours_start")
        val KEY_QUIET_HOURS_END = intPreferencesKey("quiet_hours_end")

        // LABS KEYS
        val KEY_LAB_HILAL = booleanPreferencesKey("lab_hilal")
        val KEY_LAB_PHOTO_SOLVER = booleanPreferencesKey("lab_photo_solver")
        val KEY_LAB_REAL_TERRAIN = booleanPreferencesKey("lab_real_terrain")
        val KEY_LAB_POINT_TOGETHER = booleanPreferencesKey("lab_point_together")
        val KEY_LAB_SKY_METER = booleanPreferencesKey("lab_sky_meter")
        val KEY_LAB_MAGNETIC_MAP = booleanPreferencesKey("lab_magnetic_map")
        val KEY_LAB_GLOBAL_EXPLORER = booleanPreferencesKey("lab_global_explorer")
    }

    val settingsFlow: Flow<NovaUserSettings> = context.dataStore.data.map { prefs ->
        NovaUserSettings(
            userMode = prefs[KEY_USER_MODE] ?: "BEGINNER",
            language = prefs[KEY_LANGUAGE] ?: "en",
            shareTelemetry = prefs[KEY_SHARE_TELEMETRY] ?: false,
            shareGeohash = prefs[KEY_SHARE_GEOHASH] ?: false,
            enableGlobalExplorer = prefs[KEY_ENABLE_GLOBAL_EXPLORER] ?: false,
            notifMasterSwitch = prefs[KEY_NOTIF_MASTER_SWITCH] ?: true,
            quietHoursEnabled = prefs[KEY_QUIET_HOURS_ENABLED] ?: true,
            quietHoursStartHour = prefs[KEY_QUIET_HOURS_START] ?: 0,
            quietHoursEndHour = prefs[KEY_QUIET_HOURS_END] ?: 6,

            labHilal = prefs[KEY_LAB_HILAL] ?: false,
            labPhotoSolver = prefs[KEY_LAB_PHOTO_SOLVER] ?: false,
            labRealTerrain = prefs[KEY_LAB_REAL_TERRAIN] ?: false,
            labPointTogether = prefs[KEY_LAB_POINT_TOGETHER] ?: false,
            labSkyMeter = prefs[KEY_LAB_SKY_METER] ?: false,
            labMagneticMap = prefs[KEY_LAB_MAGNETIC_MAP] ?: false,
            labGlobalExplorer = prefs[KEY_LAB_GLOBAL_EXPLORER] ?: false
        )
    }

    suspend fun updateUserMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[KEY_USER_MODE] = mode }
    }

    suspend fun updateLanguage(lang: String) {
        context.dataStore.edit { prefs -> prefs[KEY_LANGUAGE] = lang }
    }

    suspend fun updateShareTelemetry(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_SHARE_TELEMETRY] = enabled }
    }

    suspend fun updateShareGeohash(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_SHARE_GEOHASH] = enabled }
    }

    suspend fun updateEnableGlobalExplorer(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_ENABLE_GLOBAL_EXPLORER] = enabled }
    }

    suspend fun updateNotifMasterSwitch(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_NOTIF_MASTER_SWITCH] = enabled }
    }

    suspend fun updateQuietHoursEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_QUIET_HOURS_ENABLED] = enabled }
    }

    suspend fun updateQuietHoursStartHour(hour: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_QUIET_HOURS_START] = hour }
    }

    suspend fun updateQuietHoursEndHour(hour: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_QUIET_HOURS_END] = hour }
    }

    suspend fun updateLabFlag(key: Preferences.Key<Boolean>, enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[key] = enabled }
    }
}
