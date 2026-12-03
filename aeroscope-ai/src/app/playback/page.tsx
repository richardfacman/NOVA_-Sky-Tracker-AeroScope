"use client";

import React, { useState, useEffect, useRef, useCallback, useMemo } from "react";
import { History, Play, Pause, RotateCcw, Download, FastForward, ShieldAlert } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { PlaybackEngine, PlaybackState } from "@/lib/playbackEngine";
import { DemoHistoricalProvider } from "@/providers/flights/DemoHistoricalProvider";
import { HistoricalFlightTrack } from "@/providers/flights/HistoricalProvider";
import { FlightPlaybackCharts } from "@/components/charts/FlightPlaybackCharts";
import { exportToCsv, exportToGeoJson } from "@/lib/trajectoryExporter";

export default function PlaybackPage() {
  const [track, setTrack] = useState<HistoricalFlightTrack | null>(null);
  const [selectedFlight, setSelectedFlight] = useState("a00001");
  const [engine] = useState(() => new PlaybackEngine([]));
  const [playbackState, setPlaybackState] = useState<PlaybackState>(engine.getState());
  const timerRef = useRef<NodeJS.Timeout | null>(null);

  const provider = useMemo(() => new DemoHistoricalProvider(), []);
  const isSupported = provider.isHistoricalSupported();

  const loadTrack = useCallback(async (flightId: string) => {
    const data = await provider.getHistoricalTrack(flightId, Date.now() - 7200000, Date.now());
    if ("waypoints" in data) {
      setTrack(data);
      engine.setWaypoints(data.waypoints);
      setPlaybackState(engine.getState());
    }
  }, [engine, provider]);

  useEffect(() => {
    loadTrack(selectedFlight);
  }, [selectedFlight, loadTrack]);

  useEffect(() => {
    timerRef.current = setInterval(() => {
      if (engine.getState().isPlaying) {
        engine.tick();
        setPlaybackState(engine.getState());
      }
    }, 200);

    return () => {
      if (timerRef.current) clearInterval(timerRef.current);
    };
  }, [engine]);

  const handleTogglePlay = () => {
    engine.togglePlay();
    setPlaybackState(engine.getState());
  };

  const handleRewind = () => {
    engine.rewind();
    setPlaybackState(engine.getState());
  };

  const handleSetSpeed = (speed: number) => {
    engine.setSpeed(speed);
    setPlaybackState(engine.getState());
  };

  const handleSeek = (e: React.ChangeEvent<HTMLInputElement>) => {
    const val = Number(e.target.value);
    engine.seek(val);
    setPlaybackState(engine.getState());
  };

  const currentWp = engine.getCurrentWaypoint();

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Page Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <History className="w-6 h-6 text-cyan-400" />
            Historical Flight Trajectory Playback
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Replay flight trajectories, analyze time-series altitude & speed profiles, and export spatial vectors.
          </p>
        </div>

        <div className="flex items-center gap-2">
          {track && (
            <>
              <Button
                onClick={() => exportToCsv(track)}
                variant="outline"
                size="sm"
                className="border-slate-800 bg-slate-900 text-slate-200 text-xs"
              >
                <Download className="w-3.5 h-3.5 mr-1" /> Export CSV
              </Button>
              <Button
                onClick={() => exportToGeoJson(track)}
                variant="outline"
                size="sm"
                className="border-slate-800 bg-slate-900 text-slate-200 text-xs"
              >
                <Download className="w-3.5 h-3.5 mr-1" /> Export GeoJSON
              </Button>
            </>
          )}
        </div>
      </div>

      {/* Requirement 1: Historical Account Tier Notice */}
      <div className="p-4 bg-slate-900/80 border border-slate-800 rounded-xl flex items-start justify-between gap-4 text-xs text-slate-300">
        <div className="space-y-1">
          <div className="flex items-center gap-2">
            <ShieldAlert className="w-4 h-4 text-amber-400 shrink-0" />
            <strong className="text-white">Historical API Access Status:</strong>
            {isSupported ? (
              <Badge variant="success">LIVE HISTORICAL TIERED</Badge>
            ) : (
              <Badge variant="warning">ILLUSTRATIVE DEMO (SIMULATED)</Badge>
            )}
          </div>
          <p className="text-slate-400 leading-relaxed">
            Live historical flight archiving requires an Enterprise AirNav / OpenSky API tier. Displaying illustrative demo trajectory clearly labeled{" "}
            <strong className="text-amber-300">SIMULATED</strong>.
          </p>
        </div>
      </div>

      {/* Controls & Scrubber Bar */}
      <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4 shadow-xl">
        <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-800 pb-4">
          {/* Flight Selector */}
          <div className="flex items-center gap-3">
            <label className="text-xs font-medium text-slate-400">Target Flight:</label>
            <Select value={selectedFlight} onValueChange={(v) => setSelectedFlight(v)}>
              <SelectTrigger className="w-48 bg-slate-950 border-slate-800 text-xs font-mono">
                <SelectValue placeholder="Select Flight" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="a00001">AAL100 (JFK → LHR)</SelectItem>
                <SelectItem value="a00002">DAL220 (ATL → CDG)</SelectItem>
                <SelectItem value="a00003">BAW178 (JFK → LHR)</SelectItem>
              </SelectContent>
            </Select>

            {track && (
              <Badge variant="warning" className="font-mono text-[10px]">
                {track.aircraftType} • {track.origin} → {track.destination}
              </Badge>
            )}
          </div>

          {/* Playback Controls & Speed */}
          <div className="flex items-center gap-2">
            <Button
              onClick={handleRewind}
              variant="outline"
              size="icon"
              className="h-8 w-8 bg-slate-950 border-slate-800 hover:bg-slate-800"
              aria-label="Rewind to start"
            >
              <RotateCcw className="w-4 h-4 text-slate-300" />
            </Button>

            <Button
              onClick={handleTogglePlay}
              variant="default"
              size="sm"
              className="h-8 bg-cyan-600 hover:bg-cyan-500 text-white font-semibold gap-1.5 px-4"
            >
              {playbackState.isPlaying ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
              <span>{playbackState.isPlaying ? "Pause" : "Play"}</span>
            </Button>

            {/* Speed Selector */}
            <div className="flex items-center bg-slate-950 border border-slate-800 rounded-lg p-0.5 text-xs font-mono ml-2">
              {[1, 2, 5, 10, 30].map((s) => (
                <button
                  key={s}
                  onClick={() => handleSetSpeed(s)}
                  className={`px-2 py-1 rounded transition-colors ${
                    playbackState.speedMultiplier === s
                      ? "bg-cyan-600 text-white font-bold"
                      : "text-slate-400 hover:text-slate-200"
                  }`}
                >
                  {s}x
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Timeline Scrubber */}
        <div className="space-y-2">
          <div className="flex items-center justify-between text-xs font-mono text-slate-400">
            <span className="flex items-center gap-1.5">
              <FastForward className="w-3.5 h-3.5 text-cyan-400" /> Timeline Position:
            </span>
            <span className="text-white font-semibold">
              {currentWp ? new Date(currentWp.timestamp).toUTCString() : "00:00:00 UTC"}
            </span>
          </div>

          <input
            type="range"
            min={0}
            max={Math.max(0, playbackState.totalWaypoints - 1)}
            value={playbackState.currentIndex}
            onChange={handleSeek}
            className="w-full accent-cyan-500 bg-slate-950 h-2 rounded-lg cursor-pointer"
          />

          <div className="flex justify-between text-[10px] font-mono text-slate-500">
            <span>Start: {track ? new Date(track.startTime).toLocaleTimeString() : "--:--"}</span>
            <span>Step {playbackState.currentIndex + 1} of {playbackState.totalWaypoints}</span>
            <span>End: {track ? new Date(track.endTime).toLocaleTimeString() : "--:--"}</span>
          </div>
        </div>
      </div>

      {/* Current Waypoint Status Metrics */}
      {currentWp && (
        <div className="p-4 bg-slate-900/60 border border-slate-800 rounded-xl grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs font-mono">
          <div className="p-2.5 bg-slate-950/60 border border-slate-800/80 rounded space-y-0.5">
            <span className="text-slate-500 text-[10px]">COORDINATES</span>
            <span className="text-white font-bold block">{currentWp.lat.toFixed(4)}°, {currentWp.lon.toFixed(4)}°</span>
          </div>

          <div className="p-2.5 bg-slate-950/60 border border-slate-800/80 rounded space-y-0.5">
            <span className="text-slate-500 text-[10px]">ALTITUDE</span>
            <span className="text-cyan-400 font-bold block">{currentWp.altitudeFt.toLocaleString()} ft</span>
          </div>

          <div className="p-2.5 bg-slate-950/60 border border-slate-800/80 rounded space-y-0.5">
            <span className="text-slate-500 text-[10px]">GROUND SPEED</span>
            <span className="text-purple-400 font-bold block">{currentWp.groundSpeedKt} kts</span>
          </div>

          <div className="p-2.5 bg-slate-950/60 border border-slate-800/80 rounded space-y-0.5">
            <span className="text-slate-500 text-[10px]">TRACK HEADING</span>
            <span className="text-white font-bold block">{currentWp.headingDeg}°</span>
          </div>
        </div>
      )}

      {/* Trajectory Profile Charts (Recharts) */}
      {track && (
        <FlightPlaybackCharts
          waypoints={track.waypoints}
          currentIndex={playbackState.currentIndex}
        />
      )}
    </div>
  );
}
