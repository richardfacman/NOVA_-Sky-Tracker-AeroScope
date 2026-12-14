# NOVA Third-Party Dependency & Data Source License Registry

This document lists all third-party libraries, datasets, and API sources integrated into NOVA along with their licenses and distribution requirements.

---

## 1. Project Root License Requirements
- **License**: MIT License (Copyright © 2026 Richard Facman)
- **Distribution Requirement**: The original copyright notice and MIT permission notice must be included in all copies or substantial portions of the software distribution.

---

## 2. Astronomical Datasets & Ephemeris Sources

| Dataset / Source Name | Provider / Author | License / Status | Distribution & Attribution Requirements |
| :--- | :--- | :--- | :--- |
| **Yale Bright Star Catalogue (BSC5)** | Yale University Observatory (Hoffleit & Warren 1991) | Public Domain | Unrestricted public domain dataset. |
| **Meeus Astronomical Algorithms** | Jean Meeus (2nd Ed. 1998) / Don Cross | Public Domain / MIT | Mathematical formulas implemented in pure Kotlin `:astronomy` module. |
| **CelesTrak NORAD TLE Data** | CelesTrak / Dr. T.S. Kelso | Public Domain / Non-Commercial | NORAD Two-Line Element orbital parameters for satellites. Attribution displayed in UI. |
| **SGP4 / SDP4 Orbital Propagator** | Vallado, Crawford, Hujsak, Kelso (AIAA 2006-6753) | Public Domain / Citation | SGP4/SDP4 propagator ported from Vallado C++/Java CelesTrak package (`https://celestrak.org/publications/AIAA/2006-6753/`). |
| **Open-Meteo Weather API** | Open-Meteo.com | CC BY 4.0 | Non-commercial weather API. Requires attribution string: *"Weather data by Open-Meteo.com under CC BY 4.0"*. |
| **SRTM Digital Elevation Model** | NASA / USGS SRTM $1\text{ Arc-Sec}$ | Public Domain | Topographic elevation raster dataset. |

---

## 3. Mobile Libraries & Frameworks (`:app` & `:astronomy`)

| Dependency Name | Version | License | License URL / Compliance |
| :--- | :---: | :--- | :--- |
| **AndroidX Jetpack Compose** | `2024.10.01` (BOM) | Apache 2.0 | Standard Android open-source framework |
| **AndroidX CameraX** | `1.4.1` | Apache 2.0 | Native camera preview framework |
| **AndroidX Room DB** | `2.6.1` | Apache 2.0 | Local SQLite ORM framework |
| **AndroidX DataStore** | `1.1.1` | Apache 2.0 | Preferences DataStore framework |
| **KotlinX Coroutines** | `1.9.0` | Apache 2.0 | Asynchronous flow engine |

---

## 4. Web & Backend Dependencies (`aeroscope-ai`)

| Dependency Name | Version | License | License URL / Compliance |
| :--- | :---: | :--- | :--- |
| **Next.js** | `15.1.0` | MIT | Vercel open-source web framework |
| **Drizzle ORM** | `0.38.0` | Apache 2.0 | TypeScript SQL ORM |
| **Anthropic SDK** | `0.32.0` | MIT | Official Anthropic AI API client |
| **Zod** | `3.24.0` | MIT | Type-safe schema validation library |
| **MapLibre GL JS** | `4.7.1` | BSD 3-Clause | Open-source vector map rendering library |
