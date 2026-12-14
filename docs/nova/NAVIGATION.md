# NOVA Navigation & Route Specification

Every screen in NOVA serves a distinct operational purpose. No two routes share the same purpose.

```
┌────────────────────────────────────────────────────────────────────────┐
│                          Bottom Navigation Bar                         │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐  │
│  │   HOME   │  │ SKY LENS │  │  RADAR   │  │ MISSIONS │  │  MEMORY  │  │
│  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘  └────┬─────┘  │
└───────┼─────────────┼─────────────┼─────────────┼─────────────┼────────┘
        │             │             │             │             │
  ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐ ┌─────▼─────┐
  │ Secondary │ │ Secondary │ │ Secondary │ │ Secondary │ │ Secondary │
  │  Screens  │ │  Screens  │ │  Screens  │ │  Screens  │ │  Screens  │
  └───────────┘ └───────────┘ └───────────┘ └───────────┘ └───────────┘
```

---

## 1. Primary Bottom Navigation Routes

| Route ID | Route Path | Unique Purpose | Entry Point(s) | Loading State | Error State | Empty State |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `nav_home` | `/home` | High-level summary of Zenith celestial objects, current Moon phase, and sky visibility score. | Bottom Nav Tab 1 | Animated skeleton card layout | "Telemetry initializing" retry card | "No celestial data for location" |
| `nav_sky_lens` | `/sky_lens` | CameraX AR overlay showing live star catalog markers, target vectors, and "WHAT AM I LOOKING AT?" lens. | Bottom Nav Tab 2 | Camera shutter spinner overlay | "Camera or sensor unavailable" card | "Point camera towards sky" guide |
| `nav_radar` | `/radar` | 2D stereographic compass map showing 360° horizon, cardinal directions, and star positions. | Bottom Nav Tab 3 | Radar ring sweep animation | "Compass uncalibrated" warning card | "No visible stars above horizon" |
| `nav_missions` | `/missions` | Gamified astrometry observation goals, XP progress, user level badges, and observation streaks. | Bottom Nav Tab 4 | Mission card skeleton loaders | "Missions service error" card | "All current missions completed" |
| `nav_memory` | `/memory` | Historical journal of user sky observations and HMAC cryptographically signed digital receipts. | Bottom Nav Tab 5 | Receipt list skeleton loaders | "Database read error" card | "No saved observations yet" CTA |

---

## 2. Secondary Feature Routes

| Route ID | Route Path | Unique Purpose | Entry Point(s) | Loading State | Error State | Empty State |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `route_tonight` | `/tonight` | Hour-by-hour stargazing window forecast, cloud cover timeline, and best viewing recommendations. | Home Screen, Bottom Nav | Forecast timeline skeleton | "Weather forecast unavailable" card | "No stargazing window tonight" |
| `route_satellites` | `/satellites` | Real-time SGP4 satellite tracker (ISS, Tiangong) and solar/lunar transit predictions. | Radar Screen, Home | Orbit calculation spinner | "TLE data stale or corrupt" error | "No satellite passes next 24h" |
| `route_aircraft` | `/aircraft` | Live ADS-B overhead flight tracking list, flight routes, and aircraft tail search. | Radar Screen, Home | Flight list skeleton | "ADS-B feed disconnected" error | "No aircraft overhead in area" |
| `route_moon` | `/moon` | Detailed lunar ephemeris, phase illumination, age, and Hilal crescent sighting prediction. | Home Screen, Menu | Lunar phase render skeleton | "Lunar ephemeris error" | "Moon below local horizon" |
| `route_weather` | `/weather` | Aviation METAR surface weather observations and flight rules category (VFR/MVFR/IFR). | Tonight Screen, Menu | METAR grid skeleton | "NOAA API unreachable" error | "No METAR stations near location" |
| `route_sky_quality` | `/sky_quality` | Bortle scale light pollution meter, SQM magnitude calculation, and dark sky preserve map. | Tonight Screen, Menu | Bortle scale loading bar | "Light pollution data unavailable" | "Bortle Class 1 (Ideal Dark Sky)" |
| `route_copilot` | `/copilot` | Interactive NOVA AI conversational copilot executing deterministic tool function calls. | Home Screen, Floating Button | AI response typing animation | "AI service connection error" | "Ask NOVA about the sky above you" |
| `route_guardian` | `/guardian` | Tactical Eyes-Free Text-To-Speech audio guidance HUD and ultra-dim red night vision mode. | Settings, Lens Screen | Audio HUD initialization | "Text-to-speech engine error" | "Audio HUD standby" |
| `route_research` | `/research` | Advanced spatial analysis query builder and density map report exporter. | Settings, Menu | Query execution progress | "Database query execution error" | "No research projects created" |
| `route_sky_twin` | `/sky_twin` | 3D interactive celestial sphere simulation with time-slider counterfactual past/future sky controls. | Lens Screen, Settings | 3D scene engine initialization | "GLES 3.0 graphics context error" | "3D Sky Twin ready" |
| `route_privacy` | `/privacy` | Granular privacy controls, geohash precision slider, opt-in data sharing, and "Delete My Data" trigger. | Settings Screen | Privacy settings load state | "Privacy update error" | "All data stored locally on device" |
| `route_settings` | `/settings` | System preferences (units, theme, catalog magnitude filters, magnetic declination override). | Top App Bar Menu | Preferences load state | "Preferences save error" | "Default settings applied" |

---

## 3. Assumptions & Design Invariants

- `ASSUMPTION`: Secondary screens are presented as full-screen Compose destinations with a consistent top App Bar back button returning to the parent tab.
- `ASSUMPTION`: Deep-linking into secondary routes (e.g. `nova://aircraft?callsign=UAE202`) populates back-stack navigation seamlessly to the Home tab.
