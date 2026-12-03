"use client";

import dynamic from "next/dynamic";
import { Radar } from "lucide-react";
import { LoadingSkeleton } from "@/components/shared/LoadingSkeleton";

const RadarMap = dynamic(() => import("@/components/map/RadarMap"), {
  ssr: false,
  loading: () => (
    <div className="h-[calc(100vh-8.5rem)] w-full rounded-xl border border-slate-800 bg-slate-950 p-6 flex flex-col justify-center items-center">
      <LoadingSkeleton count={3} variant="card" />
    </div>
  ),
});

export default function RadarPage() {
  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between border-b border-slate-800 pb-3">
        <div>
          <h1 className="text-xl font-bold tracking-tight text-white flex items-center gap-2">
            <Radar className="w-5 h-5 text-cyan-400" />
            Airspace Radar Canvas
          </h1>
          <p className="text-xs text-slate-400">
            Real-time vector airspace canvas • Dynamic bounds queries • Multi-unit altitude/speed controls
          </p>
        </div>
      </div>

      <RadarMap />
    </div>
  );
}
