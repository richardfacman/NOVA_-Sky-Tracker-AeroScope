"use client";

import React, { useState } from "react";
import Link from "next/link";
import { Building2, Search, MapPin, Navigation } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { GLOBAL_AIRPORTS } from "@/lib/airportsData";

export default function AirportsPage() {
  const [query, setQuery] = useState("");

  const filteredAirports = GLOBAL_AIRPORTS.filter((a) => {
    if (!query.trim()) return true;
    const q = query.toLowerCase();
    return (
      (a.name && a.name.toLowerCase().includes(q)) ||
      (a.icao && a.icao.toLowerCase().includes(q)) ||
      (a.iata && a.iata.toLowerCase().includes(q)) ||
      (a.city && a.city.toLowerCase().includes(q)) ||
      (a.country && a.country.toLowerCase().includes(q))
    );
  });

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Building2 className="w-6 h-6 text-cyan-400" />
            Airports & Global Aviation Hubs
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Search airports by name, ICAO code, or IATA city designator.
          </p>
        </div>

        <div className="relative w-full md:w-80">
          <Search className="absolute left-3 top-2.5 w-4 h-4 text-slate-500" />
          <Input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search JFK, Heathrow, EGLL, London..."
            className="pl-9 bg-slate-900 border-slate-800 text-xs"
          />
        </div>
      </div>

      {/* Grid of Airports */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {filteredAirports.map((a) => (
          <Link
            key={a.icao}
            href={`/airports/${a.icao}`}
            className="p-5 bg-slate-900/60 border border-slate-800 hover:border-cyan-500/40 rounded-xl space-y-3 transition-colors block group"
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Badge variant="default" className="font-mono bg-cyan-600/20 text-cyan-300 border-cyan-500/30">
                  {a.icao}
                </Badge>
                {a.iata && (
                  <Badge variant="outline" className="font-mono border-slate-700">
                    {a.iata}
                  </Badge>
                )}
              </div>
              <Navigation className="w-4 h-4 text-slate-600 group-hover:text-cyan-400 transition-colors" />
            </div>

            <div>
              <h3 className="text-sm font-semibold text-white group-hover:text-cyan-300 transition-colors leading-snug">
                {a.name}
              </h3>
              <p className="text-xs text-slate-400 flex items-center gap-1 mt-1">
                <MapPin className="w-3 h-3 text-slate-500" />
                {a.city ? `${a.city}, ` : ""}{a.country}
              </p>
            </div>

            <div className="pt-2 border-t border-slate-800/80 flex justify-between text-[11px] text-slate-500 font-mono">
              <span>Lat: {a.lat !== undefined ? `${a.lat.toFixed(2)}°` : "Unavailable"}</span>
              <span>Lon: {a.lon !== undefined ? `${a.lon.toFixed(2)}°` : "Unavailable"}</span>
              <span>Elev: {a.elevationFt} ft</span>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
}
