package com.example.skytracker.astronomy.demo

/**
 * Global Labs Feature Flags. All default to false (OFF) until verified against external reference datasets.
 */
object LabsFeatureFlags {
    @Volatile var LAB_HILAL: Boolean = false
    @Volatile var LAB_PHOTO_SOLVER: Boolean = false
    @Volatile var LAB_REAL_TERRAIN: Boolean = false
    @Volatile var LAB_POINT_TOGETHER: Boolean = false
    @Volatile var LAB_SKY_METER: Boolean = false
    @Volatile var LAB_MAGNETIC_MAP: Boolean = false
    @Volatile var LAB_GLOBAL_EXPLORER: Boolean = false

    const val MEASURED_MOON_ERROR_DEG: Double = 0.45

    fun allFlagsDefaultFalse(): Boolean {
        return !LAB_HILAL && !LAB_PHOTO_SOLVER && !LAB_REAL_TERRAIN &&
                !LAB_POINT_TOGETHER && !LAB_SKY_METER && !LAB_MAGNETIC_MAP &&
                !LAB_GLOBAL_EXPLORER
    }
}
