# NOVA Master Implementation Plan & Work Packages

This master plan breaks down the development of NOVA into modular work packages corresponding to execution Prompts 7 through 30.

---

## Work Packages Overview

### Work Package 7: Architecture & Decision Finalization
- **Scope**: Finalize database schemas, API envelopes, PostGIS vs. Geohash decision, and pure-Kotlin `:astronomy` module boundary.
- **Dependencies**: Prompts 1–6 (Completed).
- **Definition of Done**: Schema specification documents finalized in `docs/nova/`.

### Work Package 8: App Foundation & Build Setup
- **Scope**: Create pure-Kotlin `:astronomy` library module, set up Jetpack Compose, remove unused manifest permissions, set `allowBackup="false"`, and configure strings/themes.
- **Dependencies**: Package 7.
- **Definition of Done**: `./gradlew :app:assembleDebug` succeeds with Compose runtime enabled.

### Work Package 9: Sensor Confidence & Data Integrity Engine
- **Scope**: Implement Low-Pass Filter, Gyroscope + Accelerometer + Magnetometer fusion, `remapCoordinateSystem` for upright camera orientation, and fix `timestamp` freshness calculation.
- **Dependencies**: Package 8.
- **Definition of Done**: Sensor fusion unit tests pass; orientation outputs stable pitch, roll, and true heading without gimbal lock at zenith.

### Work Package 10: Offline Astronomy Core
- **Scope**: Implement Meeus astronomical algorithms in `:astronomy` module for RA/Dec to Alt/Az conversion, J2000 precession, refraction, Delta T, fixed `MoonEngine` epoch ($2451545.0$), and fixed `calculateAngularDistance` clamping.
- **Dependencies**: Package 9.
- **Definition of Done**: Unit tests pass against USNO / Astronomical Almanac reference coordinates.

### Work Package 11: Core Home Screen
- **Scope**: Build Jetpack Compose Home Screen displaying real-time celestial overview, moon card, zenith star count, fixed `homeSummary` bindings, and `DataSourceBadge`.
- **Dependencies**: Packages 8, 10.
- **Definition of Done**: Home screen renders reactively without UI thread lag; all string text externalized in `strings.xml`.

### Work Package 12: Sky Lens & 2D Radar Canvas
- **Scope**: Build native CameraX AR Sky Lens overlay and custom Compose 2D Radar Canvas using stereographic projection and target guiding arrows.
- **Dependencies**: Packages 10, 11.
- **Definition of Done**: Smooth 60 FPS CameraX AR overlay and 2D stereographic radar canvas rendering star catalog targets.

### Work Package 13: Tonight's Sky, Visibility Score & Light Pollution
- **Scope**: Implement deterministic sky visibility scoring engine, Bortle scale light pollution calculator, and weather REST client.
- **Dependencies**: Package 10.
- **Definition of Done**: Visibility score computed accurately from live/cached weather data with fallback support.

### Work Package 14: Sky Memory & Observation Receipts
- **Scope**: Set up Room Database for logging sky observations, notes, and digital observation receipt generation.
- **Dependencies**: Packages 10, 11.
- **Definition of Done**: Observations persist across app restarts; receipt cards render with verified telemetry metadata.

### Work Package 15: Evidence Trail & Cryptographic Fingerprints
- **Scope**: Implement HMAC-SHA256 cryptographic signing for observation receipts, generating tamper-evident Sky Fingerprints.
- **Dependencies**: Package 14.
- **Definition of Done**: Receipts carry verifiable cryptographic signatures; tampering invalidates verification.

### Work Package 16: Real-Horizon Sky & Terrain Occlusion
- **Scope**: Integrate SRTM / DEM elevation profile lookups to compute physical terrain horizon obstruction.
- **Dependencies**: Package 10.
- **Definition of Done**: Targets below the local terrain elevation profile are accurately flagged as `BLOCKED BY TERRAIN`.

### Work Package 17: Hilal Sighting, Cultural Sky & Bengali Localization
- **Scope**: Implement Yallop / Odeh lunar crescent visibility algorithm, cultural constellation lore, and complete Bengali string localizations (`values-bn/strings.xml`).
- **Dependencies**: Package 10.
- **Definition of Done**: Hilal visibility prediction tests pass; full app UI toggles cleanly to Bengali language.

### Work Package 18: Overhead Aircraft, Satellites, Hunter Mode & Transits
- **Scope**: Integrate SGP4 satellite propagation engine, NORAD TLE parser, OpenSky REST client for aircraft vectors, and solar/lunar transit predictor.
- **Dependencies**: Packages 10, 13.
- **Definition of Done**: SGP4 predicts ISS passes within $0.1^\circ$ accuracy against NORAD data; transits calculated deterministically.

### Work Package 19: Mystery Sky Probabilistic Classifier
- **Scope**: Implement probabilistic object classification matrix evaluating angular velocity, flashing patterns, and flight trajectories.
- **Dependencies**: Packages 9, 18.
- **Definition of Done**: Classification engine returns dynamic probability breakdown based on sensor telemetry.

### Work Package 20: NOVA AI Tool Architecture & Function Dispatch
- **Scope**: Build Kotlin AI Tool Agent layer executing deterministic tools (`get_flight_detail`, `search_catalog`, `get_metar`) before LLM text generation.
- **Dependencies**: Packages 10, 18.
- **Definition of Done**: AI Copilot answers strictly using tool output JSON without hallucinated telemetry values.

### Work Package 21: Backend Modules & REST Services
- **Scope**: Implement `aeroscope-ai` Next.js backend services, database migrations, Upstash Redis caching, and alert webhook dispatchers.
- **Dependencies**: Package 7.
- **Definition of Done**: `npm run typecheck`, `npm run lint`, and `npm test` pass cleanly.

### Work Package 22: Unity or Native CameraX Sky Twin Renderer
- **Scope**: Implement 3D Sky Twin scene renderer with smooth camera orientation tracking and starlight particle fields.
- **Dependencies**: Packages 10, 12.
- **Definition of Done**: 3D Sky Twin scene renders at 60 FPS without frame drops.

### Work Package 23: Eyes-Free Audio & Dark-Adaptation Guardian
- **Scope**: Build Text-To-Speech (TTS) tactical audio guidance HUD and ultra-dim red night vision mode with camera gain adjustment.
- **Dependencies**: Packages 9, 12.
- **Definition of Done**: TTS announces target bearings hands-free; ultra-dim red mode preserves night adaptation.

### Work Package 24: Sky Photo Solver & Offline Starlight Astrometry
- **Scope**: Build camera photo solver extracting star centroid vectors and matching quad constellations against local catalog.
- **Dependencies**: Package 10.
- **Definition of Done**: Solves star field photos offline and identifies primary constellation targets.

### Work Package 25: Point Together & Multi-Device Spatial Alignment
- **Scope**: Implement local P2P / WebSocket spatial alignment protocol for multi-device target sharing.
- **Dependencies**: Packages 9, 15.
- **Definition of Done**: Two devices point to the identical celestial vector within $1.5^\circ$ error.

### Work Package 26: Sky Meter, Magnetic Map & Global Sky Explorer
- **Scope**: Implement magnetometer sensor calibration UI, local magnetic anomaly map, and interactive Global Explorer web canvas.
- **Dependencies**: Packages 9, 21.
- **Definition of Done**: Visual figure-8 calibration guide assists user calibration; anomaly map displays local magnetic deviations.

### Work Package 27: Gamified Missions, Sky Twin & Counterfactual Simulation
- **Scope**: Fix mission completion logic, track unique target observation sets, persist XP to Room DB, and build counterfactual time-slider simulation.
- **Dependencies**: Packages 10, 14.
- **Definition of Done**: Missions progress correctly and persist across restarts; time slider simulates sky past/future accurately.

### Work Package 28: Research Studio, Demo Harness & Push Notifications
- **Scope**: Build PDF report generator in `aeroscope-ai`, research project query builder, demo telemetry harness, and push notifications.
- **Dependencies**: Packages 21, 27.
- **Definition of Done**: PDF reports generate cleanly; push notifications dispatch on alert triggers.

### Work Package 29: Security Hardening, Privacy Controls & Full Test Suites
- **Scope**: Enforce security headers, secret isolation, coarse geohash privacy, "Delete My Data" flow, and comprehensive unit/integration test coverage.
- **Dependencies**: All preceding packages.
- **Definition of Done**: Android `./gradlew test` and web `npm test` pass with $>80\%$ test coverage.

### Work Package 30: Device Testing, Performance Profiling & Release Prep
- **Scope**: Profile memory/battery usage, perform device testing on physical hardware, configure release build options, and finalize documentation.
- **Dependencies**: All preceding packages.
- **Definition of Done**: `./gradlew :app:assembleDebug` passes; zero memory leaks or unhandled exceptions.
