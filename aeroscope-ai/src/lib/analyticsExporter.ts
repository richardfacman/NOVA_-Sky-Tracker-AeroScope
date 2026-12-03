import {
  HourlyTrafficBucket,
  AirportMovementBucket,
  RouteFrequencyBucket,
  AirlineCountBucket,
} from "./analyticsAggregator";

export function exportAnalyticsCsv(
  hourly: HourlyTrafficBucket[],
  movements: AirportMovementBucket[],
  routes: RouteFrequencyBucket[],
  airlines: AirlineCountBucket[]
): void {
  let csv = "SECTION,KEY_METRIC,VALUE_A,VALUE_B\n";

  hourly.forEach((h) => {
    csv += `HOURLY_TRAFFIC,${h.hour},${h.flights},flights\n`;
  });

  movements.forEach((m) => {
    csv += `AIRPORT_MOVEMENTS,${m.airport},${m.arrivals}_arrivals,${m.departures}_departures\n`;
  });

  routes.forEach((r) => {
    csv += `ROUTE_FREQUENCY,${r.route},${r.count},flights\n`;
  });

  airlines.forEach((a) => {
    csv += `AIRLINE_DISTRIBUTION,${a.airline},${a.count},aircraft\n`;
  });

  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.setAttribute("download", `aeroscope_analytics_${Date.now()}.csv`);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}
