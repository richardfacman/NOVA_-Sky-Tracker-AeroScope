import { describe, it, expect } from "vitest";
import {
  aggregateHourlyTraffic,
  aggregateAirportMovements,
  aggregateRouteFrequency,
  aggregateAirlineDistribution,
} from "@/lib/analyticsAggregator";
import { AircraftPosition } from "@/types";

describe("Analytics Lab Data Aggregation Unit Tests", () => {
  const mockFlights: AircraftPosition[] = [
    {
      id: "a1",
      callsign: "AAL100",
      flightNumber: "AA100",
      registration: "N787AA",
      aircraftType: "B788",
      operator: "American Airlines",
      origin: "JFK",
      destination: "LHR",
      lat: 40.6,
      lon: -73.7,
      altitudeFt: 35000,
      groundSpeedKt: 485,
      headingDeg: 72,
      verticalRateFpm: 0,
      status: "EN_ROUTE",
      lastUpdate: new Date("2026-03-01T14:00:00Z").getTime(),
      source: "DEMO",
      sourceTimestamp: Date.now(),
    },
    {
      id: "a2",
      callsign: "AAL200",
      flightNumber: "AA200",
      registration: "N802AA",
      aircraftType: "B788",
      operator: "American Airlines",
      origin: "JFK",
      destination: "LHR",
      lat: 41.0,
      lon: -72.0,
      altitudeFt: 36000,
      groundSpeedKt: 490,
      headingDeg: 72,
      verticalRateFpm: 0,
      status: "EN_ROUTE",
      lastUpdate: new Date("2026-03-01T14:30:00Z").getTime(),
      source: "DEMO",
      sourceTimestamp: Date.now(),
    },
    {
      id: "a3",
      callsign: "DAL220",
      flightNumber: "DL220",
      registration: "N802DN",
      aircraftType: "A359",
      operator: "Delta Air Lines",
      origin: "ATL",
      destination: "CDG",
      lat: 33.6,
      lon: -84.4,
      altitudeFt: 38000,
      groundSpeedKt: 510,
      headingDeg: 55,
      verticalRateFpm: 0,
      status: "EN_ROUTE",
      lastUpdate: new Date("2026-03-01T15:00:00Z").getTime(),
      source: "DEMO",
      sourceTimestamp: Date.now(),
    },
  ];

  it("1. aggregateHourlyTraffic: Distributes flights into 24 hour buckets", () => {
    const hourly = aggregateHourlyTraffic(mockFlights);
    expect(hourly.length).toBe(24);

    const hour14 = hourly.find((h) => h.hour === "14:00");
    const hour15 = hourly.find((h) => h.hour === "15:00");

    expect(hour14?.flights).toBe(2);
    expect(hour15?.flights).toBe(1);
  });

  it("2. aggregateAirportMovements: Tabulates airport arrivals and departures", () => {
    const movements = aggregateAirportMovements(mockFlights);
    const jfk = movements.find((m) => m.airport === "JFK");
    const lhr = movements.find((m) => m.airport === "LHR");

    expect(jfk?.departures).toBe(2);
    expect(lhr?.arrivals).toBe(2);
  });

  it("3. aggregateRouteFrequency: Identifies top flight corridor counts", () => {
    const routes = aggregateRouteFrequency(mockFlights);
    expect(routes[0].route).toBe("JFK → LHR");
    expect(routes[0].count).toBe(2);
  });

  it("4. aggregateAirlineDistribution: Groups flights by carrier operator", () => {
    const airlines = aggregateAirlineDistribution(mockFlights);
    const aa = airlines.find((a) => a.airline === "American Airlines");
    const dl = airlines.find((a) => a.airline === "Delta Air Lines");

    expect(aa?.count).toBe(2);
    expect(dl?.count).toBe(1);
  });
});
