# NOVA Data Model & Entity Specifications

## 1. Provenance & Evidence Wrapper Models

Every value consumed or rendered in NOVA must carry explicit data provenance metadata. No raw primitives may be rendered in the UI without a `DataEnvelope`.

```kotlin
/**
 * Data provenance classification enum.
 */
enum class DataSource {
    LIVE,       // Verified real-time external stream (OpenSky, NOAA, AirNav)
    CACHED,     // Local DB cached value with explicit sourceTimestamp
    SIMULATED,  // Test fixture or illustrative mock data (visibly labelled in UI)
    COMPUTED    // Deterministically calculated offline (Meeus, SGP4)
}

/**
 * Universal telemetry wrapper enforcing data provenance and freshness tracking.
 */
data class DataEnvelope<T>(
    val value: T,
    val source: DataSource,
    val sourceTimestamp: Long,      // Epoch ms when original data was sampled
    val fetchedAt: Long = System.currentTimeMillis(), // Epoch ms when received locally
    val staleThresholdMs: Long = 60000L // Timeout threshold for stale warning
) {
    val isStale: Boolean get() = (System.currentTimeMillis() - sourceTimestamp) > staleThresholdMs
}

/**
 * Cryptographic evidence wrapper attached to observation receipts.
 */
data class Evidence(
    val observerGeohash: String,    // Coarse Geohash (Precision 5 ~5km)
    val trueHeadingDeg: Float,
    val pitchDeg: Float,
    val sensorConfidenceScore: Int,
    val skyFingerprint: String,     // HMAC-SHA256 hex signature
    val timestamp: Long
)
```

---

## 2. Room Database Entities (`nova_database.db`)

```sql
-- Room Entity 1: Observations Entity
CREATE TABLE observations (
    id TEXT PRIMARY KEY NOT NULL,
    target_id TEXT NOT NULL,
    target_name TEXT NOT NULL,
    object_type TEXT NOT NULL,
    ra_deg REAL NOT NULL,
    dec_deg REAL NOT NULL,
    altitude_deg REAL NOT NULL,
    azimuth_deg REAL NOT NULL,
    notes TEXT NOT NULL,
    timestamp INTEGER NOT NULL,
    geohash TEXT NOT NULL,
    evidence_fingerprint TEXT NOT NULL
);

-- Room Entity 2: Receipts Entity
CREATE TABLE receipts (
    receipt_id TEXT PRIMARY KEY NOT NULL,
    observation_id TEXT NOT NULL REFERENCES observations(id) ON DELETE CASCADE,
    hmac_signature TEXT NOT NULL,
    sensor_confidence INTEGER NOT NULL,
    weather_summary TEXT NOT NULL,
    created_at INTEGER NOT NULL
);

-- Room Entity 3: Missions Entity
CREATE TABLE missions (
    id TEXT PRIMARY KEY NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    xp_reward INTEGER NOT NULL,
    target_count INTEGER NOT NULL,
    category TEXT NOT NULL
);

-- Room Entity 4: Mission Progress Entity
CREATE TABLE mission_progress (
    mission_id TEXT PRIMARY KEY NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
    current_progress INTEGER NOT NULL,
    is_completed INTEGER NOT NULL DEFAULT 0,
    completed_at INTEGER
);

-- Room Entity 5: TLE Cache Entity
CREATE TABLE tle_cache (
    norad_cat_id TEXT PRIMARY KEY NOT NULL,
    satellite_name TEXT NOT NULL,
    line1 TEXT NOT NULL,
    line2 TEXT NOT NULL,
    epoch_timestamp INTEGER NOT NULL,
    fetched_at INTEGER NOT NULL
);

-- Room Entity 6: Weather Cache Entity
CREATE TABLE weather_cache (
    station_id TEXT PRIMARY KEY NOT NULL,
    raw_metar TEXT NOT NULL,
    flight_category TEXT NOT NULL,
    temp_c REAL,
    dewpoint_c REAL,
    wind_speed_kt REAL,
    wind_dir_deg REAL,
    visibility_sm REAL,
    fetched_at INTEGER NOT NULL
);

-- Room Entity 7: Settings Cache Entity
CREATE TABLE settings_cache (
    setting_key TEXT PRIMARY KEY NOT NULL,
    setting_value TEXT NOT NULL,
    updated_at INTEGER NOT NULL
);
```

---

## 3. Jetpack DataStore Keys (`nova_preferences.pb`)

`ASSUMPTION`: Jetpack Preferences DataStore is used for lightweight key-value settings.

| Key | Type | Default Value | Description |
| :--- | :--- | :--- | :--- |
| `KEY_ALTITUDE_UNIT` | `string` | `"ft"` | Altitude unit (`"ft"` or `"m"`) |
| `KEY_SPEED_UNIT` | `string` | `"kt"` | Speed unit (`"kt"` or `"kmh"`) |
| `KEY_THEME_MODE` | `string` | `"DARK"` | Theme mode (`"DARK"`, `"LIGHT"`, `"RED_GUARDIAN"`) |
| `KEY_CATALOG_MAG_LIMIT` | `float` | `6.0f` | Naked-eye star catalog magnitude cutoff |
| `KEY_GEOHASH_PRECISION` | `int` | `5` | Geohash precision level (4=~20km, 5=~5km, 6=~1.2km) |
| `KEY_OPT_IN_SHARING` | `boolean` | `false` | Opt-in flag for global sky telemetry sharing |
| `KEY_DECLINATION_OVERRIDE`| `float` | `0.0f` | Manual magnetic declination override |
| `KEY_USER_XP` | `int` | `0` | Cumulative gamification XP points |
| `KEY_USER_LEVEL` | `int` | `1` | Cumulative user level |

---

## 4. Database Migration Policy

1. **Schema Versioning**: Room Database version starts at `version = 1`.
2. **Explicit Migration Scripts**: Fallback to destructive migration (`fallbackToDestructiveMigration()`) is **strictly forbidden** in production builds. Every schema update must supply an explicit `Migration(startVersion, endVersion)` script.
3. **Migration Unit Tests**: Every Room migration must be verified using Room's `MigrationTestHelper` verifying schema integrity before and after migration.
