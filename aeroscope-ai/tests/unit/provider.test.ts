import { describe, it, expect, beforeEach, afterEach } from "vitest";
import {
  AircraftPositionSchema,
  FlightSchema,
  AirportSchema,
  AircraftSchema,
  ProviderStatusSchema,
} from "@/types";
import { FixtureProvider } from "@/providers/flights/FixtureProvider";
import { getFlightProvider, resetFlightProvider } from "@/providers/flights/providerFactory";

describe("PART 3 - Provider Architecture & Schema Unit Tests", () => {
  const originalEnv = process.env;

  beforeEach(() => {
    process.env = { ...originalEnv };
    resetFlightProvider();
  });

  afterEach(() => {
    process.env = originalEnv;
    resetFlightProvider();
  });

  it("1. AircraftPositionSchema: Validates required id/source/sourceTimestamp and optional fields", () => {
    const valid = AircraftPositionSchema.parse({
      id: "a00001",
      source: "DEMO",
      sourceTimestamp: 1740800000000,
      callsign: "AAL100",
      lat: 40.6413,
      lon: -73.7781,
    });

    expect(valid.id).toBe("a00001");
    expect(valid.source).toBe("DEMO");
    expect(valid.sourceTimestamp).toBe(1740800000000);
    expect(valid.callsign).toBe("AAL100");
  });

  it("2. FlightSchema & AirportSchema: Parses typed records correctly", () => {
    const flight = FlightSchema.parse({
      id: "fl001",
      source: "LIVE",
      sourceTimestamp: Date.now(),
      callsign: "DAL220",
    });
    expect(flight.callsign).toBe("DAL220");

    const airport = AirportSchema.parse({
      id: "KJFK",
      icao: "KJFK",
      iata: "JFK",
      name: "John F. Kennedy Intl",
      country: "US",
    });
    expect(airport.iata).toBe("JFK");
  });

  it("3. AircraftSchema & ProviderStatusSchema: Parses registration and provider health status", () => {
    const aircraft = AircraftSchema.parse({
      id: "N787AA",
      registration: "N787AA",
      aircraftType: "B788",
    });
    expect(aircraft.aircraftType).toBe("B788");

    const status = ProviderStatusSchema.parse({
      providerName: "FixtureProvider",
      mode: "demo",
      isHealthy: true,
      message: "Healthy demo mode",
    });
    expect(status.mode).toBe("demo");
  });

  it("4. FixtureProvider: Returns records marked 'DEMO' and supports bounding box filtering", async () => {
    const provider = new FixtureProvider();
    const status = await provider.getStatus();
    expect(status.mode).toBe("demo");

    const flights = await provider.getLiveInViewport({
      minLat: 30,
      maxLat: 50,
      minLon: -90,
      maxLon: -60,
    });

    expect(Array.isArray(flights)).toBe(true);
    if (Array.isArray(flights)) {
      expect(flights.length).toBeGreaterThan(0);
      expect(flights[0].source).toBe("DEMO");
    }
  });

  it("5. providerFactory: Selects FixtureProvider when API key is missing", () => {
    delete process.env.AIRNAV_API_KEY;
    process.env.AEROSCOPE_DATA_MODE = "demo";

    const provider = getFlightProvider();
    expect(provider.constructor.name).toBe("FixtureProvider");
  });

  it("6. providerFactory: Selects AirNavRadarProvider when AEROSCOPE_DATA_MODE='live' and key exists", () => {
    process.env.AEROSCOPE_DATA_MODE = "live";
    process.env.AIRNAV_API_KEY = "test_secret_airnav_key";

    const provider = getFlightProvider();
    expect(provider.constructor.name).toBe("AirNavRadarProvider");
  });
});
