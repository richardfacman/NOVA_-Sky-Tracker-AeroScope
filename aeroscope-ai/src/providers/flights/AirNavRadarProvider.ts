import {
  AircraftPosition,
  AircraftPositionSchema,
  BoundingBox,
  FlightDetail,
  ProviderError,
  ProviderStatus,
} from "@/types";
import { FlightProvider } from "./FlightProvider";
import { MemoryCache } from "@/lib/cache/memoryCache";

export interface AirNavTelemetryStats {
  requestCount: number;
  errorCount: number;
  lastSuccessTime: number | null;
  lastErrorType: string | null;
}

export interface AirNavProviderConfig {
  apiKey?: string;
  baseUrl?: string;
  cacheTtlMs?: number;
  timeoutMs?: number;
  maxRetries?: number;
}

export class AirNavRadarProvider implements FlightProvider {
  private apiKey: string | null;
  private baseUrl: string;
  private cacheTtlMs: number;
  private timeoutMs: number;
  private maxRetries: number;
  private cache = new MemoryCache<unknown>();

  private stats: AirNavTelemetryStats = {
    requestCount: 0,
    errorCount: 0,
    lastSuccessTime: null,
    lastErrorType: null,
  };

  constructor(config: AirNavProviderConfig = {}) {
    this.apiKey =
      config.apiKey ||
      process.env.AIRNAV_API_KEY ||
      process.env.AIRNAV_RADAR_API_KEY ||
      null;
    this.baseUrl = (
      config.baseUrl ||
      process.env.AIRNAV_BASE_URL ||
      "https://api.airnavradar.com/v1"
    ).replace(/\/$/, "");
    this.cacheTtlMs = config.cacheTtlMs ?? 15000; // 15s default
    this.timeoutMs = config.timeoutMs ?? 10000; // 10s default
    this.maxRetries = config.maxRetries ?? 2; // 2 retries
  }

  private getMissingCredentialsError(): ProviderError {
    return {
      code: "MISSING_CREDENTIALS",
      message:
        "AirNav Radar API key missing in environment variables.",
      actionableSteps: [
        "Add AIRNAV_API_KEY=your_key_here to .env.local",
        "Restart the Next.js development server.",
      ],
    };
  }

  private async fetchWithRetry<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<T | ProviderError> {
    if (!this.apiKey) {
      this.recordError("MISSING_CREDENTIALS");
      return this.getMissingCredentialsError();
    }

    const url = `${this.baseUrl}${endpoint}`;
    const headers = {
      "Accept": "application/json",
      "X-API-Key": this.apiKey,
      ...options.headers,
    };

    let attempt = 0;
    while (attempt <= this.maxRetries) {
      attempt++;
      this.stats.requestCount++;

      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), this.timeoutMs);

      try {
        const response = await fetch(url, {
          ...options,
          headers,
          signal: controller.signal,
        });

        clearTimeout(timeoutId);

        // Handle Status Codes
        if (response.ok) {
          const data = (await response.json()) as T;
          this.stats.lastSuccessTime = Date.now();
          return data;
        }

        if (response.status === 401) {
          this.recordError("401_UNAUTHORIZED");
          return {
            code: "MISSING_CREDENTIALS",
            message: "AirNav Radar API key is invalid or unauthorized.",
            actionableSteps: [
              "Verify AIRNAV_API_KEY in .env.local",
              "Check subscription status on AirNav portal.",
            ],
          };
        }

        if (response.status === 403) {
          this.recordError("403_FORBIDDEN");
          return {
            code: "MISSING_CREDENTIALS",
            message: "AirNav Radar access forbidden. Insufficient tier permissions.",
            actionableSteps: [
              "Upgrade AirNav Radar API subscription plan.",
            ],
          };
        }

        if (response.status === 429) {
          this.recordError("429_RATE_LIMITED");
          const retryAfterHeader = response.headers.get("Retry-After");
          const retryAfterSec = retryAfterHeader ? parseInt(retryAfterHeader, 10) || 30 : 30;

          return {
            code: "RATE_LIMITED",
            message: `AirNav Radar rate limit exceeded. Retry after ${retryAfterSec} seconds.`,
            actionableSteps: [
              `Wait ${retryAfterSec}s before retrying request.`,
              "Increase in-memory cache TTL to reduce API frequency.",
            ],
          };
        }

        // 5xx Server Errors -> Retry if attempts remain
        if (response.status >= 500 && response.status < 600) {
          if (attempt <= this.maxRetries) {
            await new Promise((res) => setTimeout(res, attempt * 100)); // Backoff
            continue;
          }
          this.recordError(`HTTP_${response.status}`);
          return {
            code: "NETWORK_ERROR",
            message: `AirNav Radar server error (${response.status}). Max retries exceeded.`,
          };
        }

        this.recordError(`HTTP_${response.status}`);
        return {
          code: "NETWORK_ERROR",
          message: `AirNav Radar API returned unexpected status ${response.status}.`,
        };
      } catch (err: unknown) {
        clearTimeout(timeoutId);

        const isAbort = err instanceof Error && err.name === "AbortError";
        if (isAbort) {
          if (attempt <= this.maxRetries) {
            await new Promise((res) => setTimeout(res, attempt * 100));
            continue;
          }
          this.recordError("REQUEST_TIMEOUT");
          return {
            code: "NETWORK_ERROR",
            message: `AirNav Radar request timed out after ${this.timeoutMs}ms.`,
          };
        }

        if (attempt <= this.maxRetries) {
          await new Promise((res) => setTimeout(res, attempt * 100));
          continue;
        }

        this.recordError("FETCH_NETWORK_ERROR");
        return {
          code: "NETWORK_ERROR",
          message: "Network failure while connecting to AirNav Radar API.",
        };
      }
    }

    this.recordError("MAX_RETRIES_EXCEEDED");
    return {
      code: "NETWORK_ERROR",
      message: "AirNav Radar service unavailable after maximum retries.",
    };
  }

  private recordError(type: string): void {
    this.stats.errorCount++;
    this.stats.lastErrorType = type;
  }

  async getLiveInViewport(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    return this.getFlightsInBounds(bbox);
  }

  async getFlightsInBounds(
    bbox: BoundingBox
  ): Promise<AircraftPosition[] | ProviderError> {
    const cacheKey = `bounds:${bbox.minLat.toFixed(2)},${bbox.maxLat.toFixed(2)},${bbox.minLon.toFixed(2)},${bbox.maxLon.toFixed(2)}`;
    const cached = this.cache.get(cacheKey) as AircraftPosition[] | null;
    if (cached) {
      return cached;
    }

    const endpoint = `/flights/bounds?minLat=${bbox.minLat}&maxLat=${bbox.maxLat}&minLon=${bbox.minLon}&maxLon=${bbox.maxLon}`;
    const raw = await this.fetchWithRetry<unknown[]>(endpoint);

    if (!Array.isArray(raw)) {
      return raw as ProviderError; // Return ProviderError directly
    }

    const mapped = raw.map((item) => this.mapToAircraftPosition(item));
    this.cache.set(cacheKey, mapped, this.cacheTtlMs);
    return mapped;
  }

  async searchFlights(
    query: string
  ): Promise<AircraftPosition[] | ProviderError> {
    const q = query.trim().toLowerCase();
    const cacheKey = `search:${q}`;
    const cached = this.cache.get(cacheKey) as AircraftPosition[] | null;
    if (cached) return cached;

    const endpoint = `/flights/search?q=${encodeURIComponent(q)}`;
    const raw = await this.fetchWithRetry<unknown[]>(endpoint);

    if (!Array.isArray(raw)) {
      return raw as ProviderError;
    }

    const mapped = raw.map((item) => this.mapToAircraftPosition(item));
    this.cache.set(cacheKey, mapped, this.cacheTtlMs);
    return mapped;
  }

  async getFlightDetail(
    id: string
  ): Promise<FlightDetail | ProviderError> {
    const cacheKey = `detail:${id}`;
    const cached = this.cache.get(cacheKey) as FlightDetail | null;
    if (cached) return cached;

    const endpoint = `/flights/${encodeURIComponent(id)}`;
    const raw = await this.fetchWithRetry<Record<string, unknown>>(endpoint);

    if ("code" in (raw as Record<string, unknown>) && "message" in (raw as Record<string, unknown>)) {
      return raw as ProviderError;
    }

    const mapped = this.mapToFlightDetail(raw as Record<string, unknown>);
    this.cache.set(cacheKey, mapped, this.cacheTtlMs);
    return mapped;
  }

  async getStatus(): Promise<ProviderStatus> {
    const isHealthy = Boolean(this.apiKey) && (this.stats.errorCount === 0 || (this.stats.lastSuccessTime ?? 0) > Date.now() - 60000);

    return {
      providerName: "AirNavRadarProvider",
      mode: "live",
      isHealthy,
      message: this.apiKey
        ? `AirNav Radar API active. ${this.stats.requestCount} requests processed (${this.stats.errorCount} errors).`
        : "AirNav Radar API key missing in server environment variables.",
      lastSync: this.stats.lastSuccessTime || undefined,
    };
  }

  public getStats(): AirNavTelemetryStats {
    return { ...this.stats };
  }

  private mapToAircraftPosition(raw: unknown): AircraftPosition {
    const r = (typeof raw === "object" && raw !== null ? raw : {}) as Record<string, unknown>;

    const mapped = {
      id: String(r.id || r.icao24 || r.hex || "unknown"),
      callsign: r.callsign ? String(r.callsign).trim() : null,
      flightNumber: r.flightNumber || r.flight || r.fn ? String(r.flightNumber || r.flight || r.fn) : null,
      registration: r.registration || r.reg ? String(r.registration || r.reg) : null,
      aircraftType: r.aircraftType || r.type || r.actype ? String(r.aircraftType || r.type || r.actype) : null,
      operator: r.operator || r.airline ? String(r.operator || r.airline) : null,
      origin: r.origin || r.dep ? String(r.origin || r.dep) : null,
      destination: r.destination || r.arr ? String(r.destination || r.arr) : null,
      lat: typeof r.lat === "number" ? r.lat : typeof r.latitude === "number" ? r.latitude : null,
      lon: typeof r.lon === "number" ? r.lon : typeof r.longitude === "number" ? r.longitude : null,
      altitudeFt: typeof r.altitudeFt === "number" ? r.altitudeFt : typeof r.alt === "number" ? r.alt : null,
      groundSpeedKt: typeof r.groundSpeedKt === "number" ? r.groundSpeedKt : typeof r.spd === "number" ? r.spd : null,
      headingDeg: typeof r.headingDeg === "number" ? r.headingDeg : typeof r.track === "number" ? r.track : null,
      verticalRateFpm: typeof r.verticalRateFpm === "number" ? r.verticalRateFpm : typeof r.vrate === "number" ? r.vrate : null,
      status: "EN_ROUTE" as const,
      lastUpdate: typeof r.lastUpdate === "number" ? r.lastUpdate : Date.now(),
      source: "LIVE" as const,
      sourceTimestamp: typeof r.sourceTimestamp === "number" ? r.sourceTimestamp : Date.now(),
    };

    return AircraftPositionSchema.parse(mapped);
  }

  private mapToFlightDetail(raw: Record<string, unknown>): FlightDetail {
    const pos = this.mapToAircraftPosition(raw.position || raw);

    return {
      position: pos,
      squawk: raw.squawk ? String(raw.squawk) : null,
      originAirport: pos.origin
        ? {
            id: pos.origin,
            source: pos.source,
            sourceTimestamp: pos.sourceTimestamp,
            icao: pos.origin,
            iata: pos.origin,
            name: `${pos.origin} Airport`,
            city: pos.origin,
            country: "Unknown",
            lat: pos.lat ?? 0,
            lon: pos.lon ?? 0,
            elevationFt: null,
          }
        : null,
      destinationAirport: pos.destination
        ? {
            id: pos.destination,
            source: pos.source,
            sourceTimestamp: pos.sourceTimestamp,
            icao: pos.destination,
            iata: pos.destination,
            name: `${pos.destination} Airport`,
            city: pos.destination,
            country: "Unknown",
            lat: pos.lat ?? 0,
            lon: pos.lon ?? 0,
            elevationFt: null,
          }
        : null,
      routeWaypoints: Array.isArray(raw.routeWaypoints)
        ? (raw.routeWaypoints as Array<{ lat: number; lon: number; name?: string }>)
        : [],
      departureTime: typeof raw.departureTime === "number" ? raw.departureTime : null,
      estimatedArrivalTime: typeof raw.estimatedArrivalTime === "number" ? raw.estimatedArrivalTime : null,
    };
  }
}
