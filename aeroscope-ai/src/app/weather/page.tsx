"use client";

import React, { useState, useEffect } from "react";
import { CloudSun, Search, RefreshCw } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { WeatherCard } from "@/components/weather/WeatherCard";
import { ParsedMetar } from "@/lib/metarParser";

export default function WeatherPage() {
  const [metars, setMetars] = useState<ParsedMetar[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [query, setQuery] = useState("");

  const weatherTileUrl = process.env.NEXT_PUBLIC_WEATHER_TILE_URL;

  const fetchWeather = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await fetch("/api/weather");
      const json = await res.json();
      if (res.ok && Array.isArray(json.data)) {
        setMetars(json.data);
      } else {
        setError(json.error?.message || "Failed to fetch METAR weather observations.");
      }
    } catch {
      setError("Network error connecting to NOAA weather service.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWeather();
  }, []);

  const filteredMetars = metars.filter((m) => {
    if (!query.trim()) return true;
    const q = query.toLowerCase();
    return (
      m.stationId.toLowerCase().includes(q) ||
      m.flightCategory.toLowerCase().includes(q) ||
      m.raw.toLowerCase().includes(q)
    );
  });

  return (
    <div className="space-y-8 max-w-6xl mx-auto">
      {/* Page Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <CloudSun className="w-6 h-6 text-cyan-400" />
            Aviation Weather Observations (METAR & TAF)
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Real-time METAR surface observations and TAF forecasts sourced from AviationWeather.gov / NOAA.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <Button
            onClick={fetchWeather}
            disabled={loading}
            variant="outline"
            size="sm"
            className="border-slate-800 bg-slate-900 text-slate-200"
          >
            <RefreshCw className={`w-3.5 h-3.5 mr-1.5 ${loading ? "animate-spin text-cyan-400" : ""}`} />
            Refresh Observations
          </Button>
        </div>
      </div>

      {/* Weather Error State Display Banner */}
      {error && (
        <div className="p-4 bg-red-950/80 border border-red-800 rounded-xl text-xs text-red-200 flex items-center justify-between">
          <span>⚠️ {error}</span>
          <Button onClick={fetchWeather} size="sm" variant="outline" className="h-7 text-xs border-red-800 bg-red-900 text-white">
            Retry Sync
          </Button>
        </div>
      )}

      {/* Requirement 4: Weather Overlay Tile Source Notice */}
      <div className="p-4 bg-slate-900/80 border border-slate-800 rounded-xl flex items-start justify-between gap-4 text-xs text-slate-300">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <strong className="text-white">NEXRAD Radar Map Tile Overlay Status:</strong>
            {weatherTileUrl ? (
              <Badge variant="success">LICENSED TILE OVERLAY ACTIVE</Badge>
            ) : (
              <Badge variant="outline" className="border-slate-700 text-slate-400">
                OVERLAY HIDDEN (NO LICENSED TILE KEY)
              </Badge>
            )}
          </div>
          <p className="text-slate-400 leading-relaxed">
            {weatherTileUrl
              ? "NEXRAD precipitation radar tile overlay is configured and enabled on the Map Canvas."
              : "Precipitation radar tile overlay is hidden because no licensed radar tile URL is set in environment variable NEXT_PUBLIC_WEATHER_TILE_URL."}
          </p>
        </div>
      </div>

      {/* Search Filter Bar */}
      <div className="flex items-center justify-between gap-4">
        <div className="relative max-w-sm w-full">
          <Search className="absolute left-3 top-2.5 w-4 h-4 text-slate-500" />
          <Input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Filter stations (e.g. KJFK, EGLL, VFR, IFR)..."
            className="pl-9 bg-slate-900 border-slate-800 text-xs"
          />
        </div>

        <span className="text-xs text-slate-400">
          Showing <strong className="text-white">{filteredMetars.length}</strong> active stations
        </span>
      </div>

      {/* Weather Cards List */}
      <div className="space-y-6">
        {loading ? (
          <WeatherCard metar={null} loading={true} />
        ) : filteredMetars.length === 0 ? (
          <div className="p-8 text-center bg-slate-900/40 border border-slate-800 rounded-xl text-slate-500 text-xs">
            No weather observations found matching &quot;{query}&quot;.
          </div>
        ) : (
          filteredMetars.map((m) => <WeatherCard key={m.stationId} metar={m} />)
        )}
      </div>
    </div>
  );
}
