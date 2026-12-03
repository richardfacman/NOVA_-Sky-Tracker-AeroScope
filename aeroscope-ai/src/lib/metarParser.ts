export interface ParsedMetar {
  raw: string;
  stationId: string;
  observationTime: string;
  windDirectionDeg: number | null;
  windSpeedKt: number | null;
  visibilitySm: number | null;
  temperatureC: number | null;
  dewpointC: number | null;
  altimeterInHg: number | null;
  flightCategory: "VFR" | "MVFR" | "IFR" | "LIFR" | "UNKNOWN";
  rawTaf: string | null;
  tafValidityPeriod: string | null;
  source: string;
  sourceTimestamp: number;
}

/**
 * Parses raw METAR observation string into structured aviation weather fields.
 */
export function parseMetar(rawMetar: string, rawTaf?: string | null): ParsedMetar {
  const cleanRaw = rawMetar.trim();
  const tokens = cleanRaw.split(/\s+/);

  const stationId = tokens[0] || "UNKNOWN";

  // Observation time token (e.g. 011251Z)
  let observationTime = "Unavailable";
  const timeToken = tokens.find((t) => /^\d{6}Z$/.test(t));
  if (timeToken) {
    const day = timeToken.substring(0, 2);
    const hour = timeToken.substring(2, 4);
    const min = timeToken.substring(4, 6);
    observationTime = `Day ${day} at ${hour}:${min} UTC`;
  }

  // Wind token (e.g. 27012KT or VRB05KT)
  let windDirectionDeg: number | null = null;
  let windSpeedKt: number | null = null;
  const windToken = tokens.find((t) => /^(VRB|\d{3})\d{2,3}(G\d{2,3})?KT$/.test(t));
  if (windToken) {
    const dirStr = windToken.substring(0, 3);
    windDirectionDeg = dirStr === "VRB" ? 0 : parseInt(dirStr, 10);
    windSpeedKt = parseInt(windToken.substring(3, 5), 10);
  }

  // Visibility token (e.g. 10SM or 3SM or 1/2SM)
  let visibilitySm: number | null = null;
  const visToken = tokens.find((t) => /^\d{1,2}SM$/.test(t));
  if (visToken) {
    visibilitySm = parseInt(visToken.replace("SM", ""), 10);
  } else if (cleanRaw.includes("1/2SM")) {
    visibilitySm = 0.5;
  } else if (cleanRaw.includes("1/4SM")) {
    visibilitySm = 0.25;
  } else if (cleanRaw.includes("3/4SM")) {
    visibilitySm = 0.75;
  }

  // Temp / Dewpoint token (e.g. 12/03 or M02/M05)
  let temperatureC: number | null = null;
  let dewpointC: number | null = null;
  const tempToken = tokens.find((t) => /^M?\d{2}\/M?\d{2}$/.test(t));
  if (tempToken) {
    const [tStr, dStr] = tempToken.split("/");
    temperatureC = tStr.startsWith("M") ? -parseInt(tStr.substring(1), 10) : parseInt(tStr, 10);
    dewpointC = dStr.startsWith("M") ? -parseInt(dStr.substring(1), 10) : parseInt(dStr, 10);
  }

  // Altimeter token (e.g. A3002)
  let altimeterInHg: number | null = null;
  const altToken = tokens.find((t) => /^A\d{4}$/.test(t));
  if (altToken) {
    const rawAlt = parseInt(altToken.substring(1), 10);
    altimeterInHg = rawAlt / 100;
  }

  // Flight Category Calculation
  let flightCategory: ParsedMetar["flightCategory"] = "VFR";
  if (visibilitySm !== null) {
    if (visibilitySm < 1) {
      flightCategory = "LIFR";
    } else if (visibilitySm < 3) {
      flightCategory = "IFR";
    } else if (visibilitySm <= 5) {
      flightCategory = "MVFR";
    } else {
      flightCategory = "VFR";
    }
  }

  return {
    raw: cleanRaw,
    stationId,
    observationTime,
    windDirectionDeg,
    windSpeedKt,
    visibilitySm,
    temperatureC,
    dewpointC,
    altimeterInHg,
    flightCategory,
    rawTaf: rawTaf || null,
    tafValidityPeriod: rawTaf ? "Valid 24-Hour Forecast Cycle" : null,
    source: "AviationWeather.gov / NOAA",
    sourceTimestamp: Date.now(),
  };
}
