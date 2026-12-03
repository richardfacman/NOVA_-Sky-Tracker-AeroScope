import { FlightProvider } from "./FlightProvider";
import { FixtureProvider } from "./FixtureProvider";
import { AirNavRadarProvider } from "./AirNavRadarProvider";
import { LiveFlightProvider } from "./LiveFlightProvider";

let cachedProvider: FlightProvider | null = null;

export function getFlightProvider(): FlightProvider {
  if (cachedProvider) return cachedProvider;

  const dataMode = process.env.AEROSCOPE_DATA_MODE;
  const airnavApiKey = process.env.AIRNAV_API_KEY;

  if (dataMode === "live") {
    if (airnavApiKey) {
      cachedProvider = new AirNavRadarProvider();
    } else {
      cachedProvider = new LiveFlightProvider();
    }
  } else {
    cachedProvider = new FixtureProvider();
  }

  return cachedProvider;
}

export function resetFlightProvider(): void {
  cachedProvider = null;
}
