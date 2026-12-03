import { z } from "zod";
import { formatOrUnavailable } from "./utils";

export const FlightPositionSchema = z.object({
  icao24: z.string().min(1),
  callsign: z.string().nullable().optional(),
  originCountry: z.string().nullable().optional(),
  longitude: z.number().min(-180).max(180).nullable().optional(),
  latitude: z.number().min(-90).max(90).nullable().optional(),
  baroAltitude: z.number().nullable().optional(), // meters
  geoAltitude: z.number().nullable().optional(), // meters
  velocity: z.number().nullable().optional(), // m/s
  trueTrack: z.number().min(0).max(360).nullable().optional(), // degrees
  verticalRate: z.number().nullable().optional(), // m/s
  squawk: z.string().nullable().optional(),
  isDemoData: z.boolean().default(false),
});

export type FlightPosition = z.infer<typeof FlightPositionSchema>;

export interface FormattedFlightDetails {
  icao24: string;
  callsign: string;
  originCountry: string;
  altitude: string;
  speed: string;
  heading: string;
  squawk: string;
  isDemo: boolean;
}

export function formatFlightDetails(flight: FlightPosition): FormattedFlightDetails {
  return {
    icao24: flight.icao24,
    callsign: formatOrUnavailable(flight.callsign?.trim()),
    originCountry: formatOrUnavailable(flight.originCountry),
    altitude: formatOrUnavailable(flight.baroAltitude, (m) => `${Math.round(m * 3.28084)} ft`),
    speed: formatOrUnavailable(flight.velocity, (ms) => `${Math.round(ms * 1.94384)} kts`),
    heading: formatOrUnavailable(flight.trueTrack, (deg) => `${Math.round(deg)}°`),
    squawk: formatOrUnavailable(flight.squawk),
    isDemo: flight.isDemoData,
  };
}
