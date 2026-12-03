import { HistoricalFlightTrack } from "@/providers/flights/HistoricalProvider";

export function exportToCsv(track: HistoricalFlightTrack): void {
  const headers = "Timestamp_ISO,Timestamp_Ms,Latitude,Longitude,Altitude_Ft,GroundSpeed_Kt,Heading_Deg,VerticalRate_Fpm\n";
  const rows = track.waypoints
    .map((wp) =>
      `${new Date(wp.timestamp).toISOString()},${wp.timestamp},${wp.lat},${wp.lon},${wp.altitudeFt},${wp.groundSpeedKt},${wp.headingDeg},${wp.verticalRateFpm}`
    )
    .join("\n");

  const blob = new Blob([headers + rows], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.setAttribute("download", `trajectory_${track.callsign}_${track.flightId}.csv`);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

export function exportToGeoJson(track: HistoricalFlightTrack): void {
  const lineCoords = track.waypoints.map((wp) => [wp.lon, wp.lat, wp.altitudeFt]);

  const geoJson = {
    type: "FeatureCollection",
    features: [
      {
        type: "Feature",
        geometry: {
          type: "LineString",
          coordinates: lineCoords,
        },
        properties: {
          flightId: track.flightId,
          callsign: track.callsign,
          aircraftType: track.aircraftType,
          origin: track.origin,
          destination: track.destination,
          startTime: new Date(track.startTime).toISOString(),
          endTime: new Date(track.endTime).toISOString(),
          isSimulated: track.isSimulated,
        },
      },
    ],
  };

  const blob = new Blob([JSON.stringify(geoJson, null, 2)], {
    type: "application/geo+json;charset=utf-8;",
  });
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.setAttribute("download", `trajectory_${track.callsign}_${track.flightId}.geojson`);
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}
