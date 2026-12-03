import {
  AircraftPosition,
  BoundingBox,
  FlightDetail,
  ProviderError,
  ProviderStatus,
} from "@/types";

export interface FlightProvider {
  /**
   * Fetches active flight vectors within a geographic bounding box viewport.
   */
  getLiveInViewport(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError>;

  /**
   * Backward-compatible alias for getLiveInViewport.
   */
  getFlightsInBounds(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError>;

  /**
   * Searches active flight vectors by callsign, flight number, registration, or airport.
   */
  searchFlights(
    query: string
  ): Promise<AircraftPosition[] | ProviderError>;

  /**
   * Retrieves extended flight detail parameters by flight ID or ICAO24 hex code.
   */
  getFlightDetail(
    id: string
  ): Promise<FlightDetail | ProviderError>;

  /**
   * Retrieves operational health telemetry status of the provider.
   */
  getStatus(): Promise<ProviderStatus>;
}
