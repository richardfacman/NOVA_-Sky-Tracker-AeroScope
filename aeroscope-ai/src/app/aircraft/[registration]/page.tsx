import Link from "next/link";
import { Plane, ArrowLeft, ShieldAlert, Cpu, Tag, Building2 } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { formatOrUnavailable } from "@/lib/utils";
import seedData from "../../../../database/seed/demo-flights.json";

export default async function AircraftRegistrationPage({
  params,
}: {
  params: Promise<{ registration: string }>;
}) {
  const { registration } = await params;
  const upperReg = registration.toUpperCase();

  const flight = seedData.find(
    (f) =>
      (f.registration && f.registration.toUpperCase() === upperReg) ||
      (f.id && f.id.toUpperCase() === upperReg)
  );

  const regLabel = flight?.registration || upperReg;

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      {/* Back Control */}
      <div>
        <Link href="/aircraft">
          <Button variant="outline" size="sm" className="border-slate-800 bg-slate-900 text-slate-300">
            <ArrowLeft className="w-4 h-4 mr-1.5" /> Back to Fleet Search
          </Button>
        </Link>
      </div>

      {/* Header Info */}
      <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-slate-800 pb-4">
          <div className="flex items-center gap-3">
            <div className="p-3 bg-cyan-600/20 border border-cyan-500/30 rounded-xl text-cyan-400">
              <Plane className="w-6 h-6" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-2xl font-bold text-white tracking-tight">{regLabel}</h1>
                <Badge variant="default" className="font-mono bg-cyan-600/20 text-cyan-300 border-cyan-500/30">
                  {formatOrUnavailable(flight?.aircraftType)}
                </Badge>
              </div>
              <p className="text-xs text-slate-400 flex items-center gap-1 mt-0.5">
                <Building2 className="w-3.5 h-3.5 text-slate-500" />
                Operator: <strong className="text-slate-200">{formatOrUnavailable(flight?.operator)}</strong>
              </p>
            </div>
          </div>

          <Badge variant="outline" className="font-mono text-xs border-slate-700">
            ICAO24: {flight?.id || "Unavailable"}
          </Badge>
        </div>

        {/* Airframe Technical Specifications */}
        <div className="space-y-3">
          <h3 className="text-xs font-semibold text-slate-300 uppercase tracking-wider flex items-center gap-1.5">
            <Cpu className="w-4 h-4 text-cyan-400" /> Licensed Airframe & Engine Specifications
          </h3>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 font-mono text-xs">
            <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-500 text-[10px] block">TYPE CODE</span>
              <span className="text-cyan-300 font-bold">{formatOrUnavailable(flight?.aircraftType)}</span>
            </div>

            <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-500 text-[10px] block">AIRFRAME REGISTRATION</span>
              <span className="text-white font-bold">{formatOrUnavailable(flight?.registration)}</span>
            </div>

            <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-500 text-[10px] block">ENGINE SPECIFICATIONS</span>
              <span className="text-slate-400">{formatOrUnavailable(null)}</span>
            </div>

            <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-500 text-[10px] block">PRODUCTION YEAR</span>
              <span className="text-slate-400">{formatOrUnavailable(null)}</span>
            </div>
          </div>
        </div>

        {/* Plan Limitation Notice */}
        <div className="p-3.5 bg-amber-950/20 border border-amber-500/30 rounded-lg text-xs text-amber-200 flex items-start gap-2">
          <ShieldAlert className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
          <div>
            <strong className="block">High-Resolution Aircraft Imagery & Ownership Registry:</strong>
            Full ownership records, airframe serial number logs, and high-res photography are{" "}
            <span className="font-semibold text-amber-300">Not available with current data plan</span>.
          </div>
        </div>
      </div>

      {/* Recent Flight History */}
      <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        <h3 className="text-base font-bold text-slate-100 flex items-center gap-2">
          <Tag className="w-4 h-4 text-cyan-400" /> Recent Sector Trajectories
        </h3>

        <div className="border border-slate-800 rounded-lg overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-300">
            <thead className="bg-slate-950 border-b border-slate-800 text-slate-400 font-medium">
              <tr>
                <th className="p-3">Callsign</th>
                <th className="p-3">Origin → Destination</th>
                <th className="p-3">Altitude</th>
                <th className="p-3">Speed</th>
                <th className="p-3">Gate Position</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 font-mono">
              {flight ? (
                <tr>
                  <td className="p-3 text-cyan-400 font-bold">{formatOrUnavailable(flight.callsign)}</td>
                  <td className="p-3">
                    {formatOrUnavailable(flight.origin)} → {formatOrUnavailable(flight.destination)}
                  </td>
                  <td className="p-3">{formatOrUnavailable(flight.altitudeFt, (a) => `${a.toLocaleString()} ft`)}</td>
                  <td className="p-3">{formatOrUnavailable(flight.groundSpeedKt, (s) => `${s} kts`)}</td>
                  <td className="p-3 text-slate-500">{formatOrUnavailable(null)}</td>
                </tr>
              ) : (
                <tr>
                  <td colSpan={5} className="p-6 text-center text-slate-500">
                    No recent flight records found for aircraft {upperReg}.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
