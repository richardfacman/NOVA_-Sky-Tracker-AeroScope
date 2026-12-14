# NOVA Architectural Decision Records (ADR)

## 1. UI Framework: Jetpack Compose for Android
- **Decision**: Migrate Android UI from legacy XML Views (`activity_main.xml`) to Jetpack Compose.
- **Rationale**: Jetpack Compose simplifies declarative state management (`StateFlow`), dynamic night mode theme updates, canvas drawing, and high-performance UI components.

## 2. Core Engine: Pure-Kotlin `:astronomy` Module
- **Decision**: Extract all astronomical algorithms, sensor fusion math, satellite propagation, and data integrity engines into a pure-Kotlin module (`:astronomy`).
- **Rationale**: Decouples heavy mathematical computations from Android UI frameworks, enables fast host-side JVM unit testing without Android dependencies, and prevents UI-thread blocking.

## 3. Storage & Persistence: Local-First Room DB + DataStore
- **Decision**: Use Android Room Database for observations, waypoints, missions, and flight trajectories; use Jetpack DataStore for user settings and preferences.
- **Rationale**: Ensures complete offline functionality, instant startup, atomic data access, and eliminates state reset bugs caused by in-memory-only ViewModels.

## 4. Web & Backend Stack: Next.js 15 App Router + Drizzle ORM
- **Decision**: Use Next.js 15 App Router, Drizzle ORM, and PostgreSQL for the `aeroscope-ai` backend platform.
- **Rationale**: Leverages existing TypeScript API routes, Auth.js RBAC authentication, and Drizzle database models.

## 5. Camera & Augmented Reality: Native CameraX AR Overlay
- **Decision**: Implement the primary AI Sky Lens overlay using native Android CameraX and Jetpack Compose Canvas overlay, reserving Unity exclusively for an optional 3D Sky Twin scene.
- **Rationale**: Avoids Unity engine startup overhead, cuts app bundle size by ~30MB, eliminates JNI bridging complexity, and provides low-latency CameraX frame access for image analysis.

## 6. Package Naming & Application ID
- **Decision**: Maintain package name `com.example.skytracker` during internal development, deferring the `applicationId` update (`com.nova.skyintelligence`) until pre-release packaging.
- **Rationale**: Prevents build directory refactoring breakages and retains compatibility with existing test configurations while preparing for release rebranding.

## 7. Backend Spatial Geometry: PostGIS for Database, Geohash for Client Privacy
- **Decision**: Adopt PostgreSQL + PostGIS spatial geometry columns (`geometry(Point, 4326)` with GiST indexes) on the `aeroscope-ai` server for high-performance spatial bounding box queries and receiver station lookups, while enforcing coarse Geohash transmission (Geohash 4–6) from mobile clients to preserve exact user location privacy.
- **Rationale**: PostGIS provides native spatial index performance (`ST_DWithin`, `ST_MakeEnvelope`) on PostgreSQL, resolving schema inconsistencies in `schema.ts`. Meanwhile, coarse Geohash REST client transmission ensures exact GPS coordinates never leave the Android device.

## 8. Dependency Injection Strategy: Manual Constructor Injection & AppContainer
- **Decision**: Adopt Manual Constructor Injection with an explicit `AppContainer` instance rather than Hilt/Dagger annotation processor plugins.
- **Rationale**: Guarantees fast, deterministic compilation across AGP 8.7.3 and Kotlin 2.1.10 without annotation processor or KSP plugin version mismatches. Keeps the pure-Kotlin `:astronomy` library module completely free of Android DI dependencies and enables instant host-side JVM unit testing.

## 9. Offline Astronomy Ephemeris & Star Catalog Architecture
- **Decision**: Vendor high-precision Meeus / Don Cross astronomical algorithms and public-domain Yale Bright Star Catalogue (BSC5) data directly inside the pure-Kotlin `:astronomy` module.
- **Rationale**: Eliminates 3rd-party Maven Central binary dependency risks, guarantees 100% offline pure Kotlin execution on both JVM and Android runtimes, and provides structured starlight catalog data reusable by Prompt 24 (Sky Photo Solver).
