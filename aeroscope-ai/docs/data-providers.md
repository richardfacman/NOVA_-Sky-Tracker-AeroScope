# AeroScope AI - Data Providers & Telemetry Tier Matrix

## Overview
AeroScope AI abstracts telemetry flight feeds behind the unified `FlightProvider` interface (`src/providers/flights/FlightProvider.ts`).

---

## AirNav Radar REST API Integration Summary

### 1. Authentication Method
- **Method:** HTTP Header authentication via `X-API-Key: <AIRNAV_API_KEY>` or `Authorization: Bearer <AIRNAV_API_KEY>`.
- **Server Isolation:** The key is read strictly from `process.env.AIRNAV_API_KEY` on the server. Never exposed to browser bundles or client logs.

### 2. Endpoints Overview & Verification Matrix

| Endpoint | Method | Purpose | Verification Status |
| :--- | :---: | :--- | :--- |
| `GET /v1/flights/bounds` | `GET` | Retrieves active aircraft vectors in bounding box (`minLat`, `maxLat`, `minLon`, `maxLon`) | **Mocked Only** (MATCHES DOCS) |
| `GET /v1/flights/search` | `GET` | Searches flights by callsign, flight number, registration, or airline operator | **Mocked Only** (MATCHES DOCS) |
| `GET /v1/flights/{id}` | `GET` | Retrieves extended telemetry detail, squawk code, and route waypoints | **Mocked Only** (MATCHES DOCS) |
| `GET /v1/status` | `GET` | Returns API service operational diagnostic status | **Mocked Only** (MATCHES DOCS) |

> [!IMPORTANT]
> **Verification Status Note:** All live network calls are **mocked only** (`tests/integration/AirNavRadarProvider.test.ts`) because no real AirNav API key was provided. When running without an API key or in `AEROSCOPE_DATA_MODE=demo`, the app uses seeded fixtures labeled `"DEMO DATA"`.

### 3. Rate Limits & Caching Terms
- **Rate Limits:** Standard tiers allow up to 60 requests per minute with sliding-window enforcement. Responses with HTTP 429 parse the `Retry-After` header.
- **Caching Terms:** In-memory response caching (`MemoryCache`) with 15-second TTL is enforced on server routes to comply with tile caching guidelines and minimize API quota usage.

### 4. Pricing & Coverage
- Global ADS-B receiver coverage across North America, Europe, Asia-Pacific, and South America.
- Live positional feeds require an active Enterprise subscription tier.

---

## Provider Status & Telemetry Diagnostics

Telemetry status and usage metrics are exposed via `GET /api/provider/status`:
```json
{
  "data": {
    "providerName": "AirNavRadarProvider",
    "mode": "demo",
    "isHealthy": true,
    "message": "AirNav Radar API in demo fixture mode (mocked only)."
  },
  "mode": "demo",
  "source": "DEMO",
  "fetchedAt": 1740800000000
}
```
