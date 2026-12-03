import { describe, it, expect } from "vitest";
import { investigateFlightTrajectory, exportInvestigationReportMarkdown } from "@/lib/flightInvestigator";
import { AircraftPosition } from "@/types";

describe("Sub-task B - Flight Investigator Unit Tests", () => {
  const sampleWaypoints: AircraftPosition[] = [
    {
      id: "a00001",
      source: "DEMO",
      sourceTimestamp: 1740800000000,
      lastUpdate: 1740800000000,
      callsign: "AAL100",
      lat: 40.0,
      lon: -73.0,
      altitudeFt: 30000,
      groundSpeedKt: 450,
    },
    {
      id: "a00001",
      source: "DEMO",
      sourceTimestamp: 1740800200000, // 200s gap (>120s)
      lastUpdate: 1740800200000,
      callsign: "AAL100",
      lat: 41.0,
      lon: -72.0,
      altitudeFt: 32000,
      groundSpeedKt: 460,
    },
  ];

  it("1. Flight Investigator: Detects telemetry coverage gaps and builds chronological timeline", () => {
    const report = investigateFlightTrajectory("a00001", sampleWaypoints, 1740700000000, 1740900000000);

    expect(report.flightId).toBe("a00001");
    expect(report.callsign).toBe("AAL100");
    expect(report.coverageGapsCount).toBe(1);
    expect(report.timeline.length).toBeGreaterThanOrEqual(3);
    expect(report.disclaimer).toContain("does NOT assert operational causes");
  });

  it("2. Export Report: Formats objective markdown report without emergency claims", () => {
    const report = investigateFlightTrajectory("a00001", sampleWaypoints, 1740700000000, 1740900000000);
    const md = exportInvestigationReportMarkdown(report);

    expect(md).toContain("# AeroScope AI - Spatial Flight Investigation Report");
    expect(md).toContain("AAL100");
    expect(md).toContain("TELEMETRY_GAP");
    expect(md).not.toContain("crash");
    expect(md).not.toContain("emergency");
  });
});
