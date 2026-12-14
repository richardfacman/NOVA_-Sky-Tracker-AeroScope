# NOVA Backend API Contracts

All API endpoints are implemented as REST Route Handlers in `aeroscope-ai/src/app/api/`. Responses adhere to a standardized JSON response envelope.

---

## Standard API Envelopes

### Success Response Envelope
```json
{
  "data": {},
  "mode": "live",
  "source": "LIVE",
  "fetchedAt": 1740800000000,
  "sourceTimestamp": 1740800000000,
  "stale": false
}
```

### Error Response Envelope
```json
{
  "error": {
    "code": "UNAUTHORIZED",
    "message": "Authentication required to access this resource.",
    "actionableSteps": ["Sign in via /api/auth/mobile/login"]
  }
}
```

---

## 1. Mobile Authentication: `POST /api/auth/mobile/login`

- **HTTP Method**: `POST`
- **Auth Required**: No (Public)
- **Rate Limit**: 10 requests / minute per IP
- **Request Zod Schema**:
  ```typescript
  z.object({
    email: z.string().email(),
    password: z.string().min(8),
  })
  ```
- **Response Data Schema**:
  ```typescript
  z.object({
    token: z.string(), // Bearer JWT token
    user: z.object({
      id: z.string().uuid(),
      email: z.string().email(),
      role: z.enum(["user", "admin"]),
      plan: z.enum(["explorer", "plus", "researcher", "professional"]),
    }),
  })
  ```
- **Error Codes**: `INVALID_CREDENTIALS` (401), `RATE_LIMITED` (429), `INTERNAL_ERROR` (500).

---

## 2. Aircraft Nearby: `GET /api/flights/live`

- **HTTP Method**: `GET`
- **Auth Required**: No (Public)
- **Rate Limit**: 60 requests / minute per IP
- **Query Parameters**: `bbox=minLon,minLat,maxLon,maxLat` or `geohash=u10jk`
- **Request Zod Schema**:
  ```typescript
  z.object({
    bbox: z.string().optional(), // "minLon,minLat,maxLon,maxLat"
    geohash: z.string().min(4).max(6).optional(),
  })
  ```
- **Response Data Schema**:
  ```typescript
  z.array(
    z.object({
      id: z.string(),
      callsign: z.string().nullable(),
      flightNumber: z.string().nullable(),
      aircraftType: z.string().nullable(),
      operator: z.string().nullable(),
      origin: z.string().nullable(),
      destination: z.string().nullable(),
      lat: z.number().nullable(),
      lon: z.number().nullable(),
      altitudeFt: z.number().nullable(),
      groundSpeedKt: z.number().nullable(),
      headingDeg: z.number().nullable(),
      status: z.enum(["SCHEDULED", "DEPARTED", "EN_ROUTE", "LANDED"]),
      source: z.enum(["LIVE", "DEMO", "CACHED"]),
      sourceTimestamp: z.number(),
    })
  )
  ```
- **Error Codes**: `INVALID_BOUNDS` (400), `SETUP_REQUIRED` (503), `RATE_LIMITED` (429).

---

## 3. Observations Sync (Optional): `POST /api/observations/sync`

- **HTTP Method**: `POST`
- **Auth Required**: Yes (`Bearer <token>`)
- **Rate Limit**: 30 requests / minute per user
- **Request Zod Schema**:
  ```typescript
  z.object({
    observations: z.array(
      z.object({
        id: z.string().uuid(),
        targetId: z.string(),
        targetName: z.string(),
        objectType: z.string(),
        raDeg: z.number(),
        decDeg: z.number(),
        altitudeDeg: z.number(),
        azimuthDeg: z.number(),
        notes: z.string(),
        timestamp: z.number(),
        geohash: z.string().length(5), // Privacy Geohash 5
        evidenceFingerprint: z.string(),
      })
    ),
  })
  ```
- **Response Data Schema**:
  ```typescript
  z.object({
    syncedCount: z.number(),
    failedCount: z.number(),
  })
  ```
- **Error Codes**: `UNAUTHORIZED` (401), `INVALID_BODY` (400), `RATE_LIMITED` (429).

---

## 4. NOVA AI Chat Copilot: `POST /api/copilot`

- **HTTP Method**: `POST`
- **Auth Required**: Yes (`Bearer <token>` or `x-cron-secret`)
- **Rate Limit**: 30 requests / minute per user
- **Request Zod Schema**:
  ```typescript
  z.object({
    messages: z.array(
      z.object({
        role: z.enum(["user", "assistant"]),
        content: z.string().max(2000),
      })
    ),
    selectedFlightId: z.string().optional(),
    userGeohash: z.string().length(5).optional(),
  })
  ```
- **Response Data Schema**:
  ```typescript
  z.object({
    reply: z.string(),
    toolLogs: z.array(
      z.object({
        tool: z.string(),
        result: z.string(),
      })
    ),
    sourceCitations: z.array(z.string()),
  })
  ```
- **Error Codes**: `UNAUTHORIZED` (401), `SETUP_REQUIRED` (503 - Anthropic Key Missing), `RATE_LIMITED` (429).

---

## 5. Global Sky Explorer Aggregates: `GET /api/explorer/aggregates`

- **HTTP Method**: `GET`
- **Auth Required**: No (Public)
- **Rate Limit**: 60 requests / minute per IP
- **Request Zod Schema**:
  ```typescript
  z.object({
    geohashPrefix: z.string().min(1).max(3).default(""),
  })
  ```
- **Response Data Schema**:
  ```typescript
  z.array(
    z.object({
      geohash: z.string(),
      activeObserversCount: z.number(),
      flightDensityCount: z.number(),
      avgSkyVisibilityScore: z.number(),
    })
  )
  ```
- **Error Codes**: `INVALID_QUERY` (400), `RATE_LIMITED` (429).

---

## 6. Delete My Data (Privacy Compliance): `DELETE /api/user/data`

- **HTTP Method**: `DELETE`
- **Auth Required**: Yes (`Bearer <token>`)
- **Rate Limit**: 5 requests / hour per user
- **Request Zod Schema**: `z.object({})`
- **Response Data Schema**:
  ```typescript
  z.object({
    deletedUserId: z.string().uuid(),
    deletedObservationsCount: z.number(),
    deletedWatchlistsCount: z.number(),
    status: z.enum(["COMPLETED"]),
    timestamp: z.number(),
  })
  ```
- **Error Codes**: `UNAUTHORIZED` (401), `RATE_LIMITED` (429), `INTERNAL_ERROR` (500).
