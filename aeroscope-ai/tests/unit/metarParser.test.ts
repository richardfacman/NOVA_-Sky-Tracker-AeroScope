import { describe, it, expect } from "vitest";
import { parseMetar } from "@/lib/metarParser";

describe("Aviation Weather METAR Parser Unit Tests", () => {
  it("1. Parses standard VFR METAR string accurately", () => {
    const raw = "KJFK 011251Z 27012KT 10SM FEW250 12/03 A3002 RMK AO2";
    const parsed = parseMetar(raw);

    expect(parsed.stationId).toBe("KJFK");
    expect(parsed.windDirectionDeg).toBe(270);
    expect(parsed.windSpeedKt).toBe(12);
    expect(parsed.visibilitySm).toBe(10);
    expect(parsed.temperatureC).toBe(12);
    expect(parsed.dewpointC).toBe(3);
    expect(parsed.altimeterInHg).toBe(30.02);
    expect(parsed.flightCategory).toBe("VFR");
    expect(parsed.source).toBe("AviationWeather.gov / NOAA");
  });

  it("2. Parses Low Instrument Flight Rules (LIFR) METAR string", () => {
    const raw = "EGLL 011200Z 18015KT 1/2SM FG OVC002 02/02 A2980";
    const parsed = parseMetar(raw);

    expect(parsed.stationId).toBe("EGLL");
    expect(parsed.windDirectionDeg).toBe(180);
    expect(parsed.windSpeedKt).toBe(15);
    expect(parsed.visibilitySm).toBe(0.5);
    expect(parsed.temperatureC).toBe(2);
    expect(parsed.dewpointC).toBe(2);
    expect(parsed.altimeterInHg).toBe(29.8);
    expect(parsed.flightCategory).toBe("LIFR");
  });

  it("3. Parses negative temperatures (M02/M05) and MVFR flight category", () => {
    const raw = "LFPG 011230Z 36008KT 4SM SCT020 M02/M05 A3010";
    const parsed = parseMetar(raw);

    expect(parsed.stationId).toBe("LFPG");
    expect(parsed.temperatureC).toBe(-2);
    expect(parsed.dewpointC).toBe(-5);
    expect(parsed.visibilitySm).toBe(4);
    expect(parsed.flightCategory).toBe("MVFR");
  });

  it("4. Handles missing or incomplete METAR tokens without throwing", () => {
    const raw = "KMIA UNKNOWN_FORMAT";
    const parsed = parseMetar(raw);

    expect(parsed.stationId).toBe("KMIA");
    expect(parsed.windSpeedKt).toBeNull();
    expect(parsed.temperatureC).toBeNull();
    expect(parsed.altimeterInHg).toBeNull();
  });
});
