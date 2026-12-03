import { describe, it, expect, beforeEach, afterEach } from "vitest";
import { NextRequest } from "next/server";
import { GET as getLiveFlights } from "@/app/api/flights/live/route";
import { GET as getFlights } from "@/app/api/flights/route";
import { GET as searchFlights } from "@/app/api/flights/search/route";
import { GET as getFlightDetail } from "@/app/api/flights/[id]/route";
import { GET as getProviderStatus } from "@/app/api/provider/status/route";
import { resetFlightProvider } from "@/providers/flights/providerFactory";

describe("API Route Handlers Integration Tests", () => {
  const originalEnv = process.env;

  beforeEach(() => {
    process.env = { ...originalEnv };
    resetFlightProvider();
  });

  afterEach(() => {
    process.env = originalEnv;
    resetFlightProvider();
  });

  describe("GET /api/flights/live", () => {
    it("returns 200 with data, mode, source, and fetchedAt for valid bbox parameter", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights/live?bbox=-90,30,-60,50");
      const res = await getLiveFlights(req);
      const json = await res.json();

      expect(res.status).toBe(200);
      expect(Array.isArray(json.data)).toBe(true);
      expect(json.mode).toBe("demo");
      expect(json.source).toBe("DEMO");
      expect(json.fetchedAt).toBeDefined();
    });

    it("returns 400 when bbox string parameter is malformed", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights/live?bbox=invalid_bbox_string");
      const res = await getLiveFlights(req);
      const json = await res.json();

      expect(res.status).toBe(400);
      expect(json.error.code).toBe("INVALID_BOUNDS");
    });
  });

  describe("GET /api/flights", () => {
    it("returns 200 with valid bounding box params and includes mode", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights?north=45&south=35&east=-70&west=-80");
      const res = await getFlights(req);
      const json = await res.json();

      expect(res.status).toBe(200);
      expect(Array.isArray(json.data)).toBe(true);
      expect(json.mode).toBe("demo");
      expect(json.source).toBe("DEMO");
      expect(json.fetchedAt).toBeDefined();
    });

    it("returns 400 when missing bounding box parameters", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights");
      const res = await getFlights(req);
      const json = await res.json();

      expect(res.status).toBe(400);
      expect(json.error.code).toBe("INVALID_BOUNDS");
    });
  });

  describe("GET /api/flights/search", () => {
    it("returns 200 with filtered search results and includes mode", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights/search?q=AAL");
      const res = await searchFlights(req);
      const json = await res.json();

      expect(res.status).toBe(200);
      expect(Array.isArray(json.data)).toBe(true);
      expect(json.mode).toBe("demo");
      expect(json.data.length).toBeGreaterThan(0);
    });
  });

  describe("GET /api/flights/[id]", () => {
    it("returns 200 with flight details for valid ID and includes mode", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights/a00001");
      const res = await getFlightDetail(req, { params: Promise.resolve({ id: "a00001" }) });
      const json = await res.json();

      expect(res.status).toBe(200);
      expect(json.mode).toBe("demo");
      expect(json.data.position.id).toBe("a00001");
    });

    it("returns 404 for unknown flight ID", async () => {
      const req = new NextRequest("http://localhost:3000/api/flights/unknown_999");
      const res = await getFlightDetail(req, { params: Promise.resolve({ id: "unknown_999" }) });
      const json = await res.json();

      expect(res.status).toBe(404);
      expect(json.error.code).toBe("NOT_FOUND");
    });
  });

  describe("GET /api/provider/status", () => {
    it("returns 200 with provider diagnostic status and mode", async () => {
      const req = new NextRequest("http://localhost:3000/api/provider/status");
      const res = await getProviderStatus(req);
      const json = await res.json();

      expect(res.status).toBe(200);
      expect(json.data).toBeDefined();
      expect(json.mode).toBe("demo");
      expect(json.source).toBe("DEMO");
      expect(json.fetchedAt).toBeDefined();
    });
  });

  describe("Live Mode Missing Credentials Handling", () => {
    it("returns 503 with setup actionable steps when live mode lacks credentials", async () => {
      process.env.AEROSCOPE_DATA_MODE = "live";
      delete process.env.OPENSKY_CLIENT_ID;
      delete process.env.OPENSKY_CLIENT_SECRET;
      delete process.env.FLIGHTAWARE_API_KEY;
      delete process.env.AIRNAV_API_KEY;
      delete process.env.AIRNAV_RADAR_API_KEY;
      resetFlightProvider();

      const req = new NextRequest("http://localhost:3000/api/flights?north=45&south=35&east=-70&west=-80");
      const res = await getFlights(req);
      const json = await res.json();

      expect(res.status).toBe(503);
      expect(json.error.code).toBe("SETUP_REQUIRED");
      expect(json.error.actionableSteps).toBeDefined();
    });
  });
});
