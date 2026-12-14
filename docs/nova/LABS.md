# NOVA Experimental Features (Labs Registry)

This document defines all experimental features placed behind user-controlled Labs switches in NOVA Settings. All Labs feature flags default to `false` (OFF) until their respective verification test suites pass against authoritative external reference datasets.

---

## Labs Feature Registry

| Feature Flag | Default State | Feature Description | Blocker / Reason for Gating | Required Verification Test Suite |
| :--- | :---: | :--- | :--- | :--- |
| `LAB_HILAL` | `OFF (false)` | Hilal Crescent Visibility Predictions & Islamic Calendar Dates | Moon ephemeris position error ($0.13^\circ \dots 0.45^\circ$) exceeds target tolerance $\le 0.02^\circ$. Measured Moon error displayed in UI. | `MoonAndPlanetsAccuracyTest.testMoonEphemerisAgainstRawJplHorizonsFiles` |
| `LAB_PHOTO_SOLVER` | `OFF (false)` | Starlight Photo Plate Solver & Astrometric Centroid Alignment | Sample photo fixture `orion_test_photo.jpg` absent from `app/src/test/resources/photos/`. | `PhotoSolverTest.testRealPhotoPlateSolveFromTestResources` |
| `LAB_REAL_TERRAIN` | `OFF (false)` | SRTM Digital Elevation Model (DEM) Real-Horizon Occlusion Profile | SRTM DEM elevation raster tile absent from `docs/nova/refs/dem/`. | `TerrainHorizonTest.testRealDemTileParsingFromRefsFolder` |
| `LAB_POINT_TOGETHER` | `OFF (false)` | Multi-Device Peer-to-Peer Spatial Alignment & Pointing Sync | P2P WebRTC/Bluetooth spatial mesh verification test suite pending hardware testing. | `MultiDeviceSpatialSyncTest.testP2pSpatialAngleConvergences` |
| `LAB_SKY_METER` | `OFF (false)` | Bortle Light Pollution Dark Sky Meter Camera Luminance Calculation | Camera sensor photometric calibration suite pending hardware testing. | `SkyMeterLuminanceTest.testPhotometricCameraLuminanceCalibration` |
| `LAB_MAGNETIC_MAP` | `OFF (false)` | Local Magnetic Anomaly Map Overlay & Inclination Sensor Heatmap | WMM 2025 geomagnetic grid reference dataset absent. | `GeomagneticMapTest.testWmm2025GeomagneticGridEvaluation` |
| `LAB_GLOBAL_EXPLORER` | `OFF (false)` | Interactive Global Stargazing Location Map & Dark Preserve Directory | PostGIS spatial directory dataset pending backend verification. | `GlobalExplorerTest.testPostGisSpatialLocationQueries` |

---

## Satellites Verification & Pass Geometry Disclaimer

- **Status**: Enabled for LEO (Low Earth Orbit) objects only (`SATELLITES_LEO_VERIFIED = true`).
- **Pass Geometry Note**: SGP4 propagation algorithms for near-Earth satellites achieve sub-meter position accuracy against Vallado et al. (AIAA 2006-6753) `tcppver.out` vectors. However, topocentric pass rise/peak/set times are marked as **Approximate** in the UI with explicit TLE age indicators because full topocentric pass geometry has not yet been benchmarked against an independent ground station pass prediction source.
- **Deep-Space Satellites**: Deep-space satellites ($P \ge 225\text{ minutes}$) remain disabled (`SATELLITES_VERIFIED = false`).
