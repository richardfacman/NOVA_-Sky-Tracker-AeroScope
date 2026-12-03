import { describe, it, expect } from "vitest";
import { getAirportTimeInfo } from "@/lib/timezone";

describe("Real IANA Timezone Calculation & DST Tests for 5 Key Airports", () => {
  it("1. DAC (Hazrat Shahjalal Intl, Dhaka - Asia/Dhaka): Standard UTC+6", () => {
    const testDate = new Date("2026-03-01T12:00:00Z");
    const info = getAirportTimeInfo("VGHS", testDate);

    expect(info.ianaTimeZone).toBe("Asia/Dhaka");
    expect(info.timeZoneOffset).toBe("GMT+6");
    expect(info.localTime).toContain("18:00:00");
  });

  it("2. JFK (John F. Kennedy Intl, New York - America/New_York): DST transitions (EST UTC-5 vs EDT UTC-4)", () => {
    // Winter (Standard Time - EST UTC-5)
    const winterDate = new Date("2026-01-15T15:00:00Z");
    const winterInfo = getAirportTimeInfo("KJFK", winterDate);
    expect(winterInfo.timeZoneOffset).toBe("GMT-5");
    expect(winterInfo.localTime).toContain("10:00:00");

    // Summer (Daylight Saving Time - EDT UTC-4)
    const summerDate = new Date("2026-07-15T15:00:00Z");
    const summerInfo = getAirportTimeInfo("KJFK", summerDate);
    expect(summerInfo.timeZoneOffset).toBe("GMT-4");
    expect(summerInfo.localTime).toContain("11:00:00");
  });

  it("3. LHR (London Heathrow - Europe/London): DST transitions (GMT UTC+0 vs BST UTC+1)", () => {
    // Winter (GMT UTC+0)
    const winterDate = new Date("2026-01-15T12:00:00Z");
    const winterInfo = getAirportTimeInfo("EGLL", winterDate);
    expect(winterInfo.timeZoneOffset).toMatch(/^GMT(\+0)?$/);
    expect(winterInfo.localTime).toContain("12:00:00");

    // Summer (BST UTC+1)
    const summerDate = new Date("2026-07-15T12:00:00Z");
    const summerInfo = getAirportTimeInfo("EGLL", summerDate);
    expect(summerInfo.timeZoneOffset).toBe("GMT+1");
    expect(summerInfo.localTime).toContain("13:00:00");
  });

  it("4. SYD (Sydney Kingsford Smith - Australia/Sydney): Southern Hemisphere DST transitions (AEST UTC+10 vs AEDT UTC+11)", () => {
    // Southern Hemisphere Summer / January (AEDT UTC+11)
    const summerDate = new Date("2026-01-15T00:00:00Z");
    const summerInfo = getAirportTimeInfo("YSSY", summerDate);
    expect(summerInfo.timeZoneOffset).toBe("GMT+11");
    expect(summerInfo.localTime).toContain("11:00:00");

    // Southern Hemisphere Winter / July (AEST UTC+10)
    const winterDate = new Date("2026-07-15T00:00:00Z");
    const winterInfo = getAirportTimeInfo("YSSY", winterDate);
    expect(winterInfo.timeZoneOffset).toBe("GMT+10");
    expect(winterInfo.localTime).toContain("10:00:00");
  });

  it("5. DEL (Indira Gandhi Intl, Delhi - Asia/Kolkata): Half-hour offset (IST UTC+5:30)", () => {
    const testDate = new Date("2026-03-01T10:00:00Z");
    const info = getAirportTimeInfo("VIDP", testDate);

    expect(info.ianaTimeZone).toBe("Asia/Kolkata");
    expect(info.timeZoneOffset).toBe("GMT+5:30");
    expect(info.localTime).toContain("15:30:00");
  });
});
