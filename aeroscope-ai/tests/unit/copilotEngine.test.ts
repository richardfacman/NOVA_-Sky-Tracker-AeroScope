import { describe, it, expect } from "vitest";
import {
  GetFlightDetailInputSchema,
  GetAirportInputSchema,
  GetMetarInputSchema,
  executeCopilotTool,
} from "@/lib/ai/copilotTools";

describe("AI Copilot Tools & Argument Validation Unit Tests", () => {
  it("1. Zod Argument Validation: Rejects missing or invalid tool arguments", () => {
    expect(() => GetFlightDetailInputSchema.parse({})).toThrow();
    expect(() => GetAirportInputSchema.parse({ code: "JK" })).toThrow(); // min length 3
    expect(() => GetMetarInputSchema.parse({ stationId: "" })).toThrow();

    expect(GetFlightDetailInputSchema.parse({ id: "a00001" }).id).toBe("a00001");
    expect(GetAirportInputSchema.parse({ code: "KJFK" }).code).toBe("KJFK");
  });

  it("2. Tool Execution: get_flight_detail formats details and citations", async () => {
    const resultJson = await executeCopilotTool("get_flight_detail", { id: "a00001" });
    const parsed = JSON.parse(resultJson);

    expect(parsed.flightId).toBe("a00001");
    expect(parsed.callsign).toBe("AAL100");
    expect(parsed.operator).toBe("American Airlines");
    expect(parsed.source).toBe("DEMO");
  });

  it("3. Tool Execution: get_airport retrieves timezone and coordinates", async () => {
    const resultJson = await executeCopilotTool("get_airport", { code: "KJFK" });
    const parsed = JSON.parse(resultJson);

    expect(parsed.icao).toBe("KJFK");
    expect(parsed.iata).toBe("JFK");
    expect(parsed.name).toContain("John F. Kennedy");
    expect(parsed.utcTime).toBeDefined();
    expect(parsed.localTime).toBeDefined();
  });

  it("4. Tool Execution: get_metar parses observation and flight category", async () => {
    const resultJson = await executeCopilotTool("get_metar", { stationId: "KJFK" });
    const parsed = JSON.parse(resultJson);

    expect(parsed.stationId).toBe("KJFK");
    expect(parsed.flightCategory).toBe("VFR");
    expect(parsed.rawMetar).toContain("KJFK");
    expect(parsed.source).toContain("AviationWeather.gov");
  });
});
