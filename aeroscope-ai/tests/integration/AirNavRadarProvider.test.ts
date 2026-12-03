import { describe, it, expect, beforeEach, afterEach, vi } from "vitest";
import { AirNavRadarProvider } from "@/providers/flights/AirNavRadarProvider";
import { isProviderError } from "@/types";

describe("AirNavRadarProvider Integration Tests (Mocked HTTP)", () => {
  const mockApiKey = "mock_airnav_api_key_12345";
  const mockBaseUrl = "https://mock.airnavradar.com/v1";

  const originalFetch = global.fetch;

  beforeEach(() => {
    vi.restoreAllMocks();
  });

  afterEach(() => {
    global.fetch = originalFetch;
  });

  it("1. SUCCESS: Fetches flights in bounds and maps normalized fields with source LIVE", async () => {
    const mockFlightsResponse = [
      {
        id: "a123b4",
        callsign: "AAL100",
        flightNumber: "AA100",
        registration: "N787AA",
        aircraftType: "B788",
        operator: "American Airlines",
        origin: "JFK",
        destination: "LHR",
        lat: 40.6413,
        lon: -73.7781,
        altitudeFt: 35000,
        groundSpeedKt: 485,
        headingDeg: 72,
        verticalRateFpm: 0,
        status: "EN_ROUTE",
        lastUpdate: 1740000000000,
        source: "LIVE",
        sourceTimestamp: 1740000000000,
      },
    ];

    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => mockFlightsResponse,
    } as Response);

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
    });

    const results = await provider.getFlightsInBounds({
      minLat: 40,
      maxLat: 41,
      minLon: -74,
      maxLon: -73,
    });

    expect(isProviderError(results)).toBe(false);
    if (!isProviderError(results)) {
      expect(results.length).toBe(1);
      expect(results[0].id).toBe("a123b4");
      expect(results[0].callsign).toBe("AAL100");
      expect(results[0].source).toBe("LIVE");
    }

    const status = await provider.getStatus();
    expect(status.isHealthy).toBe(true);
    expect(status.mode).toBe("live");
  });

  it("2. PARTIAL DATA: Missing optional fields become null without throwing", async () => {
    const mockPartialResponse = [
      {
        id: "b987c6",
        callsign: null,
        flightNumber: null,
        lat: 35.1234,
        lon: -80.5678,
      },
    ];

    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      status: 200,
      json: async () => mockPartialResponse,
    } as Response);

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
      cacheTtlMs: 0, // Disable cache for test
    });

    const results = await provider.getFlightsInBounds({
      minLat: 30,
      maxLat: 40,
      minLon: -85,
      maxLon: -75,
    });

    expect(isProviderError(results)).toBe(false);
    if (!isProviderError(results)) {
      expect(results[0].callsign).toBeNull();
      expect(results[0].flightNumber).toBeNull();
      expect(results[0].destination).toBeNull();
      expect(results[0].lat).toBe(35.1234);
    }
  });

  it("3. 401 UNAUTHORIZED: Handles invalid API key gracefully with actionable error", async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: false,
      status: 401,
      json: async () => ({ error: "Invalid API Key" }),
    } as Response);

    const provider = new AirNavRadarProvider({
      apiKey: "invalid_key",
      baseUrl: mockBaseUrl,
      cacheTtlMs: 0,
    });

    const results = await provider.getFlightsInBounds({
      minLat: 0,
      maxLat: 10,
      minLon: 0,
      maxLon: 10,
    });

    expect(isProviderError(results)).toBe(true);
    if (isProviderError(results)) {
      expect(results.code).toBe("MISSING_CREDENTIALS");
      expect(results.message).toContain("invalid or unauthorized");
      expect(results.actionableSteps).toBeDefined();
    }
  });

  it("4. 403 FORBIDDEN: Handles plan limitation gracefully", async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: false,
      status: 403,
      json: async () => ({ error: "Forbidden" }),
    } as Response);

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
      cacheTtlMs: 0,
    });

    const results = await provider.searchFlights("AAL");

    expect(isProviderError(results)).toBe(true);
    if (isProviderError(results)) {
      expect(results.code).toBe("MISSING_CREDENTIALS");
      expect(results.message).toContain("forbidden");
    }
  });

  it("5. 429 RATE LIMITED: Parses Retry-After header and returns RATE_LIMITED code", async () => {
    const headers = new Headers();
    headers.set("Retry-After", "45");

    global.fetch = vi.fn().mockResolvedValue({
      ok: false,
      status: 429,
      headers,
      json: async () => ({ error: "Rate limit exceeded" }),
    } as unknown as Response);

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
      cacheTtlMs: 0,
    });

    const results = await provider.getFlightDetail("a123b4");

    expect(isProviderError(results)).toBe(true);
    if (isProviderError(results)) {
      expect(results.code).toBe("RATE_LIMITED");
      expect(results.message).toContain("45 seconds");
      expect(results.actionableSteps).toBeDefined();
    }
  });

  it("6. TIMEOUT: Returns NETWORK_ERROR when request times out", async () => {
    global.fetch = vi.fn().mockImplementation(() => {
      return new Promise((_, reject) => {
        const err = new Error("The operation was aborted");
        err.name = "AbortError";
        setTimeout(() => reject(err), 50);
      });
    });

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
      timeoutMs: 20, // 20ms short timeout
      maxRetries: 0,
      cacheTtlMs: 0,
    });

    const results = await provider.getFlightsInBounds({
      minLat: 0,
      maxLat: 10,
      minLon: 0,
      maxLon: 10,
    });

    expect(isProviderError(results)).toBe(true);
    if (isProviderError(results)) {
      expect(results.code).toBe("NETWORK_ERROR");
      expect(results.message).toContain("timed out");
    }
  });

  it("7. 500 SERVER ERROR: Retries max 2 times before returning NETWORK_ERROR", async () => {
    let callCount = 0;
    global.fetch = vi.fn().mockImplementation(async () => {
      callCount++;
      return {
        ok: false,
        status: 500,
        json: async () => ({ error: "Internal Server Error" }),
      } as Response;
    });

    const provider = new AirNavRadarProvider({
      apiKey: mockApiKey,
      baseUrl: mockBaseUrl,
      maxRetries: 2,
      cacheTtlMs: 0,
    });

    const results = await provider.getFlightsInBounds({
      minLat: 0,
      maxLat: 10,
      minLon: 0,
      maxLon: 10,
    });

    expect(callCount).toBe(3); // Initial + 2 retries
    expect(isProviderError(results)).toBe(true);
    if (isProviderError(results)) {
      expect(results.code).toBe("NETWORK_ERROR");
      expect(results.message).toContain("Max retries exceeded");
    }
  });
});
