# NOVA Test Strategy & Verification Plan

NOVA employs a multi-tiered test suite guaranteeing mathematical precision, UI state resilience, and hardware edge-case safety.

---

## 1. Test Matrix Across Modules

| Module Name | Test Type | Test Framework / Tooling | Target Test Coverage | Core Testing Focus |
| :--- | :---: | :--- | :---: | :--- |
| **`:astronomy`** | **JVM Unit** | Vitest / JUnit 5 + Truth | **$>95\%$** | Meeus Alt/Az math, Julian Date, J2000 precession, refraction, Hilal crescent sighting, SGP4 orbital propagation. |
| **`:sensor`** | **JVM Unit** | JUnit 5 + Robolectric / Mockito | **$>85\%$** | LPF smoothing math, matrix rotation remapping (`remapCoordinateSystem`), sensor confidence scoring, compass accuracy. |
| **`:domain`** | **JVM Unit** | JUnit 5 + Kotlin Coroutines Test | **$>90\%$** | Business logic use cases, observation receipt HMAC signing, data envelope freshness checks. |
| **`:data`** | **Integration** | AndroidJUnitRunner + In-Memory Room | **$>85\%$** | Room DAO CRUD operations, database migrations, DataStore preference transactions. |
| **`:presentation`**| **Compose UI** | Compose Test Rule (`createComposeRule`) | **$>80\%$** | Screen state rendering, loading/error/empty views, accessibility labels, dark/red night mode themes. |
| **`:network`** | **Integration** | MockWebServer + Ktor | **$>85\%$** | HTTP status code handling (401, 403, 429, 503), retry backoff, JSON envelope parsing. |
| **`aeroscope-ai`** | **Unit & E2E** | Vitest + Playwright | **$>80\%$** | API route handlers, Drizzle ORM queries, Auth.js authentication, E2E browser user flows. |

---

## 2. Authoritative Astronomical Reference Sources

In accordance with Rule 10, unit tests in `:astronomy` MUST NOT validate calculations against code under test. All expected values must be sourced from established, authoritative astronomical catalogs:

1. **NASA JPL HORIZONS System**: Authoritative source for planet, Sun, and Moon ephemerides, Right Ascension, Declination, and apparent Topocentric Alt/Az vectors across specific epoch timestamps.
2. **United States Naval Observatory (USNO)**: *Astronomical Almanac* reference tables and USNO Circular 179 for Julian Date, GMST/LST, atmospheric refraction, and IAU 2000 precession/nutation constants.
3. **Space-Track.org / CelesTrak**: Published NORAD TLE orbital element sets and SGP4 validation vectors for satellite pass verification (ISS, Tiangong).
4. **Meeus Astronomical Algorithms (2nd Edition)**: Standard reference textbook formulas for astronomical calculations.

---

## 3. Mandatory Hardware & Environmental Edge-Case Checklist

Every feature module must pass verification against the following 10 critical edge cases:

1. **GPS Signal Loss / Telemetry Drop**:
   - Device loses GPS lock (`GpsStatus.LOST`). System must fallback gracefully to last known cached location, display `LOCATION STALE` banner, and drop confidence score without crashing.
2. **Severe Magnetic Interference**:
   - Magnetometer accuracy drops to `0` or encounters structural metal flip. System must display `COMPASS UNCALIBRATED (FIGURE-8)` banner and refuse to draw high-confidence AR markers.
3. **Rapid Device Orientation & Screen Rotation**:
   - Device rotates between Portrait and Landscape or flips upside down. CameraX AR overlay and 2D Radar canvas must re-align instantly via `remapCoordinateSystem` without orientation lock errors or canvas stretching.
4. **Poles ($\text{Latitude} = \pm 90^\circ$)**:
   - Observer is located at North or South pole where $\cos(\phi) = 0$. Altitude/Azimuth transformation math must evaluate stably without division-by-zero or `NaN` errors.
5. **Equator ($\text{Latitude} = 0^\circ$)**:
   - Observer is located at $0^\circ$ latitude. Zenith culminates directly on celestial equator without coordinate wrapping glitches.
6. **Zenith Culmination ($\text{Altitude} = 90^\circ$)**:
   - Target object is positioned straight up at zenith ($\text{alt} = 90^\circ$). Azimuth singularity must be handled without marker flickering or infinite loop math.
7. **Day / Night Transition**:
   - Time crosses solar sunrise/sunset threshold. UI transitions smoothly between Day Theme, Twilight Theme, Night Theme, and Ultra-Dim Red Guardian Theme.
8. **Date & Time Zone Transitions / DST Shift**:
   - System clock changes timezone or crosses Daylight Saving Time (DST) threshold. Julian Date calculation uses UTC epoch timestamp (`System.currentTimeMillis()`) and remains 100% immune to local timezone clock changes.
9. **Complete Network Disconnection (Airplane Mode)**:
   - Device disconnects from cellular/Wi-Fi network. App switches smoothly to local Room DB caches and offline `:astronomy` calculation engine without throwing unhandled network exceptions.
10. **Stale Data Telemetry Expiry**:
    - Telemetry data age exceeds stale threshold ($>60\text{s}$). Data envelope flags `isStale = true` and UI renders warning badge.
