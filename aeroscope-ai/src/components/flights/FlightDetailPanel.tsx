"use client";

import React from "react";
import { FlightDetail, AircraftPosition } from "@/types";
import { formatOrUnavailable } from "@/lib/utils";
import { DataSourceBadge } from "@/components/shared/DataSourceBadge";
import { Button } from "@/components/ui/button";
import {
  Plane,
  ArrowUpRight,
  ArrowDownRight,
  Minus,
  Crosshair,
} from "lucide-react";

interface FlightDetailPanelProps {
  flightDetail: FlightDetail | null;
  selectedAircraft: AircraftPosition | null;
  loading?: boolean;
  onClose: () => void;
  following: boolean;
  onToggleFollow: () => void;
  altitudeUnit?: "ft" | "m";
  speedUnit?: "kt" | "kmh";
}

export function FlightDetailPanel({
  flightDetail,
  selectedAircraft,
  loading = false,
  onClose,
  following,
  onToggleFollow,
  altitudeUnit = "ft",
  speedUnit = "kt",
}: FlightDetailPanelProps) {
  const position = flightDetail?.position || selectedAircraft;

  if (!position) return null;

  const formatAlt = (altFt: number | null | undefined) => {
    if (altFt === null || altFt === undefined) return "Unavailable";
    if (altitudeUnit === "m") {
      return `${Math.round(altFt * 0.3048)} m`;
    }
    return `${altFt.toLocaleString()} ft`;
  };

  const formatSpd = (spdKt: number | null | undefined) => {
    if (spdKt === null || spdKt === undefined) return "Unavailable";
    if (speedUnit === "kmh") {
      return `${Math.round(spdKt * 1.852)} km/h`;
    }
    return `${spdKt} kts`;
  };

  const formatVrate = (vrateFpm: number | null | undefined) => {
    if (vrateFpm === null || vrateFpm === undefined) return "Unavailable";
    if (vrateFpm > 100) {
      return (
        <span className="text-emerald-400 flex items-center gap-1">
          <ArrowUpRight className="w-3.5 h-3.5" /> +{vrateFpm} fpm
        </span>
      );
    }
    if (vrateFpm < -100) {
      return (
        <span className="text-amber-400 flex items-center gap-1">
          <ArrowDownRight className="w-3.5 h-3.5" /> {vrateFpm} fpm
        </span>
      );
    }
    return (
      <span className="text-slate-400 flex items-center gap-1">
        <Minus className="w-3.5 h-3.5" /> Level ({vrateFpm} fpm)
      </span>
    );
  };

  return (
    <div data-testid="flight-detail-panel" className="w-full md:w-96 bg-slate-900/95 backdrop-blur-xl border border-slate-800 rounded-xl shadow-2xl overflow-hidden flex flex-col max-h-[85vh] md:max-h-[calc(100vh-10rem)] transition-all animate-in slide-in-from-right-5 duration-200">
      {/* Panel Header */}
      <div className="p-4 bg-slate-950/80 border-b border-slate-800 flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="p-2 bg-cyan-600/20 border border-cyan-500/30 rounded-lg text-cyan-400">
            <Plane className={`w-5 h-5 ${loading ? "animate-pulse" : ""}`} />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h2 className="text-lg font-bold text-white tracking-tight">
                {formatOrUnavailable(position.callsign || position.flightNumber || position.id)}
              </h2>
              <DataSourceBadge type={position.source} />
            </div>
            <p className="text-xs text-slate-400 font-mono">ICAO24: {position.id}</p>
          </div>
        </div>

        <div className="flex items-center gap-1">
          {/* Real Watchlist API Call with Success and Error Feedback */}
          <Button
            onClick={async () => {
              const targetVal = position.callsign || position.id;
              try {
                // Step 1: Get or create default watchlist
                let watchlistId = "";
                const getRes = await fetch("/api/watchlists");
                if (getRes.ok) {
                  const getJson = await getRes.json();
                  if (Array.isArray(getJson.data) && getJson.data.length > 0) {
                    watchlistId = getJson.data[0].id;
                  }
                }

                if (!watchlistId) {
                  const createRes = await fetch("/api/watchlists", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify({
                      name: "Default Watchlist",
                      description: "Primary aircraft watchlist",
                      isDefault: true,
                    }),
                  });
                  if (createRes.ok) {
                    const createJson = await createRes.json();
                    watchlistId = createJson.data?.id;
                  }
                }

                if (!watchlistId) {
                  alert(`Watchlist Error: Could not retrieve or create a watchlist container.`);
                  return;
                }

                // Step 2: Add aircraft item to watchlist
                const itemRes = await fetch(`/api/watchlists/${watchlistId}/items`, {
                  method: "POST",
                  headers: { "Content-Type": "application/json" },
                  body: JSON.stringify({
                    targetType: "AIRCRAFT",
                    targetValue: targetVal,
                    notes: "Added from Radar Map detail panel",
                  }),
                });

                if (itemRes.ok) {
                  alert(`Successfully added ${targetVal} to Watchlist!`);
                } else {
                  const errJson = await itemRes.json();
                  alert(`Watchlist Error: ${errJson.error?.message || "Failed to add target."}`);
                }
              } catch {
                alert(`Network error adding ${targetVal} to Watchlist.`);
              }
            }}
            variant="outline"
            size="sm"
            className="h-8 text-xs border-slate-800 bg-slate-900 hover:bg-slate-800 text-slate-200"
          >
            + Watch
          </Button>

          <Button
            onClick={onToggleFollow}
            variant={following ? "default" : "outline"}
            size="sm"
            className={`h-8 text-xs ${following ? "bg-cyan-600 hover:bg-cyan-500 text-white" : "border-slate-800 bg-slate-900 text-slate-300"}`}
          >
            <Crosshair className="w-3.5 h-3.5 mr-1" />
            {following ? "Following" : "Follow"}
          </Button>

          <Button
            onClick={onClose}
            variant="ghost"
            size="sm"
            className="h-8 w-8 p-0 text-slate-400 hover:text-white"
          >
            ✕
          </Button>
        </div>
      </div>

      {/* Body Content */}
      <div className="p-4 space-y-4 overflow-y-auto text-xs text-slate-300">
        <div className="grid grid-cols-2 gap-3 bg-slate-950 p-3 rounded-lg border border-slate-800 font-mono">
          <div>
            <span className="text-slate-500 block text-[10px]">ALTITUDE</span>
            <span className="text-sm font-semibold text-white">{formatAlt(position.altitudeFt)}</span>
          </div>
          <div>
            <span className="text-slate-500 block text-[10px]">GROUND SPEED</span>
            <span className="text-sm font-semibold text-white">{formatSpd(position.groundSpeedKt)}</span>
          </div>
          <div>
            <span className="text-slate-500 block text-[10px]">HEADING</span>
            <span className="text-sm font-semibold text-white">{formatOrUnavailable(position.headingDeg, (h) => `${Math.round(h)}°`)}</span>
          </div>
          <div>
            <span className="text-slate-500 block text-[10px]">VERTICAL RATE</span>
            <span className="text-sm font-semibold text-white">{formatVrate(position.verticalRateFpm)}</span>
          </div>
        </div>

        <div className="space-y-2">
          <span className="text-[10px] text-slate-500 font-bold uppercase tracking-wider block">FLIGHT INFORMATION</span>
          <div className="bg-slate-950 p-3 rounded-lg border border-slate-800 space-y-2">
            <div className="flex justify-between">
              <span className="text-slate-400">Carrier / Operator:</span>
              <span className="text-white font-medium">{formatOrUnavailable(position.operator)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">Aircraft Type:</span>
              <span className="text-white font-medium">{formatOrUnavailable(position.aircraftType)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">Registration:</span>
              <span className="text-white font-medium">{formatOrUnavailable(position.registration)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">Route:</span>
              <span className="text-cyan-400 font-mono">{formatOrUnavailable(position.origin)} → {formatOrUnavailable(position.destination)}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
