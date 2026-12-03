# AeroScope AI - Architecture & System Blueprint

## Overview
AeroScope AI is built with Next.js 15 App Router, React 19, TypeScript strict mode, MapLibre GL JS vector canvas, PostgreSQL + PostGIS, Drizzle ORM, Zod, Auth.js (NextAuth), Vitest, and Playwright.

---

## Architectural Principles & Guarantees

### 1. Zero Fake Live Data Guarantee
Fixtures are strictly isolated to `DemoFlightProvider` and tagged `source: "DEMO"`. When operating in `live` data mode without active API credentials, the system returns typed HTTP 503 status error envelopes (`MISSING_CREDENTIALS`) containing actionable setup instructions rather than fabricating fake telemetry.

### 2. Standardized Missing Field Fallbacks
Optional or unsupplied telemetry metrics (such as missing gates, runways, delays, or images) fall back to `"Unavailable"` using `formatOrUnavailable()`. The system never invents unverified data.

### 3. Server-Side Secret Isolation
All API keys (`AIRNAV_API_KEY`, `ANTHROPIC_API_KEY`, `FLIGHTAWARE_API_KEY`, `OPENSKY_CLIENT_ID`) remain isolated on the server side. Secrets are scrubbed from error logs, stack traces, and API responses.

### 4. Mandatory Operational Disclaimers
Aviation weather observations (METAR & TAF) display a mandatory NOAA operational disclaimer reminding pilots and dispatchers that data is for situational awareness only and does not replace official pre-flight briefings.

---

## Component Topology

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Next.js 15 App Router                           │
│                                                                        │
│  ┌─────────────────────────┐           ┌────────────────────────────┐  │
│  │   MapLibre Vector Map   │           │   Filterable Aircraft List │  │
│  │     (RadarMap.tsx)      │           │     (FlightFilters.tsx)    │  │
│  └────────────┬────────────┘           └─────────────┬──────────────┘  │
│               │                                      │                 │
│               └──────────────────┬───────────────────┘                 │
│                                  │                                     │
│                         ┌────────┴────────┐                            │
│                         │  /api/flights   │                            │
│                         └────────┬────────┘                            │
│                                  │                                     │
│                     ┌────────────┴───────────┐                         │
│                     │ providerFactory.ts     │                         │
│                     └──────┬───────────┬─────┘                         │
│                            │           │                               │
│              ┌─────────────┴──┐     ┌──┴─────────────┐                 │
│              │ Live Provider  │     │ Demo Provider  │                 │
│              │ (AirNav API)   │     │ (~30 Fixtures) │                 │
│              └────────────────┘     └────────────────┘                 │
└────────────────────────────────────────────────────────────────────────┘
```

---

## Security Model & RBAC

- **Authentication:** Auth.js (NextAuth) with Email & Credentials provider + bcryptjs password hashing.
- **Roles:**
  - `user`: Standard access to live map, search, weather, analytics, and watchlists.
  - `admin`: Restricted access to system metrics (`/admin`), provider health logs, and user role management.
- **Plan Entitlements Matrix:**
  - `explorer`: Standard tracking and weather observations.
  - `plus`: Persistent watchlists, custom in-app alerts, and CSV analytics exports.
  - `researcher`: Time-series trajectory playback and GeoJSON vector exports.
  - `professional`: Full API access and high-frequency refetch intervals.
- **HTTP Security Headers:** Configured in `next.config.mjs` (`HSTS`, `X-Frame-Options: DENY`, `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`).
