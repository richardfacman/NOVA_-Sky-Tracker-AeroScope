import { ProviderError, ProviderStatus } from "@/types";

export interface PlaybackWaypoint {
  timestamp: number;
  lat: number;
  lon: number;
  altitudeFt: number;
  groundSpeedKt: number;
  headingDeg: number;
  verticalRateFpm: number;
}

export interface HistoricalFlightTrack {
  flightId: string;
  callsign: string;
  aircraftType: string;
  origin: string;
  destination: string;
  startTime: number;
  endTime: number;
  waypoints: PlaybackWaypoint[];
  isSimulated: boolean;
}

export interface HistoricalProvider {
  isHistoricalSupported(): boolean;
  getHistoricalTrack(
    flightId: string,
    startTime: number,
    endTime: number
  ): Promise<HistoricalFlightTrack | ProviderError>;
  getStatus(): Promise<ProviderStatus>;
}
