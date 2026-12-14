# NOVA Architecture Specification

## 1. Module Hierarchy & Package Structure

NOVA is structured into clean, decoupled Gradle modules to isolate domain logic, UI frameworks, hardware sensors, and data layers.

```
                  ┌─────────────────────────────────────────────────┐
                  │                 :app (Compose UI)               │
                  └────────┬──────────────────────────────┬─────────┘
                           │                              │
                  ┌────────▼────────┐           ┌─────────▼────────┐
                  │  :presentation  │           │        :ar       │
                  └────────┬────────┘           └─────────┬────────┘
                           │                              │
                  ┌────────▼──────────────────────────────▼────────┐
                  │                   :domain                      │
                  └────────┬──────────────┬───────────────┬────────┘
                           │              │               │
                  ┌────────▼───────┐ ┌────▼─────────┐ ┌───▼────────┐
                  │   :astronomy   │ │   :sensor    │ │   :data    │
                  └────────────────/ └──────────────┘ └───┬───┬────┘
                                                          │   │
                                                    ┌─────▼─┐ │ ┌─────────▼┐
                                                    │ :priv │ │ │ :network  │
                                                    └───────┘ │ └──────────┘
                                                              │ ┌──────────┐
                                                              └─►   :ai    │
                                                                └──────────┘
```

### Module Responsibilities & Package Paths
- **`:app`**: Application entry point, Hilt initialization, Navigation host, and main Activity.
  - Package: `com.example.skytracker.app`
- **`:presentation`**: Jetpack Compose screens, design system, UI components, and ViewModel state handlers.
  - Package: `com.example.skytracker.presentation`
- **`:ar`**: Native CameraX AR overlay and optional Unity 3D Sky Twin scene host.
  - Package: `com.example.skytracker.ar`
- **`:domain`**: Pure Kotlin use cases, repository interfaces, domain models, and business logic.
  - Package: `com.example.skytracker.domain`
- **`:astronomy`**: Pure Kotlin library for Meeus algorithms, J2000 precession, refraction, Moon phase, SGP4 orbital propagation, and Hilal sighting. Zero Android dependencies.
  - Package: `com.example.skytracker.astronomy`
- **`:sensor`**: Android hardware sensor listeners (gyroscope, accelerometer, magnetometer), Low-Pass Filtering (LPF), rotation matrix remapping (`remapCoordinateSystem`), and confidence scoring.
  - Package: `com.example.skytracker.sensor`
- **`:data`**: Local-first Room DB, DataStore preferences, repository implementations, and cache strategies.
  - Package: `com.example.skytracker.data`
- **`:privacy`**: Geohash conversion, coarse coordinate reduction, cryptographic HMAC-SHA256 signing, and data deletion handlers.
  - Package: `com.example.skytracker.privacy`
- **`:network`**: Retrofit / Ktor HTTP REST clients, OpenSky client, NOAA METAR client, and backend API handlers.
  - Package: `com.example.skytracker.network`
- **`:ai`**: Kotlin Tool Agent dispatch framework, Anthropic REST client, and prompt sanitizer.
  - Package: `com.example.skytracker.ai`

---

## 2. Layering Rules & Dependency Injection (DI)

### Layering Constraints
1. **Unidirectional Dependency**: UI (`:presentation`, `:ar`) -> `:domain` -> `:astronomy`, `:sensor`, `:data`. Lower modules (`:astronomy`, `:domain`) MUST NOT import UI or Android Framework packages.
2. **Domain Isolation**: `:domain` contains zero Android dependencies (`import android.*` is strictly forbidden in `:domain` and `:astronomy`).
3. **Data Encapsulation**: `:data` exposes data exclusively via Kotlin `Flow` repository interfaces defined in `:domain`.

### Dependency Injection Approach
- **Approach**: Lightweight Manual Constructor Injection for pure Kotlin modules (`:astronomy`, `:domain`); Hilt (Hilt/Dagger 2.50+) for Android framework components (`@HiltViewModel`, Room DB, SensorManager, CameraX).
- **Rationale** `ASSUMPTION`: Hilt provides compile-time safety and Jetpack Compose `@HiltViewModel` integration, while pure Kotlin modules use constructor injection to allow fast JVM unit testing without Hilt annotation processor overhead.

---

## 3. State Management Policy

- **No Giant State Classes**: The monolithic `SkyState` (48 fields) is completely eliminated.
- **Granular Screen-Specific StateFlows**: Every screen owns a lightweight, dedicated state class exposed via Kotlin `StateFlow`.
  - Example: `HomeState`, `RadarState`, `SkyLensState`, `TonightState`, `MemoryState`, `CopilotState`.
- **Immutable State Emissions**: ViewModels emit immutable data classes via `StateFlow<T>`. UI components consume state via `collectAsStateWithLifecycle()`.

---

## 4. Threading & Throttle Rules

To guarantee smooth 60 FPS UI rendering and eliminate main-thread jank:

```
┌────────────────────────┐      30 Hz      ┌────────────────────────┐
│ Hardware Sensor Event  ├─────────────────► Sensor Fusion Thread   │
└────────────────────────┘                 │ (Dispatchers.Default)  │
                                           └───────────┬────────────┘
                                                       │ 10 Hz Throttle
                                           ┌───────────▼────────────┐
                                           │ Astronomy Engine       │
                                           │ (Dispatchers.Default)  │
                                           └───────────┬────────────┘
                                                       │ State Flow
                                           ┌───────────▼────────────┐
                                           │ Compose UI Render      │
                                           │ (Dispatchers.Main)     │
                                           └────────────────────────┘
```

1. **Main Thread Exclusivity**: Main thread (`Dispatchers.Main`) is strictly reserved for Compose UI rendering. **Zero astronomy math, coordinate transformations, SGP4 propagation, or matrix operations may execute on the main thread.**
2. **Sensor Sampling Rate**: Sensor listeners sample hardware accelerometer/gyroscope/magnetometer at **30 Hz** (`SENSOR_DELAY_GAME` or 33ms) on a dedicated `HandlerThread` / `Dispatchers.Default`.
3. **Astronomy Math Throttle**: Heavy celestial calculations (Alt/Az matrix transformation for catalog stars) are throttled to **10 Hz** (100ms interval) on `Dispatchers.Default`.
4. **UI Render Cadence**: Compose UI updates at **60 Hz** (16ms) via interpolated state interpolation (Slerp/Lerp).
5. **Home ViewModel Clock & Recomputation Policy**:
   - **1-Second Clock Ticker**: A lightweight 1-second coroutine ticker updates the UI clock text (`currentTimeMillis`) on `Dispatchers.Main`.
   - **5-Minute Time Bucket Throttling**: Heavy astronomical recomputations (planetary & star position Alt/Az matrix transformations) execute on `Dispatchers.Default` ONLY when the observer location shifts ($>0.01^\circ$) or when entering a new 5-minute time bucket (`currentTime / 300_000L`).

---

## 5. Offline Capability Matrix

| Feature Module | Offline Status | Behaviour When Offline | `ASSUMPTION` Notes |
| :--- | :---: | :--- | :--- |
| **Astrometry & Star Catalog** | **YES (100%)** | Full offline computation using local Meeus algorithms & SQLite catalog. | Works anywhere on Earth without cell coverage. |
| **Lunar Phase & Hilal Sighting** | **YES (100%)** | Computed offline using local ephemeris and Yallop/Odeh algorithms. | Independent of external APIs. |
| **SGP4 Satellite Tracking** | **DEGRADED** | Predicts orbits using cached NORAD TLEs from Room DB. | Accuracy degrades if TLE age $> 14$ days. |
| **Weather & METAR** | **DEGRADED** | Displays cached NOAA observations from Room DB with `CACHED` badge. | Fallback to seasonal climate averages if cache stale. |
| **Overhead Aircraft** | **DEGRADED** | Displays ADS-B receiver stations cached locally; no live aircraft vectors. | Shows `NO LIVE NETWORK` banner. |
| **Observation Receipts & Memory** | **YES (100%)** | Full local persistence in Room DB with HMAC cryptographic signing. | Syncs to cloud when connection restored. |
| **AI Copilot** | **DEGRADED** | Rule-based local tool agent answers common queries offline. | LLM generation unavailable without network. |

---

## 6. Battery & Performance Budget

- **Target CPU Usage**: $< 12\%$ average CPU utilization during active Sky Lens AR tracking.
- **Target Frame Rate**: Consistent $60\text{ FPS}$ on standard devices ($30\text{ FPS}$ fallback on low-end hardware).
- **Thermal Throttling Guard**: Automatically reduce camera preview frame rate from $30\text{ FPS}$ to $15\text{ FPS}$ if battery temperature exceeds $42^\circ\text{C}$.
- **Memory Footprint**: Heap usage $< 120\text{ MB}$; zero per-frame object allocations inside `onDraw()` or sensor callbacks (`System.gc()` pressure $< 1\text{ per minute}$).
