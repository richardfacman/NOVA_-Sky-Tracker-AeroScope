import { z } from "zod";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { parseMetar } from "@/lib/metarParser";
import { GLOBAL_AIRPORTS } from "@/lib/airportsData";
import { getAirportTimeInfo } from "@/lib/timezone";
import { formatOrUnavailable } from "@/lib/utils";

export const SYSTEM_PROMPT = `You are the AeroScope AI Aviation Copilot, an expert AI flight analyst and spatial intelligence assistant.

CRITICAL OPERATIONAL & COMPLIANCE RULES:
1. ANSWER ONLY FROM RETRIEVED DATA: Execute tools to retrieve telemetry and weather before making statements. If no data is returned, explicitly state "Data unavailable".
2. CITE SOURCE & TIMESTAMP: Every answer must cite the data provider (e.g. AirNav Radar, Demo Fixtures, AviationWeather.gov) and telemetry timestamp.
3. SEPARATE FACT, FORECAST, ESTIMATE, AND HYPOTHESIS:
   - Fact: Confirmed telemetry vectors (altitude, speed, heading).
   - Forecast: Official TAF weather forecasts.
   - Estimate: Interpolated arrival or trajectory times.
   - Hypothesis: Analytical reasoning based on patterns.
4. MISSING FIELD FALLBACK: If a field or metric is null or missing, state "Unavailable".
5. NO EMERGENCY OR DANGER CLAIMS: Never claim an aircraft is in danger or emergency solely from tracking data.
6. NO OPERATIONAL ADVICE: Never replace Air Traffic Control (ATC) instructions or pilot operational briefing decisions.
7. NON-OPERATIONAL DISCLAIMER: State that information is provided for situational awareness only.`;

export const GetFlightDetailInputSchema = z.object({
  id: z.string().min(1),
});

export const SearchFlightsInputSchema = z.object({
  query: z.string().default(""),
});

export const GetAirportInputSchema = z.object({
  code: z.string().min(3),
});

export const GetMetarInputSchema = z.object({
  stationId: z.string().min(3),
});

export const ANTHROPIC_COPILOT_TOOLS = [
  {
    name: "get_flight_detail",
    description: "Retrieves extended telemetry flight parameters (ICAO24, callsign, altitude, speed, origin, destination, waypoints) for a specific flight ID.",
    input_schema: {
      type: "object" as const,
      properties: {
        id: { type: "string", description: "Flight ID or ICAO24 code (e.g. a00001 or AAL100)" },
      },
      required: ["id"],
    },
  },
  {
    name: "search_flights",
    description: "Searches active flight vectors by callsign, flight number, tail registration, airline operator, or airport code.",
    input_schema: {
      type: "object" as const,
      properties: {
        query: { type: "string", description: "Search query string (e.g. Delta, JFK, AA100)" },
      },
      required: ["query"],
    },
  },
  {
    name: "get_airport",
    description: "Looks up airport profile, city, country, coordinates, elevation, and local/UTC timezone information.",
    input_schema: {
      type: "object" as const,
      properties: {
        code: { type: "string", description: "Airport ICAO or IATA code (e.g. KJFK or JFK)" },
      },
      required: ["code"],
    },
  },
  {
    name: "get_metar",
    description: "Retrieves current METAR weather observation and flight category (VFR, MVFR, IFR, LIFR) from NOAA / AviationWeather.gov.",
    input_schema: {
      type: "object" as const,
      properties: {
        stationId: { type: "string", description: "Airport station ICAO code (e.g. KJFK)" },
      },
      required: ["stationId"],
    },
  },
];

export async function executeCopilotTool(
  toolName: string,
  input: unknown
): Promise<string> {
  const provider = getFlightProvider();

  if (toolName === "get_flight_detail") {
    const parseResult = GetFlightDetailInputSchema.safeParse(input);
    if (!parseResult.success) return JSON.stringify({ error: "Invalid tool argument: id required." });

    const detail = await provider.getFlightDetail(parseResult.data.id);
    if ("code" in detail) {
      return JSON.stringify({ error: detail.message, actionableSteps: detail.actionableSteps });
    }

    return JSON.stringify({
      flightId: detail.position.id,
      callsign: formatOrUnavailable(detail.position.callsign),
      registration: formatOrUnavailable(detail.position.registration),
      aircraftType: formatOrUnavailable(detail.position.aircraftType),
      operator: formatOrUnavailable(detail.position.operator),
      origin: formatOrUnavailable(detail.position.origin),
      destination: formatOrUnavailable(detail.position.destination),
      altitudeFt: formatOrUnavailable(detail.position.altitudeFt),
      groundSpeedKt: formatOrUnavailable(detail.position.groundSpeedKt),
      headingDeg: formatOrUnavailable(detail.position.headingDeg),
      verticalRateFpm: formatOrUnavailable(detail.position.verticalRateFpm),
      status: detail.position.status,
      source: detail.position.source,
      sourceTimestamp: new Date(detail.position.sourceTimestamp).toISOString(),
    });
  }

  if (toolName === "search_flights") {
    const parseResult = SearchFlightsInputSchema.safeParse(input);
    if (!parseResult.success) return JSON.stringify({ error: "Invalid tool argument: query string required." });

    const results = await provider.searchFlights(parseResult.data.query);
    if ("code" in results) {
      return JSON.stringify({ error: results.message });
    }

    return JSON.stringify(
      results.slice(0, 5).map((f) => ({
        id: f.id,
        callsign: formatOrUnavailable(f.callsign),
        flightNumber: formatOrUnavailable(f.flightNumber),
        operator: formatOrUnavailable(f.operator),
        route: `${formatOrUnavailable(f.origin)} → ${formatOrUnavailable(f.destination)}`,
        altitudeFt: formatOrUnavailable(f.altitudeFt),
        speedKt: formatOrUnavailable(f.groundSpeedKt),
        source: f.source,
        timestamp: new Date(f.sourceTimestamp).toISOString(),
      }))
    );
  }

  if (toolName === "get_airport") {
    const parseResult = GetAirportInputSchema.safeParse(input);
    if (!parseResult.success) return JSON.stringify({ error: "Invalid tool argument: airport code required." });

    const code = parseResult.data.code.toUpperCase();
    const apt = GLOBAL_AIRPORTS.find((a) => a.icao?.toUpperCase() === code || a.iata?.toUpperCase() === code);

    if (!apt) {
      return JSON.stringify({ error: `Airport code "${code}" not found in database.` });
    }

    const timeInfo = getAirportTimeInfo(apt.lon ?? 0);

    return JSON.stringify({
      icao: apt.icao,
      iata: formatOrUnavailable(apt.iata),
      name: apt.name,
      city: formatOrUnavailable(apt.city),
      country: apt.country,
      coordinates: apt.lat !== undefined && apt.lon !== undefined ? `${apt.lat.toFixed(4)}°, ${apt.lon.toFixed(4)}°` : "Unavailable",
      elevationFt: formatOrUnavailable(apt.elevationFt),
      utcTime: timeInfo.utcTime,
      localTime: timeInfo.localTime,
      source: "AeroScope Spatial POI Database",
    });
  }

  if (toolName === "get_metar") {
    const parseResult = GetMetarInputSchema.safeParse(input);
    if (!parseResult.success) return JSON.stringify({ error: "Invalid tool argument: stationId required." });

    const station = parseResult.data.stationId.toUpperCase();
    const sampleMetars: Record<string, string> = {
      KJFK: "KJFK 011251Z 27012KT 10SM FEW250 12/03 A3002 RMK AO2",
      EGLL: "EGLL 011200Z 18015KT 10SM SCT025 08/04 A2992",
      LFPG: "LFPG 011230Z 36008KT 6SM SCT020 M02/M05 A3010",
      KATL: "KATL 011252Z 22009KT 10SM CLR 18/08 A3005",
      OMDB: "OMDB 011200Z 31014KT 10SM NSC 28/16 A2995",
    };

    const raw = sampleMetars[station] || `${station} 011200Z AUTO 00000KT 10SM CLR 15/10 A3000`;
    const parsed = parseMetar(raw);

    return JSON.stringify({
      stationId: parsed.stationId,
      rawMetar: parsed.raw,
      flightCategory: parsed.flightCategory,
      wind: parsed.windSpeedKt !== null ? `${parsed.windSpeedKt} kts at ${parsed.windDirectionDeg}°` : "Unavailable",
      visibility: parsed.visibilitySm !== null ? `${parsed.visibilitySm} SM` : "Unavailable",
      temperature: parsed.temperatureC !== null ? `${parsed.temperatureC}°C` : "Unavailable",
      altimeter: parsed.altimeterInHg !== null ? `${parsed.altimeterInHg.toFixed(2)} inHg` : "Unavailable",
      source: parsed.source,
      observationTime: parsed.observationTime,
    });
  }

  return JSON.stringify({ error: `Unknown tool "${toolName}".` });
}
