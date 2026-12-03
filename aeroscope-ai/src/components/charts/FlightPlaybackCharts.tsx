"use client";

import React from "react";
import {
  AreaChart,
  Area,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  ResponsiveContainer,
  ReferenceLine,
} from "recharts";
import { PlaybackWaypoint } from "@/providers/flights/HistoricalProvider";

interface FlightPlaybackChartsProps {
  waypoints: PlaybackWaypoint[];
  currentIndex: number;
}

export function FlightPlaybackCharts({
  waypoints,
  currentIndex,
}: FlightPlaybackChartsProps) {
  if (waypoints.length === 0) return null;

  const currentWp = waypoints[currentIndex];

  const chartData = waypoints.map((wp, idx) => ({
    index: idx,
    time: new Date(wp.timestamp).toLocaleTimeString([], {
      hour: "2-digit",
      minute: "2-digit",
    }),
    altitudeFt: wp.altitudeFt,
    speedKt: wp.groundSpeedKt,
  }));

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 gap-4 w-full">
      {/* Altitude Profile Chart */}
      <div className="p-4 bg-slate-900/70 border border-slate-800 rounded-xl space-y-2">
        <div className="flex items-center justify-between">
          <h4 className="text-xs font-semibold text-cyan-400">Altitude Profile (ft)</h4>
          <span className="font-mono text-xs text-white">
            Current: {currentWp ? `${currentWp.altitudeFt.toLocaleString()} ft` : "0 ft"}
          </span>
        </div>

        <div className="h-40 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <defs>
                <linearGradient id="altGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#0ea5e9" stopOpacity={0.6} />
                  <stop offset="95%" stopColor="#0ea5e9" stopOpacity={0.0} />
                </linearGradient>
              </defs>
              <XAxis dataKey="time" stroke="#64748b" fontSize={10} tickLine={false} />
              <YAxis stroke="#64748b" fontSize={10} tickLine={false} />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#0f172a",
                  borderColor: "#1e293b",
                  borderRadius: "0.5rem",
                  fontSize: "0.75rem",
                }}
              />
              <Area type="monotone" dataKey="altitudeFt" stroke="#0ea5e9" fill="url(#altGrad)" strokeWidth={2} />
              {currentWp && <ReferenceLine x={chartData[currentIndex]?.time} stroke="#f59e0b" strokeWidth={2} />}
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Speed Profile Chart */}
      <div className="p-4 bg-slate-900/70 border border-slate-800 rounded-xl space-y-2">
        <div className="flex items-center justify-between">
          <h4 className="text-xs font-semibold text-purple-400">Ground Speed Profile (kts)</h4>
          <span className="font-mono text-xs text-white">
            Current: {currentWp ? `${currentWp.groundSpeedKt} kts` : "0 kts"}
          </span>
        </div>

        <div className="h-40 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData} margin={{ top: 10, right: 10, left: -20, bottom: 0 }}>
              <XAxis dataKey="time" stroke="#64748b" fontSize={10} tickLine={false} />
              <YAxis stroke="#64748b" fontSize={10} tickLine={false} />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#0f172a",
                  borderColor: "#1e293b",
                  borderRadius: "0.5rem",
                  fontSize: "0.75rem",
                }}
              />
              <Line type="monotone" dataKey="speedKt" stroke="#a855f7" strokeWidth={2} dot={false} />
              {currentWp && <ReferenceLine x={chartData[currentIndex]?.time} stroke="#f59e0b" strokeWidth={2} />}
            </LineChart>
          </ResponsiveContainer>
        </div>
      </div>
    </div>
  );
}
