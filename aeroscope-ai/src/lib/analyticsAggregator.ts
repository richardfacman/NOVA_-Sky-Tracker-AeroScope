import { AircraftPosition } from "@/types";

export interface HourlyTrafficBucket {
  hour: string;
  flights: number;
}

export interface AirportMovementBucket {
  airport: string;
  arrivals: number;
  departures: number;
}

export interface RouteFrequencyBucket {
  route: string;
  count: number;
}

export interface AirlineCountBucket {
  airline: string;
  count: number;
}

/**
 * Aggregates telemetry flight vectors into 24-hour hourly traffic distribution buckets.
 */
export function aggregateHourlyTraffic(flights: AircraftPosition[]): HourlyTrafficBucket[] {
  const buckets: Record<number, number> = {};
  for (let i = 0; i < 24; i++) {
    buckets[i] = 0;
  }

  flights.forEach((f) => {
    const ts = f.lastUpdate ?? f.sourceTimestamp;
    const hour = new Date(ts).getUTCHours();
    buckets[hour] = (buckets[hour] || 0) + 1;
  });

  return Object.entries(buckets).map(([hour, count]) => {
    const h = parseInt(hour, 10);
    const hourStr = `${h.toString().padStart(2, "0")}:00`;
    return {
      hour: hourStr,
      flights: count,
    };
  });
}

/**
 * Aggregates flight vectors into airport arrival and departure movement counts.
 */
export function aggregateAirportMovements(flights: AircraftPosition[]): AirportMovementBucket[] {
  const counts: Record<string, { arrivals: number; departures: number }> = {};

  flights.forEach((f) => {
    if (f.origin) {
      const orig = f.origin.toUpperCase();
      if (!counts[orig]) counts[orig] = { arrivals: 0, departures: 0 };
      counts[orig].departures++;
    }
    if (f.destination) {
      const dest = f.destination.toUpperCase();
      if (!counts[dest]) counts[dest] = { arrivals: 0, departures: 0 };
      counts[dest].arrivals++;
    }
  });

  return Object.entries(counts)
    .map(([airport, item]) => ({
      airport,
      arrivals: item.arrivals,
      departures: item.departures,
    }))
    .sort((a, b) => b.arrivals + b.departures - (a.arrivals + a.departures))
    .slice(0, 8); // Top 8 airports
}

/**
 * Aggregates flights into route frequency counts (e.g. JFK -> LHR).
 */
export function aggregateRouteFrequency(flights: AircraftPosition[]): RouteFrequencyBucket[] {
  const routes: Record<string, number> = {};

  flights.forEach((f) => {
    if (f.origin && f.destination) {
      const key = `${f.origin} → ${f.destination}`;
      routes[key] = (routes[key] || 0) + 1;
    }
  });

  return Object.entries(routes)
    .map(([route, count]) => ({ route, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 6); // Top 6 routes
}

/**
 * Aggregates flights by airline operator.
 */
export function aggregateAirlineDistribution(flights: AircraftPosition[]): AirlineCountBucket[] {
  const airlines: Record<string, number> = {};

  flights.forEach((f) => {
    const op = f.operator || "Other / Private GA";
    airlines[op] = (airlines[op] || 0) + 1;
  });

  return Object.entries(airlines)
    .map(([airline, count]) => ({ airline, count }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 6); // Top 6 airlines
}
