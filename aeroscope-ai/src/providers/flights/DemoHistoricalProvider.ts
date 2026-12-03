import { ProviderError, ProviderStatus } from "@/types";
import { HistoricalProvider, HistoricalFlightTrack, PlaybackWaypoint } from "./HistoricalProvider";

export class DemoHistoricalProvider implements HistoricalProvider {
  isHistoricalSupported(): boolean {
    // AirNav live historical API tier is unverified without paid enterprise credentials
    return false;
  }

  async getHistoricalTrack(
    flightId: string,
    startTime: number,
    endTime: number
  ): Promise<HistoricalFlightTrack | ProviderError> {
    const startMs = startTime || Date.now() - 7200000;
    const endMs = endTime || Date.now();
    const durationMs = Math.max(endMs - startMs, 3600000);
    const steps = 60; // 60 waypoints
    const stepMs = durationMs / steps;

    const waypoints: PlaybackWaypoint[] = [];
    const startLat = 40.6413; // JFK
    const startLon = -73.7781;
    const endLat = 51.47; // LHR
    const endLon = -0.4543;

    for (let i = 0; i <= steps; i++) {
      const progress = i / steps;
      const currentTs = startMs + i * stepMs;

      // Climb, cruise, and descent profile
      let alt = 35000;
      if (progress < 0.15) {
        alt = Math.round((progress / 0.15) * 35000);
      } else if (progress > 0.85) {
        alt = Math.round(((1 - progress) / 0.15) * 35000);
      }

      let speed = 480;
      if (progress < 0.1) speed = 250 + progress * 2000;
      if (progress > 0.9) speed = 180 + (1 - progress) * 3000;

      waypoints.push({
        timestamp: currentTs,
        lat: Number((startLat + (endLat - startLat) * progress).toFixed(4)),
        lon: Number((startLon + (endLon - startLon) * progress).toFixed(4)),
        altitudeFt: alt,
        groundSpeedKt: Math.round(speed),
        headingDeg: 72,
        verticalRateFpm: progress < 0.15 ? 1800 : progress > 0.85 ? -1500 : 0,
      });
    }

    return {
      flightId: flightId || "a00001",
      callsign: "AAL100",
      aircraftType: "B788",
      origin: "JFK",
      destination: "LHR",
      startTime: startMs,
      endTime: endMs,
      waypoints,
      isSimulated: true,
    };
  }

  async getStatus(): Promise<ProviderStatus> {
    return {
      providerName: "DemoHistoricalProvider",
      mode: "demo",
      isHealthy: true,
      message: "Historical flight trajectory playback operating in SIMULATED mode.",
    };
  }
}
