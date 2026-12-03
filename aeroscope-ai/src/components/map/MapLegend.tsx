"use client";

import React from "react";
import { Plane, Info } from "lucide-react";

export function MapLegend() {
  return (
    <div className="p-3 bg-slate-900/90 backdrop-blur-md border border-slate-800 rounded-lg text-xs space-y-2 text-slate-300 max-w-xs shadow-xl select-none">
      <div className="flex items-center justify-between border-b border-slate-800 pb-1.5 font-semibold text-white">
        <span className="flex items-center gap-1.5">
          <Info className="w-3.5 h-3.5 text-cyan-400" /> Map Legend
        </span>
        <span className="text-[10px] text-slate-500 font-mono">ADS-B v2</span>
      </div>

      <div className="space-y-1.5">
        <div className="flex items-center justify-between text-[11px]">
          <span className="flex items-center gap-1.5">
            <Plane className="w-3.5 h-3.5 text-cyan-400" /> Active Aircraft
          </span>
          <span className="text-slate-400">Heading Arrow</span>
        </div>

        <div className="flex items-center justify-between text-[11px]">
          <span className="flex items-center gap-1.5">
            <span className="w-2.5 h-2.5 rounded-full bg-cyan-500 ring-2 ring-cyan-300" /> Selected Target
          </span>
          <span className="text-slate-400">Highlighted</span>
        </div>

        <div className="flex items-center justify-between text-[11px]">
          <span className="flex items-center gap-1.5">
            <span className="w-3 h-1 bg-cyan-400 rounded-full" /> Flight Path
          </span>
          <span className="text-slate-400">Trajectory Line</span>
        </div>
      </div>
    </div>
  );
}
