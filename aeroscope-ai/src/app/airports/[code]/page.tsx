import { notFound } from "next/navigation";
import Link from "next/link";
import { MapPin, Clock, ArrowLeft, Plane, ShieldAlert, Globe2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { GLOBAL_AIRPORTS } from "@/lib/airportsData";
import { getAirportTimeInfo } from "@/lib/timezone";
import { formatOrUnavailable } from "@/lib/utils";

export default async function AirportDetailPage({
  params,
}: {
  params: Promise<{ code: string }>;
}) {
  const { code } = await params;
  const upperCode = code.toUpperCase();

  const airport = GLOBAL_AIRPORTS.find(
    (a) => a.icao?.toUpperCase() === upperCode || a.iata?.toUpperCase() === upperCode
  );

  if (!airport) {
    notFound();
  }

  const timeInfo = getAirportTimeInfo(airport.lon);

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Back Button */}
      <div>
        <Link href="/airports">
          <Button variant="outline" size="sm" className="border-slate-800 bg-slate-900 text-slate-300">
            <ArrowLeft className="w-4 h-4 mr-1.5" /> Back to Airport Directory
          </Button>
        </Link>
      </div>

      {/* Header Info */}
      <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center gap-4 border-b border-slate-800 pb-4">
          <div className="space-y-1">
            <div className="flex items-center gap-3">
              <h1 className="text-2xl font-bold text-white tracking-tight">{airport.name}</h1>
              <div className="flex gap-1.5">
                <Badge variant="default" className="font-mono bg-cyan-600/20 text-cyan-300 border-cyan-500/30">
                  {airport.icao}
                </Badge>
                {airport.iata && (
                  <Badge variant="outline" className="font-mono border-slate-700">
                    {airport.iata}
                  </Badge>
                )}
              </div>
            </div>
            <p className="text-xs text-slate-400 flex items-center gap-1">
              <MapPin className="w-3.5 h-3.5 text-slate-500" />
              {airport.city ? `${airport.city}, ` : ""}{airport.country} • Elevation: {formatOrUnavailable(airport.elevationFt, (e) => `${e} ft`)}
            </p>
          </div>

          <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg text-xs space-y-1 font-mono">
            <div className="flex justify-between gap-4 text-slate-300">
              <span className="text-slate-500 flex items-center gap-1">
                <Clock className="w-3 h-3 text-cyan-400" /> UTC Time:
              </span>
              <span>{timeInfo.utcTime}</span>
            </div>
            <div className="flex justify-between gap-4 text-white font-semibold">
              <span className="text-slate-500 flex items-center gap-1">
                <Globe2 className="w-3 h-3 text-emerald-400" /> Local Time:
              </span>
              <span>{timeInfo.localTime}</span>
            </div>
          </div>
        </div>

        {/* Spatial Coordinates & Plan Limitation Notice */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1 text-xs">
            <span className="text-slate-400 font-semibold block">Geospatial Position</span>
            <p className="font-mono text-slate-200">
              Latitude: {airport.lat !== undefined ? `${airport.lat.toFixed(4)}°` : "Unavailable"} | Longitude: {airport.lon !== undefined ? `${airport.lon.toFixed(4)}°` : "Unavailable"}
            </p>
          </div>

          <div className="p-3 bg-amber-950/20 border border-amber-500/30 rounded-lg space-y-1 text-xs text-amber-200 flex items-start gap-2">
            <ShieldAlert className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
            <div>
              <strong className="block">Surface Gate & Runway Data Notice:</strong>
              Detailed tarmac gate positions, surface taxiways, and live runway assignment diagrams are{" "}
              <span className="font-semibold text-amber-300">Not available with current data plan</span>.
            </div>
          </div>
        </div>
      </div>

      {/* Arrivals & Departures Table (Supplied Fields Only) */}
      <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        <h3 className="text-base font-bold text-slate-100 flex items-center gap-2">
          <Plane className="w-4 h-4 text-cyan-400" /> Active Movements & Traffic Directory
        </h3>

        <div className="border border-slate-800 rounded-lg overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-300">
            <thead className="bg-slate-950 border-b border-slate-800 text-slate-400 font-medium">
              <tr>
                <th className="p-3">Movement</th>
                <th className="p-3">Ident / Flight</th>
                <th className="p-3">Origin / Destination</th>
                <th className="p-3">Tarmac Gate</th>
                <th className="p-3">Assigned Runway</th>
                <th className="p-3">Delay Status</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 font-mono">
              <tr>
                <td className="p-3 font-semibold text-emerald-400">ARRIVAL</td>
                <td className="p-3 text-cyan-300 font-bold">AAL100</td>
                <td className="p-3">JFK → LHR</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
              </tr>
              <tr>
                <td className="p-3 font-semibold text-blue-400">DEPARTURE</td>
                <td className="p-3 text-cyan-300 font-bold">DAL220</td>
                <td className="p-3">ATL → CDG</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
                <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
