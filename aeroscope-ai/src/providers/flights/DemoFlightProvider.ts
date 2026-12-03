import {
  AircraftPosition,
  AircraftPositionSchema,
  BoundingBox,
  FlightDetail,
  ProviderError,
  ProviderStatus,
} from "@/types";
import { FlightProvider } from "./FlightProvider";
import seedData from "../../../database/seed/demo-flights.json";

export class DemoFlightProvider implements FlightProvider {
  private flights: AircraftPosition[];

  constructor() {
    // Parse seed fixtures and ensure source is DEMO
    this.flights = seedData.map((item) => {
      const parsed = AircraftPositionSchema.parse(item);
      return {
        ...parsed,
        source: "DEMO" as const,
      };
    });
  }

  async getLiveInViewport(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    return this.getFlightsInBounds(bbox);
  }

  async getFlightsInBounds(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    const { minLat, maxLat, minLon, maxLon } = bbox;

    const filtered = this.flights.filter((f) => {
      if (f.lat === null || f.lat === undefined || f.lon === null || f.lon === undefined) return true;
      return (
        f.lat >= minLat &&
        f.lat <= maxLat &&
        f.lon >= minLon &&
        f.lon <= maxLon
      );
    });

    return filtered;
  }

  async searchFlights(
    query: string
  ): Promise<AircraftPosition[] | ProviderError> {
    const q = query.trim().toLowerCase();
    if (!q) return this.flights;

    return this.flights.filter((f) => {
      return (
        f.id.toLowerCase().includes(q) ||
        (f.callsign && f.callsign.toLowerCase().includes(q)) ||
        (f.flightNumber && f.flightNumber.toLowerCase().includes(q)) ||
        (f.registration && f.registration.toLowerCase().includes(q)) ||
        (f.operator && f.operator.toLowerCase().includes(q)) ||
        (f.origin && f.origin.toLowerCase().includes(q)) ||
        (f.destination && f.destination.toLowerCase().includes(q))
      );
    });
  }

  async getFlightDetail(id: string): Promise<FlightDetail | ProviderError> {
    const flight = this.flights.find(
      (f) => f.id.toLowerCase() === id.toLowerCase()
    );

    if (!flight) {
      return {
        code: "NOT_FOUND",
        message: `Flight ID "${id}" not found in demo dataset.`,
        actionableSteps: [
          "Check the flight ID or ICAO24 code.",
          "Use searchFlights() to browse available demo aircraft.",
        ],
      };
    }

    return {
      position: flight,
      squawk: "7000",
      originAirport: flight.origin
        ? {
            id: flight.origin,
            source: "DEMO" as const,
            sourceTimestamp: flight.sourceTimestamp,
            icao: flight.origin,
            iata: flight.origin,
            name: `${flight.origin} International Airport`,
            city: flight.origin,
            country: "United States",
            lat: flight.lat ?? 0,
            lon: flight.lon ?? 0,
            elevationFt: 120,
          }
        : null,
      destinationAirport: flight.destination
        ? {
            id: flight.destination,
            source: "DEMO" as const,
            sourceTimestamp: flight.sourceTimestamp,
            icao: flight.destination,
            iata: flight.destination,
            name: `${flight.destination} International Airport`,
            city: flight.destination,
            country: "Destination Country",
            lat: (flight.lat ?? 0) + 10,
            lon: (flight.lon ?? 0) + 10,
            elevationFt: 250,
          }
        : null,
      routeWaypoints: [
        { lat: flight.lat ?? 0, lon: flight.lon ?? 0, name: "DEPARTURE" },
        { lat: (flight.lat ?? 0) + 5, lon: (flight.lon ?? 0) + 5, name: "FIX_A" },
      ],
      departureTime: (flight.lastUpdate ?? flight.sourceTimestamp) - 3600000,
      estimatedArrivalTime: (flight.lastUpdate ?? flight.sourceTimestamp) + 14400000,
    };
  }

  async getStatus(): Promise<ProviderStatus> {
    return {
      providerName: "DemoFlightProvider",
      mode: "demo",
      isHealthy: true,
      message: "Operating in DEMO mode with simulated fixtures dataset.",
      lastSync: Date.now(),
    };
  }
}
