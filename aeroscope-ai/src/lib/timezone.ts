export interface AirportTimeInfo {
  utcTime: string;
  localTime: string;
  timeZoneOffset: string;
  ianaTimeZone: string;
}

/**
 * Maps ICAO airport codes to standard IANA time zones.
 */
export const ICAO_AIRPORT_TIMEZONES: Record<string, string> = {
  KJFK: "America/New_York",
  EGLL: "Europe/London",
  LFPG: "Europe/Paris",
  KATL: "America/New_York",
  OMDB: "Asia/Dubai",
  RJTT: "Asia/Tokyo",
  KLAX: "America/Los_Angeles",
  EHAM: "Europe/Amsterdam",
  VGHS: "Asia/Dhaka",
  VGZR: "Asia/Dhaka",
  DAC: "Asia/Dhaka",
  JFK: "America/New_York",
  LHR: "Europe/London",
  YSSY: "Australia/Sydney",
  SYD: "Australia/Sydney",
  VIDP: "Asia/Kolkata",
  DEL: "Asia/Kolkata",
};

/**
 * Formats UTC and real local time for an airport using official IANA time zone rules (with DST support).
 */
export function getAirportTimeInfo(
  timezoneOrIcaoOrLon: string | number | null | undefined,
  referenceDate?: Date
): AirportTimeInfo {
  const now = referenceDate || new Date();
  const utcTime = now.toUTCString().replace("GMT", "UTC");

  if (!timezoneOrIcaoOrLon && timezoneOrIcaoOrLon !== 0) {
    return {
      utcTime,
      localTime: "Unavailable",
      timeZoneOffset: "Unavailable",
      ianaTimeZone: "UTC",
    };
  }

  let ianaZone = "UTC";

  if (typeof timezoneOrIcaoOrLon === "string") {
    const upper = timezoneOrIcaoOrLon.toUpperCase();
    if (ICAO_AIRPORT_TIMEZONES[upper]) {
      ianaZone = ICAO_AIRPORT_TIMEZONES[upper];
    } else if (timezoneOrIcaoOrLon.includes("/")) {
      ianaZone = timezoneOrIcaoOrLon; // Passed IANA zone directly
    }
  } else if (typeof timezoneOrIcaoOrLon === "number") {
    // Fallback longitude offset
    const offsetHours = Math.round(timezoneOrIcaoOrLon / 15);
    const sign = offsetHours >= 0 ? "+" : "";
    return {
      utcTime,
      localTime: new Date(now.getTime() + offsetHours * 3600000).toISOString().replace("T", " ").substring(0, 19),
      timeZoneOffset: `UTC${sign}${offsetHours}`,
      ianaTimeZone: `UTC${sign}${offsetHours}`,
    };
  }

  try {
    const formatter = new Intl.DateTimeFormat("en-US", {
      timeZone: ianaZone,
      year: "numeric",
      month: "short",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      hour12: false,
      timeZoneName: "short",
    });

    const formattedLocal = formatter.format(now);

    // Get offset string
    const offsetFormatter = new Intl.DateTimeFormat("en-US", {
      timeZone: ianaZone,
      timeZoneName: "shortOffset",
    });
    const parts = offsetFormatter.formatToParts(now);
    const offsetPart = parts.find((p) => p.type === "timeZoneName")?.value || "UTC";

    return {
      utcTime,
      localTime: `${formattedLocal} (${offsetPart})`,
      timeZoneOffset: offsetPart,
      ianaTimeZone: ianaZone,
    };
  } catch {
    return {
      utcTime,
      localTime: now.toISOString(),
      timeZoneOffset: "UTC",
      ianaTimeZone: "UTC",
    };
  }
}
