"use client";

import React from "react";
import { FlightDetail, AircraftPosition } from "@/types";
import { formatOrUnavailable } from "@/lib/utils";
import { estimateFlightArrival } from "@/lib/arrivalEstimator";
import { DataSourceBadge } from "@/components/shared/DataSourceBadge";
import { FreshnessLabel } from "@/components/shared/FreshnessLabel";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { ScrollArea } from "@/components/ui/scroll-area";
import {
  Plane,
  X,
  Compass,
  Gauge,
  ArrowUpRight,
  ArrowDownRight,
  Minus,
  MapPin,
  Crosshair,
  Building2,
  Tag,
  Clock,
  Navigation,
} from "lucide-react";

interface FlightDetailPanelProps {
  flightDetail: FlightDetail | null;
  selectedAircraft: AircraftPosition | null;
  loading: boolean;
  onClose: () => void;
  following: boolean;
  onToggleFollow: () => void;
  altitudeUnit?: "ft" | "m";
  speedUnit?: "kt" | "kmh";
}

export function FlightDetailPanel({
  flightDetail,
  selectedAircraft,
  loading,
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
            <Plane className="w-5 h-5" />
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
          <Button
            onClick={() => {
              if (typeof window !== "undefined") {
                const target = position.callsign || position.id;
                alert(`Added ${target} to active Watchlist.`);
              }
            }}
            variant="outline"
            size="sm"
            className="h-8 text-xs border-slate-800 bg-slate-900 text-slate-300 hover:bg-slate-800"
            title="Add aircraft to Watchlist"
          >
            <Tag className="w-3.5 h-3.5 mr-1 text-cyan-400" />
            Watch
          </Button>

          <Button
            onClick={onToggleFollow}
            variant={following ? "default" : "outline"}
            size="sm"
            className={`h-8 text-xs ${
              following
                ? "bg-cyan-600 text-white hover:bg-cyan-500"
                : "border-slate-800 bg-slate-900 text-slate-300 hover:bg-slate-800"
            }`}
            title="Toggle Follow Aircraft Mode"
          >
            <Crosshair className="w-3.5 h-3.5 mr-1" />
            {following ? "Following" : "Follow"}
          </Button>

          <Button
            onClick={onClose}
            variant="ghost"
            size="icon"
            className="h-8 w-8 text-slate-400 hover:text-white hover:bg-slate-800"
            aria-label="Close detail panel"
          >
            <X className="w-4 h-4" />
          </Button>
        </div>
      </div>

      {/* Main Panel Content */}
      <ScrollArea className="flex-1 p-4">
        <div className="space-y-5 text-xs text-slate-300">
          {loading && (
            <div className="p-2 bg-cyan-500/10 border border-cyan-500/20 rounded text-cyan-300 text-[11px] animate-pulse">
              Loading extended flight telemetry...
            </div>
          )}

          {/* Route Section */}
          <div className="p-3 bg-slate-950/60 border border-slate-800 rounded-lg space-y-2">
            <div className="text-[10px] font-bold uppercase tracking-wider text-slate-500 flex items-center gap-1">
              <Navigation className="w-3 h-3 text-cyan-400" /> Flight Route
            </div>
            <div className="flex items-center justify-between font-mono text-sm">
              <div className="space-y-0.5">
                <span className="text-slate-400 text-[10px] block">ORIGIN</span>
                <span className="font-bold text-white text-base">
                  {formatOrUnavailable(position.origin)}
                </span>
              </div>
              <Plane className="w-4 h-4 text-cyan-400 transform rotate-90" />
              <div className="space-y-0.5 text-right">
                <span className="text-slate-400 text-[10px] block">DESTINATION</span>
                <span className="font-bold text-white text-base">
                  {formatOrUnavailable(position.destination)}
                </span>
              </div>
            </div>
          </div>

          {/* Smart Arrival Estimator */}
          {(() => {
            const destAirport = flightDetail?.destinationAirport;
            const est = estimateFlightArrival(
              position.lat,
              position.lon,
              destAirport?.lat,
              destAirport?.lon,
              position.groundSpeedKt,
              position.sourceTimestamp
            );

            return (
              <div className="p-3 bg-slate-950/60 border border-slate-800 rounded-lg space-y-2">
                <div className="text-[10px] font-bold uppercase tracking-wider text-slate-500 flex items-center justify-between">
                  <span className="flex items-center gap-1 text-purple-400">
                    <Clock className="w-3 h-3" /> Smart Arrival Estimator
                  </span>
                  {est.timeEnRouteMinutes !== null && (
                    <span className="text-cyan-300 font-mono">
                      ~{est.timeEnRouteMinutes} mins remaining
                    </span>
                  )}
                </div>

                <div className="grid grid-cols-2 gap-2 text-xs font-mono">
                  <div>
                    <span className="text-slate-500 text-[10px] block">ESTIMATED ETA</span>
                    <span className="text-white font-bold block">
                      {formatOrUnavailable(est.estimatedArrivalTimestamp, (ts) =>
                        new Date(ts).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
                      )}
                    </span>
                  </div>

                  <div>
                    <span className="text-slate-500 text-[10px] block">GREAT-CIRCLE DIST</span>
                    <span className="text-white font-bold block">
                      {formatOrUnavailable(est.distanceRemainingNm, (d) => `${d} NM`)}
                    </span>
                  </div>
                </div>

                <div className="p-2 bg-slate-900/80 border border-slate-800 rounded text-[10px] text-slate-400 leading-normal">
                  <strong className="text-slate-300 block mb-0.5">Baseline Model Limitations:</strong>
                  {est.dataLimitations[0]}
                </div>
              </div>
            );
          })()}

          {/* Key Metrics Grid */}
          <div className="grid grid-cols-2 gap-2.5">
            <div className="p-2.5 bg-slate-950/50 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-400 text-[10px] flex items-center gap-1">
                <Gauge className="w-3 h-3 text-cyan-400" /> Altitude
              </span>
              <span className="text-sm font-semibold text-white font-mono block">
                {formatAlt(position.altitudeFt)}
              </span>
            </div>

            <div className="p-2.5 bg-slate-950/50 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-400 text-[10px] flex items-center gap-1">
                <Compass className="w-3 h-3 text-cyan-400" /> Ground Speed
              </span>
              <span className="text-sm font-semibold text-white font-mono block">
                {formatSpd(position.groundSpeedKt)}
              </span>
            </div>

            <div className="p-2.5 bg-slate-950/50 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-400 text-[10px] flex items-center gap-1">
                <Compass className="w-3 h-3 text-purple-400" /> Track Heading
              </span>
              <span className="text-sm font-semibold text-white font-mono block">
                {formatOrUnavailable(position.headingDeg, (h) => `${Math.round(h)}°`)}
              </span>
            </div>

            <div className="p-2.5 bg-slate-950/50 border border-slate-800/80 rounded-lg space-y-1">
              <span className="text-slate-400 text-[10px] flex items-center gap-1">
                <ArrowUpRight className="w-3 h-3 text-emerald-400" /> Vertical Rate
              </span>
              <span className="text-xs font-semibold block">
                {formatVrate(position.verticalRateFpm)}
              </span>
            </div>
          </div>

          {/* Aircraft & Operator Details */}
          <div className="space-y-2 border-t border-slate-800 pt-3">
            <h3 className="text-[11px] font-semibold text-slate-200 uppercase tracking-wider">
              Airframe & Carrier Specifications
            </h3>

            <div className="space-y-1.5">
              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Tag className="w-3 h-3 text-slate-500" /> Registration:
                </span>
                <span className="font-mono text-white font-semibold">
                  {formatOrUnavailable(position.registration)}
                </span>
              </div>

              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Plane className="w-3 h-3 text-slate-500" /> Aircraft Type:
                </span>
                <span className="font-mono text-cyan-300 font-semibold">
                  {formatOrUnavailable(position.aircraftType)}
                </span>
              </div>

              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Building2 className="w-3 h-3 text-slate-500" /> Operator:
                </span>
                <span className="text-white font-medium">
                  {formatOrUnavailable(position.operator)}
                </span>
              </div>

              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Tag className="w-3 h-3 text-slate-500" /> Flight Number:
                </span>
                <span className="font-mono text-white">
                  {formatOrUnavailable(position.flightNumber)}
                </span>
              </div>

              {flightDetail?.squawk && (
                <div className="flex justify-between border-b border-slate-800/60 pb-1">
                  <span className="text-slate-400 flex items-center gap-1">
                    <Tag className="w-3 h-3 text-amber-500" /> Squawk Code:
                  </span>
                  <Badge variant="outline" className="font-mono border-amber-500/30 text-amber-300 py-0">
                    {flightDetail.squawk}
                  </Badge>
                </div>
              )}
            </div>
          </div>

          {/* Spatial Geolocation & Timestamps */}
          <div className="space-y-2 border-t border-slate-800 pt-3">
            <h3 className="text-[11px] font-semibold text-slate-200 uppercase tracking-wider">
              Spatial Coordinates & Telemetry Timestamps
            </h3>

            <div className="space-y-1.5">
              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <MapPin className="w-3 h-3 text-slate-500" /> Geolocation:
                </span>
                <span className="font-mono text-slate-200">
                  {position.lat !== null && position.lat !== undefined && position.lon !== null && position.lon !== undefined
                    ? `${position.lat.toFixed(4)}°, ${position.lon.toFixed(4)}°`
                    : "Unavailable"}
                </span>
              </div>

              <div className="flex justify-between border-b border-slate-800/60 pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Clock className="w-3 h-3 text-slate-500" /> Last Update:
                </span>
                <FreshnessLabel timestamp={position.lastUpdate} />
              </div>

              <div className="flex justify-between pb-1">
                <span className="text-slate-400 flex items-center gap-1">
                  <Clock className="w-3 h-3 text-slate-500" /> Source Timestamp:
                </span>
                <span className="font-mono text-slate-400 text-[11px]">
                  {formatOrUnavailable(position.sourceTimestamp, (ts) => new Date(ts).toISOString())}
                </span>
              </div>
            </div>
          </div>
        </div>
      </ScrollArea>
    </div>
  );
}
