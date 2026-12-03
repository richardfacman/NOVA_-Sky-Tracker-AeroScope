"use client";

import React from "react";
import { Database, AlertTriangle } from "lucide-react";

export function DemoBanner() {
  // Demo mode is active unless explicitly set to live
  const mode = process.env.NEXT_PUBLIC_DEMO_MODE;
  const isDemoMode = mode !== "false";

  if (!isDemoMode) return null;

  return (
    <div className="bg-amber-950/40 border-b border-amber-500/30 px-4 py-1.5 text-center text-xs text-amber-300 flex items-center justify-center gap-2">
      <Database className="w-3.5 h-3.5 text-amber-400 shrink-0 animate-pulse" />
      <span>
        <strong>DEMO MODE ACTIVE:</strong> Using simulated flight dataset fixtures. Live ADS-B telemetry stream disconnected.
      </span>
      <AlertTriangle className="w-3.5 h-3.5 text-amber-400 shrink-0 hidden sm:inline" />
    </div>
  );
}
