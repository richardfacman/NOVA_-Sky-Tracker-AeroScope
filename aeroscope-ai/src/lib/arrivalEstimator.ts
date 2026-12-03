export interface ArrivalEstimateResult {
  distanceRemainingNm: number | null;
  timeEnRouteMinutes: number | null;
  estimatedArrivalTimestamp: number | null;
  sourceTimestamp: number;
  dataLimitations: string[];
}

/**
 * Calculates Haversine great-circle distance in Nautical Miles (NM).
 */
export function calculateHaversineDistanceNm(
  lat1: number,
  lon1: number,
  lat2: number,
  lon2: number
): number {
  const R = 3440.065; // Earth radius in nautical miles
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLon = ((lon2 - lon1) * Math.PI) / 180;

  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos((lat1 * Math.PI) / 180) *
      Math.cos((lat2 * Math.PI) / 180) *
      Math.sin(dLon / 2) *
      Math.sin(dLon / 2);

  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  return Math.round(R * c);
}

/**
 * Estimates arrival time based on current ground speed and great-circle distance remaining.
 * Explicitly lists limitations without inventing unverified accuracy scores.
 */
export function estimateFlightArrival(
  currentLat: number | null | undefined,
  currentLon: number | null | undefined,
  destLat: number | null | undefined,
  destLon: number | null | undefined,
  groundSpeedKt: number | null | undefined,
  sourceTimestamp: number = Date.now()
): ArrivalEstimateResult {
  const limitations = [
    "Baseline calculation assumes direct great-circle flight path without ATC vectoring or SID/STAR procedures.",
    "Winds aloft, jetstream headwinds, and holding patterns are not modeled in this baseline estimation.",
    "Deceleration during descent, STAR approach constraints, and airport ground taxi times are excluded.",
  ];

  if (
    currentLat === null ||
    currentLat === undefined ||
    currentLon === null ||
    currentLon === undefined ||
    destLat === null ||
    destLat === undefined ||
    destLon === null ||
    destLon === undefined
  ) {
    return {
      distanceRemainingNm: null,
      timeEnRouteMinutes: null,
      estimatedArrivalTimestamp: null,
      sourceTimestamp,
      dataLimitations: limitations,
    };
  }

  const distanceNm = calculateHaversineDistanceNm(currentLat, currentLon, destLat, destLon);

  if (groundSpeedKt === null || groundSpeedKt === undefined || groundSpeedKt <= 10) {
    return {
      distanceRemainingNm: distanceNm,
      timeEnRouteMinutes: null,
      estimatedArrivalTimestamp: null,
      sourceTimestamp,
      dataLimitations: limitations,
    };
  }

  const hoursRemaining = distanceNm / groundSpeedKt;
  const minutesRemaining = Math.round(hoursRemaining * 60);
  const estimatedArrivalTimestamp = sourceTimestamp + minutesRemaining * 60000;

  return {
    distanceRemainingNm: distanceNm,
    timeEnRouteMinutes: minutesRemaining,
    estimatedArrivalTimestamp,
    sourceTimestamp,
    dataLimitations: limitations,
  };
}
