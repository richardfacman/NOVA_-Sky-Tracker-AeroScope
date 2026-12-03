"use client";

import React from "react";
import { ParsedMetar } from "@/lib/metarParser";
import { formatOrUnavailable } from "@/lib/utils";
import { Badge } from "@/components/ui/badge";
import { CloudSun, Wind, Eye, Thermometer, Gauge, AlertTriangle, Clock } from "lucide-react";

interface WeatherCardProps {
  metar: ParsedMetar | null;
  loading?: boolean;
}

export function WeatherCard({ metar, loading }: WeatherCardProps) {
  if (loading) {
    return (
      <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl animate-pulse space-y-3">
        <div className="h-6 w-36 bg-slate-800 rounded" />
        <div className="h-4 w-full bg-slate-800/60 rounded" />
      </div>
    );
  }

  if (!metar) {
    return (
      <div className="p-6 bg-slate-900/40 border border-slate-800 rounded-xl text-center space-y-2">
        <CloudSun className="w-8 h-8 text-slate-600 mx-auto" />
        <p className="text-sm font-semibold text-slate-300">Weather Station Telemetry Offline</p>
        <p className="text-xs text-slate-500">METAR observation data is currently unavailable for this station.</p>
      </div>
    );
  }

  const categoryVariant =
    metar.flightCategory === "VFR"
      ? "success"
      : metar.flightCategory === "MVFR"
      ? "default"
      : metar.flightCategory === "IFR"
      ? "warning"
      : "destructive";

  return (
    <div className="p-6 bg-slate-900/70 border border-slate-800 rounded-xl space-y-5 text-xs text-slate-200 shadow-xl">
      {/* Station Header & Flight Category */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 border-b border-slate-800 pb-3">
        <div className="flex items-center gap-3">
          <div className="p-2.5 bg-cyan-600/20 border border-cyan-500/30 rounded-xl text-cyan-400">
            <CloudSun className="w-5 h-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="text-lg font-bold text-white tracking-tight font-mono">{metar.stationId}</h2>
              <Badge variant={categoryVariant} className="font-bold py-0.5 px-2 text-xs">
                {metar.flightCategory}
              </Badge>
            </div>
            <p className="text-[11px] text-slate-400 flex items-center gap-1 mt-0.5">
              <Clock className="w-3 h-3 text-slate-500" />
              Observation: {metar.observationTime}
            </p>
          </div>
        </div>

        <Badge variant="outline" className="text-[10px] border-slate-700 font-mono text-slate-400">
          Source: {metar.source}
        </Badge>
      </div>

      {/* Raw METAR String Box */}
      <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1 font-mono text-[11px]">
        <span className="text-slate-500 text-[10px] font-bold tracking-wider uppercase block">Raw METAR Observation String</span>
        <p className="text-cyan-300 font-medium leading-relaxed break-all">{metar.raw}</p>
      </div>

      {/* Key Parsed Weather Metrics */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
        <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
          <span className="text-slate-500 text-[10px] flex items-center gap-1 font-semibold">
            <Wind className="w-3 h-3 text-cyan-400" /> Surface Wind
          </span>
          <span className="text-sm font-bold text-white font-mono block">
            {metar.windSpeedKt !== null ? `${metar.windSpeedKt} kts` : formatOrUnavailable(null)}
          </span>
          <span className="text-[10px] text-slate-400 font-mono">
            Dir: {formatOrUnavailable(metar.windDirectionDeg, (d) => `${d}°`)}
          </span>
        </div>

        <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
          <span className="text-slate-500 text-[10px] flex items-center gap-1 font-semibold">
            <Eye className="w-3 h-3 text-emerald-400" /> Visibility
          </span>
          <span className="text-sm font-bold text-white font-mono block">
            {metar.visibilitySm !== null ? `${metar.visibilitySm} SM` : formatOrUnavailable(null)}
          </span>
          <span className="text-[10px] text-slate-400 font-mono">Statute Miles</span>
        </div>

        <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
          <span className="text-slate-500 text-[10px] flex items-center gap-1 font-semibold">
            <Thermometer className="w-3 h-3 text-amber-400" /> Temp / Dewpoint
          </span>
          <span className="text-sm font-bold text-white font-mono block">
            {metar.temperatureC !== null ? `${metar.temperatureC}°C` : formatOrUnavailable(null)} /{" "}
            {metar.dewpointC !== null ? `${metar.dewpointC}°C` : formatOrUnavailable(null)}
          </span>
          <span className="text-[10px] text-slate-400 font-mono">Celsius</span>
        </div>

        <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
          <span className="text-slate-500 text-[10px] flex items-center gap-1 font-semibold">
            <Gauge className="w-3 h-3 text-purple-400" /> Altimeter (Pressure)
          </span>
          <span className="text-sm font-bold text-white font-mono block">
            {metar.altimeterInHg !== null ? `${metar.altimeterInHg.toFixed(2)} inHg` : formatOrUnavailable(null)}
          </span>
          <span className="text-[10px] text-slate-400 font-mono">QNH Setting</span>
        </div>
      </div>

      {/* Raw TAF Terminal Aerodrome Forecast (if present) */}
      {metar.rawTaf && (
        <div className="p-3 bg-slate-950 border border-slate-800 rounded-lg space-y-1 font-mono text-[11px]">
          <div className="flex items-center justify-between text-[10px] font-bold uppercase tracking-wider text-slate-500">
            <span>Raw TAF Forecast</span>
            <span>{metar.tafValidityPeriod}</span>
          </div>
          <p className="text-slate-300 leading-relaxed break-all">{metar.rawTaf}</p>
        </div>
      )}

      {/* Mandatory Operational Disclaimer Notice */}
      <div className="p-3.5 bg-amber-950/20 border border-amber-500/30 rounded-lg text-[11px] text-amber-200/90 leading-relaxed flex items-start gap-2.5">
        <AlertTriangle className="w-4 h-4 text-amber-400 shrink-0 mt-0.5" />
        <div>
          <strong className="text-amber-300 font-semibold block mb-0.5">OPERATIONAL WEATHER BRIEFING DISCLAIMER:</strong>
          Aviation weather observations and TAF forecasts displayed on AeroScope AI are provided for general situational awareness only and <strong className="text-amber-200 underline decoration-amber-500">DO NOT constitute official flight planning or operational briefing guidance</strong>. Pilots and dispatchers must consult official NOAA / FAA Aviation Weather Center briefing services prior to flight.
        </div>
      </div>
    </div>
  );
}
