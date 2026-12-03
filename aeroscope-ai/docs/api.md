# AeroScope AI - Route Handlers API Documentation

All API endpoints are implemented as Next.js App Router Route Handlers in `src/app/api/` with Zod input validation, sliding-window rate limiting, and standardized JSON response envelopes.

---

## Standard Response Envelopes

### Success Envelope
```json
{
  "data": [],
  "mode": "demo",
  "source": "DEMO",
  "fetchedAt": 1740800000000,
  "sourceTimestamp": 1740800000000,
  "stale": false
}
```

### Error Envelope
```json
{
  "error": {
    "code": "MISSING_CREDENTIALS",
    "message": "AirNav Radar API key is missing on the server.",
    "actionableSteps": [
      "Add AIRNAV_API_KEY=your_key to .env.local",
      "Set AEROSCOPE_DATA_MODE=demo to use seed fixtures"
    ]
  }
}
```

---

## Endpoint Reference & cURL Examples

### 1. `GET /api/flights/live`
- **Query Parameters:** `bbox=minLon,minLat,maxLon,maxLat` (e.g. `bbox=-90,30,-60,50`) or `north,south,east,west`
- **Description:** Returns active aircraft positions within geographic bounds.
- **cURL Example:**
  ```bash
  curl -X GET "http://localhost:3000/api/flights/live?bbox=-90,30,-60,50" -H "Accept: application/json"
  ```
- **Example Response:**
  ```json
  {
    "data": [
      {
        "id": "a00001",
        "callsign": "AAL100",
        "flightNumber": "AA100",
        "aircraftType": "B788",
        "operator": "American Airlines",
        "origin": "JFK",
        "destination": "LHR",
        "lat": 40.6413,
        "lon": -73.7781,
        "altitudeFt": 35000,
        "groundSpeedKt": 485,
        "source": "DEMO",
        "sourceTimestamp": 1740800000000
      }
    ],
    "mode": "demo",
    "source": "DEMO",
    "fetchedAt": 1740800000000,
    "sourceTimestamp": 1740800000000,
    "stale": false
  }
  ```

### 2. `GET /api/flights/search`
- **Query Parameters:** `q` (string, max 100 characters)
- **Description:** Searches active aircraft vectors by callsign, flight number, tail registration, airline operator, or airport code.
- **cURL Example:**
  ```bash
  curl -X GET "http://localhost:3000/api/flights/search?q=AAL" -H "Accept: application/json"
  ```
- **Example Response:**
  ```json
  {
    "data": [
      {
        "id": "a00001",
        "callsign": "AAL100",
        "operator": "American Airlines",
        "origin": "JFK",
        "destination": "LHR",
        "source": "DEMO"
      }
    ],
    "mode": "demo",
    "source": "DEMO",
    "fetchedAt": 1740800000000,
    "sourceTimestamp": 1740800000000,
    "stale": false
  }
  ```

### 3. `GET /api/flights/[id]`
- **Path Parameters:** `id` (string - flight ID or ICAO24)
- **Description:** Retrieves extended flight telemetry detail, aircraft specs, and waypoint trajectory line.
- **cURL Example:**
  ```bash
  curl -X GET "http://localhost:3000/api/flights/a00001" -H "Accept: application/json"
  ```
- **Example Response:**
  ```json
  {
    "data": {
      "position": {
        "id": "a00001",
        "callsign": "AAL100",
        "aircraftType": "B788",
        "source": "DEMO"
      },
      "squawk": "7000",
      "routeWaypoints": [
        { "lat": 40.6413, "lon": -73.7781, "name": "JFK" },
        { "lat": 51.47, "lon": -0.4543, "name": "LHR" }
      ]
    },
    "mode": "demo",
    "source": "DEMO",
    "fetchedAt": 1740800000000,
    "sourceTimestamp": 1740800000000,
    "stale": false
  }
  ```

### 4. `GET /api/provider/status`
- **Description:** Returns operational telemetry health metrics, mode (`live` or `demo`), request count, error count, and last sync timestamp.
- **cURL Example:**
  ```bash
  curl -X GET "http://localhost:3000/api/provider/status" -H "Accept: application/json"
  ```
- **Example Response:**
  ```json
  {
    "data": {
      "providerName": "FixtureProvider",
      "mode": "demo",
      "isHealthy": true,
      "message": "Operating in static fixture demo mode."
    },
    "mode": "demo",
    "source": "DEMO",
    "fetchedAt": 1740800000000
  }
  ```
