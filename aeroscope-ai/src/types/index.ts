import { z } from "zod";

export const BoundingBoxSchema = z.object({
  minLat: z.number().min(-90).max(90),
  maxLat: z.number().min(-90).max(90),
  minLon: z.number().min(-180).max(180),
  maxLon: z.number().min(-180).max(180),
});
export type BoundingBox = z.infer<typeof BoundingBoxSchema>;

export const FlightStatusSchema = z.enum([
  "EN_ROUTE",
  "SCHEDULED",
  "DEPARTED",
  "LANDED",
  "CANCELLED",
  "UNKNOWN",
]);
export type FlightStatus = z.infer<typeof FlightStatusSchema>;

export const AircraftPositionSchema = z.object({
  id: z.string().min(1), // ICAO24 code
  source: z.enum(["LIVE", "DEMO", "STALE"]),
  sourceTimestamp: z.number(), // timestamp ms
  lastUpdate: z.number().optional(), // timestamp ms
  callsign: z.string().nullable().optional(),
  flightNumber: z.string().nullable().optional(),
  registration: z.string().nullable().optional(),
  aircraftType: z.string().nullable().optional(),
  operator: z.string().nullable().optional(),
  origin: z.string().nullable().optional(),
  destination: z.string().nullable().optional(),
  lat: z.number().min(-90).max(90).nullable().optional(),
  lon: z.number().min(-180).max(180).nullable().optional(),
  altitudeFt: z.number().nullable().optional(),
  groundSpeedKt: z.number().nullable().optional(),
  headingDeg: z.number().min(0).max(360).nullable().optional(),
  verticalRateFpm: z.number().nullable().optional(),
  status: FlightStatusSchema.default("UNKNOWN").optional(),
});
export type AircraftPosition = z.infer<typeof AircraftPositionSchema>;

export const FlightSchema = z.object({
  id: z.string().min(1),
  source: z.enum(["LIVE", "DEMO", "STALE"]),
  sourceTimestamp: z.number(),
  callsign: z.string().nullable().optional(),
  flightNumber: z.string().nullable().optional(),
  origin: z.string().nullable().optional(),
  destination: z.string().nullable().optional(),
  status: FlightStatusSchema.default("UNKNOWN").optional(),
  position: AircraftPositionSchema.optional(),
});
export type Flight = z.infer<typeof FlightSchema>;

export const AirportSchema = z.object({
  id: z.string().optional(),
  source: z.enum(["LIVE", "DEMO", "STALE"]).optional().default("DEMO"),
  sourceTimestamp: z.number().optional().default(() => Date.now()),
  icao: z.string().optional(),
  iata: z.string().nullable().optional(),
  name: z.string().optional(),
  city: z.string().nullable().optional(),
  country: z.string().optional(),
  lat: z.number().min(-90).max(90).optional(),
  lon: z.number().min(-180).max(180).optional(),
  elevationFt: z.number().nullable().optional(),
});
export type Airport = z.infer<typeof AirportSchema>;

export const AircraftSchema = z.object({
  id: z.string().optional(),
  source: z.enum(["LIVE", "DEMO", "STALE"]).optional().default("DEMO"),
  sourceTimestamp: z.number().optional().default(() => Date.now()),
  registration: z.string().nullable().optional(),
  aircraftType: z.string().nullable().optional(),
  operator: z.string().nullable().optional(),
  serialNumber: z.string().nullable().optional(),
});
export type Aircraft = z.infer<typeof AircraftSchema>;

export const ProviderStatusSchema = z.object({
  providerName: z.string(),
  mode: z.enum(["demo", "live"]),
  isHealthy: z.boolean(),
  message: z.string(),
  lastSync: z.number().optional(),
});
export type ProviderStatus = z.infer<typeof ProviderStatusSchema>;

export const FlightDetailSchema = z.object({
  position: AircraftPositionSchema,
  squawk: z.string().nullable().optional(),
  originAirport: AirportSchema.nullable().optional(),
  destinationAirport: AirportSchema.nullable().optional(),
  routeWaypoints: z.array(
    z.object({
      lat: z.number(),
      lon: z.number(),
      name: z.string().optional(),
    })
  ).default([]),
  departureTime: z.number().nullable().optional(),
  estimatedArrivalTime: z.number().nullable().optional(),
});
export type FlightDetail = z.infer<typeof FlightDetailSchema>;

export interface ProviderError {
  code: "MISSING_CREDENTIALS" | "RATE_LIMITED" | "NETWORK_ERROR" | "INVALID_BOUNDS" | "NOT_FOUND";
  message: string;
  actionableSteps?: string[];
}

export function isProviderError(obj: unknown): obj is ProviderError {
  return (
    typeof obj === "object" &&
    obj !== null &&
    "code" in obj &&
    "message" in obj
  );
}
