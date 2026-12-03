import { AircraftPosition } from "@/types";

export interface InvestigationEvent {
  timestamp: number;
  timeFormatted: string;
  eventType: "WAYPOINT_PING" | "TELEMETRY_GAP" | "TIMESTAMP_CONFLICT" | "STATUS_UPDATE";
  description: string;
  lat?: number | null;
  lon?: number | null;
  altitudeFt?: number | null;
  groundSpeedKt?: number | null;
}

export interface InvestigationReport {
  flightId: string;
  callsign: string;
  startTime: number;
  endTime: number;
  timeline: InvestigationEvent[];
  coverageGapsCount: number;
  timestampConflictsCount: number;
  disclaimer: string;
}

/**
 * Builds an objective telemetry timeline, listing data coverage gaps and timestamp conflicts.
 * NEVER implies emergency causes, pilot errors, or accidents.
 */
export function investigateFlightTrajectory(
  flightId: string,
  waypoints: AircraftPosition[],
  timeWindowStartMs?: number,
  timeWindowEndMs?: number
): InvestigationReport {
  const disclaimer =
    "OBJECTIVE TELEMETRY DISPATCH: This investigation report analyzes raw ADS-B sensor waypoints, receiver coverage gaps, and timestamp anomalies. It does NOT assert operational causes, emergencies, or pilot actions.";

  const now = Date.now();
  const startTime = timeWindowStartMs || now - 86400000;
  const endTime = timeWindowEndMs || now;

  // Filter waypoints within requested time window
  const inWindow = waypoints.filter((w) => {
    const ts = w.lastUpdate || w.sourceTimestamp;
    return ts >= startTime && ts <= endTime;
  });

  // Sort by timestamp
  const sorted = [...inWindow].sort((a, b) => {
    const tsA = a.lastUpdate || a.sourceTimestamp;
    const tsB = b.lastUpdate || b.sourceTimestamp;
    return tsA - tsB;
  });

  const timeline: InvestigationEvent[] = [];
  let coverageGapsCount = 0;
  let timestampConflictsCount = 0;
  let lastTs: number | null = null;

  sorted.forEach((pt, idx) => {
    const ts = pt.lastUpdate || pt.sourceTimestamp;
    const timeFormatted = new Date(ts).toISOString().replace("T", " ").substring(0, 19) + " UTC";

    // Check timestamp conflict (out of chronological order)
    if (lastTs !== null && ts < lastTs) {
      timestampConflictsCount++;
      timeline.push({
        timestamp: ts,
        timeFormatted,
        eventType: "TIMESTAMP_CONFLICT",
        description: `Timestamp sequence discrepancy detected (${Math.round((lastTs - ts) / 1000)}s backward jump).`,
        lat: pt.lat,
        lon: pt.lon,
      });
    }

    // Check coverage gap (> 120 seconds between receiver pings)
    if (lastTs !== null && ts - lastTs > 120000) {
      coverageGapsCount++;
      const gapSec = Math.round((ts - lastTs) / 1000);
      timeline.push({
        timestamp: lastTs + 1000,
        timeFormatted: new Date(lastTs + 1000).toISOString().replace("T", " ").substring(0, 19) + " UTC",
        eventType: "TELEMETRY_GAP",
        description: `ADS-B ground receiver coverage gap detected (${gapSec}s window without sensor pings).`,
      });
    }

    // Normal Waypoint Event
    timeline.push({
      timestamp: ts,
      timeFormatted,
      eventType: "WAYPOINT_PING",
      description: `Waypoint #${idx + 1}: Position (${pt.lat?.toFixed(4)}°, ${pt.lon?.toFixed(4)}°), Alt: ${pt.altitudeFt ?? "N/A"} ft, Speed: ${pt.groundSpeedKt ?? "N/A"} kts.`,
      lat: pt.lat,
      lon: pt.lon,
      altitudeFt: pt.altitudeFt,
      groundSpeedKt: pt.groundSpeedKt,
    });

    lastTs = ts;
  });

  const callsign = sorted.length > 0 ? sorted[0].callsign || flightId : flightId;

  return {
    flightId,
    callsign,
    startTime,
    endTime,
    timeline,
    coverageGapsCount,
    timestampConflictsCount,
    disclaimer,
  };
}

/**
 * Formats the investigation report as exportable markdown.
 */
export function exportInvestigationReportMarkdown(report: InvestigationReport): string {
  const lines: string[] = [
    `# AeroScope AI - Spatial Flight Investigation Report`,
    `**Flight ID / Callsign:** ${report.callsign} (${report.flightId})`,
    `**Time Window Horizon:** ${new Date(report.startTime).toISOString()} to ${new Date(report.endTime).toISOString()}`,
    `**Telemetry Coverage Gaps Identified:** ${report.coverageGapsCount}`,
    `**Timestamp Anomalies Detected:** ${report.timestampConflictsCount}`,
    ``,
    `> **DISCLAIMER:** ${report.disclaimer}`,
    ``,
    `## Chronological Telemetry Event Timeline`,
    ``,
  ];

  report.timeline.forEach((evt) => {
    lines.push(`- **[${evt.timeFormatted}] ${evt.eventType}:** ${evt.description}`);
  });

  return lines.join("\n");
}
