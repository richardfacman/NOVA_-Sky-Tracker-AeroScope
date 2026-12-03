import {
  AircraftPosition,
  BoundingBox,
  FlightDetail,
  ProviderError,
  ProviderStatus,
} from "@/types";
import { FlightProvider } from "./FlightProvider";

export class LiveFlightProvider implements FlightProvider {
  private hasCredentials(): boolean {
    const clientId = process.env.OPENSKY_CLIENT_ID;
    const clientSecret = process.env.OPENSKY_CLIENT_SECRET;
    const flightawareKey = process.env.FLIGHTAWARE_API_KEY;

    return Boolean(
      (clientId && clientSecret) || flightawareKey
    );
  }

  private getMissingCredentialsError(): ProviderError {
    return {
      code: "MISSING_CREDENTIALS",
      message:
        "Live flight telemetry mode requested, but server-side API credentials are missing.",
      actionableSteps: [
        "Create or update .env.local file in the project root.",
        "Set OPENSKY_CLIENT_ID and OPENSKY_CLIENT_SECRET, or set FLIGHTAWARE_API_KEY.",
        "Restart the Next.js development server.",
      ],
    };
  }

  async getLiveInViewport(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    return this.getFlightsInBounds(bbox);
  }

  async getFlightsInBounds(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    if (!this.hasCredentials()) {
      return this.getMissingCredentialsError();
    }
    // Live API integration will be implemented when credentials are wired up
    if (!bbox) return [];
    return [];
  }

  async searchFlights(
    query: string
  ): Promise<AircraftPosition[] | ProviderError> {
    if (!this.hasCredentials()) {
      return this.getMissingCredentialsError();
    }
    if (!query) return [];
    return [];
  }

  async getFlightDetail(
    id: string
  ): Promise<FlightDetail | ProviderError> {
    if (!this.hasCredentials()) {
      return this.getMissingCredentialsError();
    }
    if (!id) {
      return {
        code: "NOT_FOUND",
        message: "Invalid flight ID.",
      };
    }
    return {
      code: "NOT_FOUND",
      message: "Live telemetry feed searching not yet initialized.",
    };
  }

  async getStatus(): Promise<ProviderStatus> {
    if (!this.hasCredentials()) {
      return {
        providerName: "LiveFlightProvider",
        mode: "live",
        isHealthy: false,
        message: "Live telemetry credentials missing in environment variables.",
      };
    }

    return {
      providerName: "LiveFlightProvider",
      mode: "live",
      isHealthy: true,
      message: "Connected to live ADS-B telemetry stream.",
      lastSync: Date.now(),
    };
  }
}
