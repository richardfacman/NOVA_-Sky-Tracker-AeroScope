# NOVA AI Tool Agent Specification

The NOVA AI Assistant operates as a function-calling agent that retrieves telemetry, astrometry, and weather metrics before producing natural language answers.

---

## 1. Tool Definitions & JSON Schemas

### Tool 1: `get_sky_context`
- **Execution Locality**: **COMPUTED LOCALLY** on Android device via `:astronomy` module.
- **Description**: Returns local celestial horizon metrics (observer lat/lon geohash, zenith target, visible star count, moon altitude/phase).
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "geohash": { "type": "string", "description": "Coarse Geohash 5 of observer" }
    },
    "required": ["geohash"]
  }
  ```

### Tool 2: `get_object_details`
- **Execution Locality**: **COMPUTED LOCALLY** via `:astronomy` SQLite catalog.
- **Description**: Retrieves astronomical catalog parameters (RA, Dec, magnitude, distance, spectral type, constellational lore) for a celestial object.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "objectId": { "type": "string", "description": "Celestial object identifier (e.g. SIRIUS, POLARIS, BETELGEUSE)" }
    },
    "required": ["objectId"]
  }
  ```

### Tool 3: `get_visibility_breakdown`
- **Execution Locality**: **COMPUTED LOCALLY** via deterministic visibility algorithm.
- **Description**: Returns sky visibility score (0-100), cloud penalty, moon impact penalty, and Bortle light pollution category.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "bortleClass": { "type": "integer", "description": "Bortle light pollution class (1-9)" }
    },
    "required": ["bortleClass"]
  }
  ```

### Tool 4: `get_weather`
- **Execution Locality**: **SERVER-SIDE / NETWORK** via `GET /api/weather` (with local Room DB fallback).
- **Description**: Retrieves parsed NOAA METAR surface observation and flight rule category for a station ICAO code.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "stationId": { "type": "string", "description": "Airport station ICAO code (e.g. KJFK)" }
    },
    "required": ["stationId"]
  }
  ```

### Tool 5: `get_aircraft_nearby`
- **Execution Locality**: **SERVER-SIDE / NETWORK** via `GET /api/flights/live` (or local ADS-B receiver cache).
- **Description**: Fetches active flight vectors overhead within user geohash bounding box.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "geohash": { "type": "string", "description": "Coarse Geohash 5" }
    },
    "required": ["geohash"]
  }
  ```

### Tool 6: `get_satellite_passes`
- **Execution Locality**: **COMPUTED LOCALLY** via `:astronomy` SGP4 propagation engine.
- **Description**: Computes upcoming ISS or orbital satellite passes over observer horizon for next 24 hours.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {
      "noradId": { "type": "string", "description": "NORAD Catalog ID (e.g. 25544 for ISS)" }
    },
    "required": ["noradId"]
  }
  ```

### Tool 7: `get_user_progress`
- **Execution Locality**: **COMPUTED LOCALLY** via Room DB `mission_progress` table.
- **Description**: Returns user gamification XP, current level title, completed missions, and observation streak days.
- **JSON Input Schema**:
  ```json
  {
    "type": "object",
    "properties": {},
    "required": []
  }
  ```

---

## 2. Number Grounding & Fact Verification

- **Strict Grounding Rule**: Every numerical value (altitude, azimuth, speed, temperature, magnitude, percentage) stated by the LLM MUST match a number returned in a tool JSON result.
- **System Prompt Instruction**:
  ```
  CRITICAL: You are an AI Aviation & Astronomy Assistant. You do NOT possess real-time vision or sensors. State numerical facts ONLY if they are explicitly present in a tool result. If a requested metric is missing or null in tool output, write "Data unavailable". Never guess coordinates or speeds.
  ```

---

## 3. Offline Fallback Architecture

- **Network Connected**: Dispatches queries to Anthropic API (`POST /api/copilot`) executing full tool-loop.
- **Offline / Network Disconnected**:
  - `ASSUMPTION`: App switches to an offline deterministic Rule Agent executing local tools (`get_sky_context`, `get_object_details`, `get_satellite_passes`, `get_user_progress`).
  - Outputs structured template responses directly from local Room DB / `:astronomy` calculations without sending cloud REST requests.

---

## 4. Prompt-Injection Sanitization & Cost Controls

1. **Untrusted Input Sanitization**: Raw strings returned from external providers (e.g. raw METAR text, flight callsigns, user custom notes) are sanitized to strip markdown headers, system prompt keywords, or instruction overrides (`"system:"`, `"override:"`, `"ignore previous instructions"`) before appending to Anthropic message history.
2. **Hardcoded Tool Loop Step Limit**: Maximum **2 tool calls** per user query ([copilot/route.ts:60-142](file:///C:/Users/mdfai/StudioProjects/SkyTracker/aeroscope-ai/src/app/api/copilot/route.ts#L60-L142)). Open-ended recursive loops are strictly forbidden.
3. **Token Capping**: Input prompt truncated to 2000 characters; `max_tokens` hardcoded to `1024` tokens.
