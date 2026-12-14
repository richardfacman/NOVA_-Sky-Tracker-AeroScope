# NOVA Privacy & Data Governance Specification

NOVA is built around a local-first, privacy-preserving architecture. Exact location coordinates never leave the user's device.

---

## 1. Data Inventory & Locality Matrix

| Data Category | Data Elements | Primary Storage Location | Leaves Device? | Transmission Protocol |
| :--- | :--- | :--- | :---: | :--- |
| **Exact Location** | Exact GPS Lat/Lon ($1\text{m}$ accuracy) | Device RAM / Local DataStore | **NO** | Never transmitted. Processed locally. |
| **Coarse Location** | Coarse Geohash (Geohash 4–6) | Temporary Memory / Cache | **YES (Opt-in)** | Transmitted over HTTPS REST API for weather/flights. |
| **Observation Logs** | Target, Alt/Az, Notes, Timestamp | Room DB (`observations`) | **OPTIONAL** | Encrypted sync via `POST /api/observations/sync`. |
| **Cryptographic Signatures**| HMAC-SHA256 Fingerprint, Geohash | Room DB (`receipts`) | **OPTIONAL** | Transmitted during optional observation verification. |
| **User Account** | Email, Password Hash, Plan Tier | PostgreSQL (`users`) | **YES** | Authentication HTTPS REST API (`/api/auth/mobile/login`). |

---

## 2. Geohash Precision & Privacy Preservation

To protect user location privacy while querying regional weather and aircraft feeds, exact coordinates are mapped to coarse Geohash grid cells before network transmission:

| Feature / Use Case | Geohash Level | Spatial Grid Cell Size | Privacy Protection Guarantee |
| :--- | :---: | :--- | :--- |
| **Regional Weather & METAR** | **Geohash 4** | $\sim 39\text{ km} \times 19\text{ km}$ | Prevents identifying user city neighborhood. |
| **Overhead Aircraft Vectors** | **Geohash 5** | $\sim 4.9\text{ km} \times 4.9\text{ km}$ | Obfuscates exact home/building location while retrieving local flights. |
| **Global Sky Explorer Map** | **Geohash 6** | $\sim 1.2\text{ km} \times 0.6\text{ km}$ | Obfuscates individual observer locations across regional tiles. |

### K-Anonymity Threshold
- `ASSUMPTION`: Global Sky Explorer map tiles display active observer counts ONLY for Geohash cells meeting $k$-anonymity threshold $k \ge 5$. If fewer than 5 active observers occupy a Geohash 6 cell, the count is aggregated up to the parent Geohash 5 cell to prevent individual tracking.

---

## 3. Data Retention Policy

1. **Local Room DB Observations**: Retained indefinitely on device until explicitly deleted by user.
2. **Server-Side Telemetry Cache**: API telemetry requests cached in Redis with a 15-second TTL, then discarded.
3. **Audit Logs & API Usage**: Anonymized HTTP request metadata retained in PostgreSQL `api_usage` table for 30 days for rate-limiting diagnostics, then purged automatically.

---

## 4. "Delete My Data" Compliance Flow

A user can trigger complete data erasure at any time via `Settings -> Privacy -> Delete My Data`:

```
User Triggers "Delete My Data"
          │
          ├──► 1. Wipe Android Local Room DB (`nova_database.db`)
          ├──► 2. Wipe Android Local DataStore Preferences (`nova_preferences.pb`)
          ├──► 3. Wipe App Internal Cache & Saved Image Files
          └──► 4. Issue `DELETE /api/user/data` HTTP Request to Backend
                     │
                     └──► Delete User Row in PostgreSQL `users` (Cascades to `profiles`, `watchlists`, `alerts`)
```

---

## 5. Android Permissions Justification Registry

| Permission | Technical Justification | Runtime Request Strategy |
| :--- | :--- | :--- |
| `ACCESS_FINE_LOCATION` | Required locally to compute astronomical horizon Alt/Az coordinates and magnetic declination. Exact location never leaves device. | Requested at runtime upon opening Sky Lens or Radar. |
| `ACCESS_COARSE_LOCATION` | Fallback location provider when FINE location is unavailable or denied by user. | Requested alongside FINE location in runtime dialog. |
| `CAMERA` | Required for native CameraX AR Sky Lens overlay and Sky Photo Solver astrometry. | Requested at runtime upon launching Sky Lens or Photo Solver. |
| `INTERNET` | Required to fetch NOAA METAR weather, OpenSky flight vectors, and AI Copilot responses. | Declared in manifest (normal permission, auto-granted). |
| `ACCESS_NETWORK_STATE` | Required to detect offline state and switch gracefully to local astronomy fallback. | Declared in manifest (normal permission, auto-granted). |
| `RECORD_AUDIO` | Required for optional Eyes-Free Speech Recognition input in Guardian HUD. | Requested at runtime upon activating Audio HUD. |

---

## 6. Verifiable Receipts & Tamper-Evident Security Model

Every observation saved in MY SKY JOURNEY creates a corresponding `ReceiptEntity` storing a canonical JSON representation of the observation metadata and a SHA-256 integrity checksum digest:

### Tamper-Evident vs Tamper-Proof Disclaimer
> **IMPORTANT SECURITY NOTICE**: The cryptographic SHA-256 hash attached to observation receipts provides **tamper-evident** verification. If any metadata field inside the canonical JSON is edited or modified after receipt generation, recalculating the SHA-256 checksum will immediately reveal the discrepancy.
>
> However, because the calculation executes locally on the client device without a hardware secure enclave or server timestamp authority, receipts are **tamper-evident, NOT tamper-proof**. They prove internal consistency of the record at the time of creation.
