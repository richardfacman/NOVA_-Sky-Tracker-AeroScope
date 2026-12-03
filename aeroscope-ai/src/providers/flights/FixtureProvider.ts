import {
  AircraftPosition,
  BoundingBox,
  FlightDetail,
  ProviderError,
  ProviderStatus,
} from "@/types";
import { FlightProvider } from "./FlightProvider";
import demoFixtures from "../fixtures/demo-flights.json";

export class FixtureProvider implements FlightProvider {
  private flights: AircraftPosition[] = (demoFixtures as AircraftPosition[]).map((f) => ({
    ...f,
    source: "DEMO",
    sourceTimestamp: f.sourceTimestamp || Date.now(),
  }));

  async getLiveInViewport(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    return this.flights.filter((f) => {
      if (f.lat === null || f.lat === undefined || f.lon === null || f.lon === undefined) {
        return false;
      }
      return (
        f.lat >= bbox.minLat &&
        f.lat <= bbox.maxLat &&
        f.lon >= bbox.minLon &&
        f.lon <= bbox.maxLon
      );
    });
  }

  async getFlightsInBounds(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    return this.getLiveInViewport(bbox);
  }

  async searchFlights(
    query: string
  ): Promise<AircraftPosition[] | ProviderError> {
    if (!query.trim()) return this.flights;
    const q = query.toLowerCase().trim();
    return this.flights.filter((f) => {
      return (
        (f.callsign && f.callsign.toLowerCase().includes(q)) ||
        (f.flightNumber && f.flightNumber.toLowerCase().includes(q)) ||
        (f.registration && f.registration.toLowerCase().includes(q)) ||
        (f.operator && f.operator.toLowerCase().includes(q)) ||
        (f.origin && f.origin.toLowerCase().includes(q)) ||
        (f.destination && f.destination.toLowerCase().includes(q)) ||
        f.id.toLowerCase().includes(q)
      );
    });
  }

  async getFlightDetail(
    id: string
  ): Promise<FlightDetail | ProviderError> {
    const pos = this.flights.find(
      (f) => f.id.toLowerCase() === id.toLowerCase() || (f.callsign && f.callsign.toLowerCase() === id.toLowerCase())
    );

    if (!pos) {
      return {
        code: "NOT_FOUND",
        message: `Flight ID "${id}" not found in demo fixtures.`,
        actionableSteps: ["Verify the flight ID or callsign and try again."],
      };
    }

    return {
      position: pos,
      squawk: "7700",
      originAirport: null,
      destinationAirport: null,
      routeWaypoints: [
        { lat: pos.lat || 40.0, lon: pos.lon || -73.0, name: pos.origin || "START" },
        { lat: (pos.lat || 40.0) + 1, lon: (pos.lon || -73.0) + 1, name: pos.destination || "END" },
      ],
      departureTime: pos.lastUpdate ? pos.lastUpdate - 3600000 : Date.now() - 3600000,
      estimatedArrivalTime: pos.lastUpdate ? pos.lastUpdate + 14400000 : Date.now() + 14400000,
    };
  }

  async getStatus(): Promise<ProviderStatus> {
    return {
      providerName: "FixtureProvider",
      mode: "demo",
      isHealthy: true,
      message: "Operating in static fixture demo mode.",
      lastSync: Date.now(),
    };
  }
}
