import { describe, it, expect } from "vitest";
import { calculateHaversineDistanceNm, estimateFlightArrival } from "@/lib/arrivalEstimator";

describe("Sub-task A - Smart Arrival Estimator Unit Tests", () => {
  it("1. Haversine Distance: Calculates accurate great-circle distance in Nautical Miles", () => {
    // JFK (40.6413, -73.7781) to LHR (51.47, -0.4543) ~ 3000 NM
    const distNm = calculateHaversineDistanceNm(40.6413, -73.7781, 51.47, -0.4543);
    expect(distNm).toBeGreaterThan(2900);
    expect(distNm).toBeLessThan(3100);
  });

  it("2. Arrival Estimator: Computes ETA and distance remaining using current ground speed", () => {
    const now = 1740800000000;
    // Current pos halfway to destination 200 NM away, speed 400 kts -> 30 mins
    const est = estimateFlightArrival(40.0, -73.0, 42.0, -73.0, 400, now);

    expect(est.distanceRemainingNm).toBeGreaterThan(0);
    expect(est.timeEnRouteMinutes).toBeDefined();
    expect(est.estimatedArrivalTimestamp).toBeGreaterThan(now);
    expect(est.dataLimitations.length).toBe(3);
  });

  it("3. Arrival Estimator: Handles null or stationary aircraft speed gracefully without inventing accuracy scores", () => {
    const est = estimateFlightArrival(40.0, -73.0, 42.0, -73.0, 0);

    expect(est.distanceRemainingNm).toBeGreaterThan(0);
    expect(est.timeEnRouteMinutes).toBeNull();
    expect(est.estimatedArrivalTimestamp).toBeNull();
    expect(est.dataLimitations).toBeDefined();
  });
});
