import { describe, it, expect } from "vitest";
import { formatFlightDetails, FlightPositionSchema } from "./flight-data";
import { formatOrUnavailable } from "./utils";

describe("formatOrUnavailable", () => {
  it("returns value formatted when present", () => {
    expect(formatOrUnavailable("AAL123")).toBe("AAL123");
    expect(formatOrUnavailable(100, (v) => `${v}m`)).toBe("100m");
  });

  it("returns Unavailable when missing, null, undefined or empty string", () => {
    expect(formatOrUnavailable(null)).toBe("Unavailable");
    expect(formatOrUnavailable(undefined)).toBe("Unavailable");
    expect(formatOrUnavailable("")).toBe("Unavailable");
    expect(formatOrUnavailable(NaN)).toBe("Unavailable");
  });
});

describe("FlightPositionSchema & formatFlightDetails", () => {
  it("parses valid flight data correctly", () => {
    const raw = {
      icao24: "a123b4",
      callsign: "DAL456  ",
      originCountry: "United States",
      longitude: -73.935242,
      latitude: 40.73061,
      baroAltitude: 10000,
      velocity: 250,
      trueTrack: 180,
      squawk: "7000",
    };

    const parsed = FlightPositionSchema.parse(raw);
    const formatted = formatFlightDetails(parsed);

    expect(formatted.icao24).toBe("a123b4");
    expect(formatted.callsign).toBe("DAL456");
    expect(formatted.originCountry).toBe("United States");
    expect(formatted.altitude).toBe("32808 ft");
    expect(formatted.speed).toBe("486 kts");
    expect(formatted.heading).toBe("180°");
    expect(formatted.squawk).toBe("7000");
    expect(formatted.isDemo).toBe(false);
  });

  it("displays Unavailable for null fields without inventing values", () => {
    const raw = {
      icao24: "c890ef",
      callsign: null,
      originCountry: null,
      baroAltitude: null,
      velocity: null,
      trueTrack: null,
      squawk: null,
    };

    const parsed = FlightPositionSchema.parse(raw);
    const formatted = formatFlightDetails(parsed);

    expect(formatted.callsign).toBe("Unavailable");
    expect(formatted.originCountry).toBe("Unavailable");
    expect(formatted.altitude).toBe("Unavailable");
    expect(formatted.speed).toBe("Unavailable");
    expect(formatted.heading).toBe("Unavailable");
    expect(formatted.squawk).toBe("Unavailable");
  });
});
