"use client";

import React, { useState } from "react";
import Link from "next/link";
import { PlaneTakeoff, Search, Building2, Tag } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { formatOrUnavailable } from "@/lib/utils";
import seedData from "../../../database/seed/demo-flights.json";

export default function AircraftPage() {
  const [query, setQuery] = useState("");

  const filteredAircraft = seedData.filter((a) => {
    if (!query.trim()) return true;
    const q = query.toLowerCase();
    return (
      (a.registration && a.registration.toLowerCase().includes(q)) ||
      (a.aircraftType && a.aircraftType.toLowerCase().includes(q)) ||
      (a.operator && a.operator.toLowerCase().includes(q)) ||
      (a.callsign && a.callsign.toLowerCase().includes(q)) ||
      a.id.toLowerCase().includes(q)
    );
  });

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <PlaneTakeoff className="w-6 h-6 text-cyan-400" />
            Aircraft Fleet Registry
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Search aircraft airframes by tail registration, type code, or airline operator.
          </p>
        </div>

        <div className="relative w-full md:w-80">
          <Search className="absolute left-3 top-2.5 w-4 h-4 text-slate-500" />
          <Input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search N787AA, B788, Delta, N802DN..."
            className="pl-9 bg-slate-900 border-slate-800 text-xs"
          />
        </div>
      </div>

      {/* Grid of Aircraft */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {filteredAircraft.map((a) => {
          const reg = a.registration || a.id;
          return (
            <Link
              key={a.id}
              href={`/aircraft/${encodeURIComponent(reg)}`}
              className="p-5 bg-slate-900/60 border border-slate-800 hover:border-cyan-500/40 rounded-xl space-y-3 transition-colors block group"
            >
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Badge variant="default" className="font-mono bg-cyan-600/20 text-cyan-300 border-cyan-500/30">
                    {formatOrUnavailable(a.registration || a.id)}
                  </Badge>
                  <Badge variant="outline" className="font-mono border-slate-700">
                    {formatOrUnavailable(a.aircraftType)}
                  </Badge>
                </div>
                <Tag className="w-4 h-4 text-slate-600 group-hover:text-cyan-400 transition-colors" />
              </div>

              <div>
                <h3 className="text-sm font-semibold text-white group-hover:text-cyan-300 transition-colors leading-snug">
                  {formatOrUnavailable(a.operator)}
                </h3>
                <p className="text-xs text-slate-400 flex items-center gap-1 mt-1">
                  <Building2 className="w-3.5 h-3.5 text-slate-500" />
                  Callsign: <span className="font-mono text-cyan-400 font-semibold">{formatOrUnavailable(a.callsign)}</span>
                </p>
              </div>

              <div className="pt-2 border-t border-slate-800/80 flex justify-between text-[11px] text-slate-500 font-mono">
                <span>ICAO24: {a.id}</span>
                <span>Route: {formatOrUnavailable(a.origin)} → {formatOrUnavailable(a.destination)}</span>
              </div>
            </Link>
          );
        })}
      </div>
    </div>
  );
}
