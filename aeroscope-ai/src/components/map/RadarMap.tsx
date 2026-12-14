"use client";

import React, { useEffect, useRef, useState, useCallback } from "react";
import { useSearchParams } from "next/navigation";
import maplibregl from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { AircraftPosition, FlightDetail } from "@/types";
import { DataSourceBadge, DataSourceType } from "@/components/shared/DataSourceBadge";
import { FreshnessLabel } from "@/components/shared/FreshnessLabel";
import { FlightDetailPanel } from "@/components/flights/FlightDetailPanel";
import { FlightFilters, FilterState } from "@/components/flights/FlightFilters";
import { MapLegend } from "@/components/map/MapLegend";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { formatOrUnavailable } from "@/lib/utils";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import {
  ZoomIn,
  ZoomOut,
  RotateCcw,
  List,
  Map as MapIcon,
  Plane,
  AlertTriangle,
  RefreshCw,
} from "lucide-react";

const DEFAULT_CENTER: [number, number] = [-73.98513, 40.748817]; // NYC default
const DEFAULT_ZOOM = 7;

const INITIAL_FILTERS: FilterState = {
  searchQuery: "",
  airline: "ALL",
  minAltitude: "",
  maxAltitude: "",
  minSpeed: "",
  maxSpeed: "",
  status: "ALL",
};

export default function RadarMap() {
  const searchParams = useSearchParams();

  const mapContainerRef = useRef<HTMLDivElement>(null);
  const mapRef = useRef<maplibregl.Map | null>(null);
  const abortControllerRef = useRef<AbortController | null>(null);

  // Telemetry & Data
  const [aircraft, setAircraft] = useState<AircraftPosition[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [dataSource, setDataSource] = useState<DataSourceType>("STALE");
  const [lastUpdate, setLastUpdate] = useState<number | null>(null);
  const [stale, setStale] = useState<boolean>(false);

  // Selection & Details
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [selectedAircraft, setSelectedAircraft] = useState<AircraftPosition | null>(null);
  const [flightDetail, setFlightDetail] = useState<FlightDetail | null>(null);
  const [detailLoading, setDetailLoading] = useState<boolean>(false);
  const [following, setFollowing] = useState<boolean>(false);

  // Filters, Map Style & Units
  const [filters, setFilters] = useState<FilterState>(INITIAL_FILTERS);
  const [altitudeUnit, setAltitudeUnit] = useState<"ft" | "m">("ft");
  const [speedUnit, setSpeedUnit] = useState<"kt" | "kmh">("kt");
  const [viewMode, setViewMode] = useState<"map" | "table">("map");
  const [mapStyle, setMapStyle] = useState<string>("https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json");

  // Load URL query parameter ?flight=ID on load
  useEffect(() => {
    const flightParam = searchParams.get("flight");
    if (flightParam) {
      setSelectedId(flightParam);
    }
  }, [searchParams]);

  // Load preferences from localStorage
  useEffect(() => {
    try {
      const savedUnits = localStorage.getItem("aeroscope_units");
      if (savedUnits) {
        const parsed = JSON.parse(savedUnits);
        if (parsed.altitudeUnit) setAltitudeUnit(parsed.altitudeUnit);
        if (parsed.speedUnit) setSpeedUnit(parsed.speedUnit);
      }
    } catch {
      // Ignore
    }
  }, []);

  const handleToggleAltitudeUnit = () => {
    const next = altitudeUnit === "ft" ? "m" : "ft";
    setAltitudeUnit(next);
    localStorage.setItem("aeroscope_units", JSON.stringify({ altitudeUnit: next, speedUnit }));
  };

  const handleToggleSpeedUnit = () => {
    const next = speedUnit === "kt" ? "kmh" : "kt";
    setSpeedUnit(next);
    localStorage.setItem("aeroscope_units", JSON.stringify({ altitudeUnit, speedUnit: next }));
  };

  // Fetch flight positions in bounds
  const fetchTelemetry = useCallback(async () => {
    if (!mapRef.current && viewMode === "map") return;

    if (abortControllerRef.current) {
      abortControllerRef.current.abort();
    }
    abortControllerRef.current = new AbortController();

    setLoading(true);
    setError(null);

    let bboxParam = "-90,30,-65,50";

    if (mapRef.current) {
      const bounds = mapRef.current.getBounds();
      const north = bounds.getNorth();
      const south = bounds.getSouth();
      const east = bounds.getEast();
      const west = bounds.getWest();

      bboxParam = `${west.toFixed(4)},${south.toFixed(4)},${east.toFixed(4)},${north.toFixed(4)}`;
    }

    try {
      const res = await fetch(`/api/flights/live?bbox=${bboxParam}`, {
        signal: abortControllerRef.current.signal,
      });

      const json = await res.json();

      if (!res.ok) {
        setError(json.error?.message || "Failed to fetch telemetry.");
        setLoading(false);
        return;
      }

      setAircraft(json.data || []);
      setDataSource(json.source || "LIVE");
      setLastUpdate(json.fetchedAt || Date.now());
      setStale(Boolean(json.stale));
      setLoading(false);
    } catch (err: unknown) {
      if (err instanceof Error && err.name === "AbortError") return;
      setError("Network error connecting to telemetry service.");
      setLoading(false);
    }
  }, [viewMode]);

  // Initial fetch on mount
  useEffect(() => {
    fetchTelemetry();
  }, [fetchTelemetry]);

  // Fetch flight details ONLY when selectedId changes (NOT on every aircraft poll tick)
  useEffect(() => {
    if (!selectedId) {
      setSelectedAircraft(null);
      setFlightDetail(null);
      return;
    }

    const fetchDetail = async () => {
      setDetailLoading(true);
      try {
        const res = await fetch(`/api/flights/${encodeURIComponent(selectedId)}`);
        const json = await res.json();
        if (res.ok && json.data) {
          setFlightDetail(json.data);
          if (json.data.position) setSelectedAircraft(json.data.position);
        }
      } catch {
        // Fallback
      } finally {
        setDetailLoading(false);
      }
    };

    fetchDetail();
  }, [selectedId]);

  // Sync selectedId with URL ?flight=ID
  const handleSelectAircraft = useCallback((target: AircraftPosition) => {
    setSelectedId(target.id);
    setSelectedAircraft(target);

    // Update URL query parameter immediately
    if (typeof window !== "undefined") {
      const url = new URL(window.location.href);
      url.searchParams.set("flight", target.id);
      window.history.pushState({}, "", url.toString());
    }

    // Fly map to aircraft position if on map view
    if (mapRef.current && target.lat !== null && target.lat !== undefined && target.lon !== null && target.lon !== undefined) {
      mapRef.current.flyTo({
        center: [target.lon, target.lat],
        zoom: Math.max(mapRef.current.getZoom(), 8),
      });
    }
  }, []);

  const handleCloseDetailPanel = () => {
    setSelectedId(null);
    setSelectedAircraft(null);
    setFlightDetail(null);
    setFollowing(false);

    // Remove ?flight from URL
    if (typeof window !== "undefined") {
      const url = new URL(window.location.href);
      url.searchParams.delete("flight");
      window.history.pushState({}, "", url.toString());
    }
  };

  // Filter aircraft list according to FilterState
  const availableAirlines = Array.from(
    new Set(aircraft.map((a) => a.operator).filter(Boolean) as string[])
  ).sort();

  const filteredAircraft = aircraft.filter((a) => {
    // Search query filter
    if (filters.searchQuery.trim()) {
      const q = filters.searchQuery.toLowerCase();
      const match =
        a.id.toLowerCase().includes(q) ||
        (a.callsign && a.callsign.toLowerCase().includes(q)) ||
        (a.flightNumber && a.flightNumber.toLowerCase().includes(q)) ||
        (a.registration && a.registration.toLowerCase().includes(q)) ||
        (a.operator && a.operator.toLowerCase().includes(q)) ||
        (a.origin && a.origin.toLowerCase().includes(q)) ||
        (a.destination && a.destination.toLowerCase().includes(q));
      if (!match) return false;
    }

    // Airline filter
    if (filters.airline !== "ALL" && a.operator !== filters.airline) {
      return false;
    }

    // Status filter
    if (filters.status !== "ALL" && a.status !== filters.status) {
      return false;
    }

    // Altitude range filter
    if (filters.minAltitude && a.altitudeFt !== null && a.altitudeFt !== undefined && a.altitudeFt < Number(filters.minAltitude)) {
      return false;
    }
    if (filters.maxAltitude && a.altitudeFt !== null && a.altitudeFt !== undefined && a.altitudeFt > Number(filters.maxAltitude)) {
      return false;
    }

    // Speed range filter
    if (filters.minSpeed && a.groundSpeedKt !== null && a.groundSpeedKt !== undefined && a.groundSpeedKt < Number(filters.minSpeed)) {
      return false;
    }
    if (filters.maxSpeed && a.groundSpeedKt !== null && a.groundSpeedKt !== undefined && a.groundSpeedKt > Number(filters.maxSpeed)) {
      return false;
    }

    return true;
  });

  // Map initialization
  useEffect(() => {
    if (!mapContainerRef.current || mapRef.current || viewMode !== "map") return;

    let initialCenter = DEFAULT_CENTER;
    let initialZoom = DEFAULT_ZOOM;

    try {
      const savedCenter = localStorage.getItem("aeroscope_map_center");
      const savedZoom = localStorage.getItem("aeroscope_map_zoom");
      if (savedCenter) initialCenter = JSON.parse(savedCenter);
      if (savedZoom) initialZoom = JSON.parse(savedZoom);
    } catch {
      // Default
    }

    const styleUrl =
      process.env.NEXT_PUBLIC_MAP_STYLE_URL ||
      "https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json";

    const map = new maplibregl.Map({
      container: mapContainerRef.current,
      style: styleUrl,
      center: initialCenter,
      zoom: initialZoom,
      attributionControl: { compact: true },
    });

    map.addControl(new maplibregl.NavigationControl({ showCompass: false }), "bottom-right");
    map.addControl(new maplibregl.ScaleControl({ unit: "metric" }), "bottom-left");

    let debounceTimer: NodeJS.Timeout | null = null;
    map.on("moveend", () => {
      try {
        const center = map.getCenter();
        localStorage.setItem("aeroscope_map_center", JSON.stringify([center.lng, center.lat]));
        localStorage.setItem("aeroscope_map_zoom", JSON.stringify(map.getZoom()));
      } catch {
        // Ignore
      }

      if (debounceTimer) clearTimeout(debounceTimer);
      debounceTimer = setTimeout(() => {
        fetchTelemetry();
      }, 500);
    });

    map.on("load", () => {
      // Add source for aircraft positions
      map.addSource("aircraft-source", {
        type: "geojson",
        data: { type: "FeatureCollection", features: [] },
        cluster: true,
        clusterMaxZoom: 6,
        clusterRadius: 50,
      });

      // Add source for selected flight trajectory line
      map.addSource("trajectory-source", {
        type: "geojson",
        data: { type: "FeatureCollection", features: [] },
      });

      // Trajectory Line Layer
      map.addLayer({
        id: "trajectory-line",
        type: "line",
        source: "trajectory-source",
        paint: {
          "line-color": "#38bdf8",
          "line-width": 3,
          "line-dasharray": [2, 2],
        },
      });

      // Conditional Verified Weather Precipitation Overlay
      const weatherTileUrl = process.env.NEXT_PUBLIC_WEATHER_TILE_URL;
      if (weatherTileUrl) {
        map.addSource("nexrad-weather-source", {
          type: "raster",
          tiles: [weatherTileUrl],
          tileSize: 256,
          attribution: "OpenWeatherMap / NOAA Precipitation Radar Data",
        });

        map.addLayer(
          {
            id: "nexrad-weather-layer",
            type: "raster",
            source: "nexrad-weather-source",
            paint: { "raster-opacity": 0.45 },
          },
          "trajectory-line"
        );
      }

      // Clusters
      map.addLayer({
        id: "clusters",
        type: "circle",
        source: "aircraft-source",
        filter: ["has", "point_count"],
        paint: {
          "circle-color": "#0ea5e9",
          "circle-radius": ["step", ["get", "point_count"], 18, 10, 24, 50, 32],
          "circle-opacity": 0.85,
          "circle-stroke-width": 2,
          "circle-stroke-color": "#38bdf8",
        },
      });

      map.addLayer({
        id: "cluster-count",
        type: "symbol",
        source: "aircraft-source",
        filter: ["has", "point_count"],
        layout: {
          "text-field": "{point_count_abbreviated}",
          "text-size": 12,
        },
        paint: { "text-color": "#ffffff" },
      });

      // Unclustered aircraft points
      map.addLayer({
        id: "unclustered-point",
        type: "circle",
        source: "aircraft-source",
        filter: ["!", ["has", "point_count"]],
        paint: {
          "circle-color": [
            "case",
            ["==", ["get", "id"], selectedId || ""],
            "#f59e0b", // Highlight selected target in amber
            "#06b6d4",
          ],
          "circle-radius": [
            "case",
            ["==", ["get", "id"], selectedId || ""],
            9,
            6,
          ],
          "circle-stroke-width": 2,
          "circle-stroke-color": "#ffffff",
        },
      });

      map.on("click", "unclustered-point", (e) => {
        if (!e.features || e.features.length === 0) return;
        const props = e.features[0].properties as AircraftPosition;
        if (props) handleSelectAircraft(props);
      });

      map.on("mouseenter", "unclustered-point", () => {
        map.getCanvas().style.cursor = "pointer";
      });
      map.on("mouseleave", "unclustered-point", () => {
        map.getCanvas().style.cursor = "";
      });

      fetchTelemetry();
    });

    mapRef.current = map;

    return () => {
      map.remove();
      mapRef.current = null;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [viewMode, fetchTelemetry, handleSelectAircraft]);

  // Update GeoJSON source when filteredAircraft or selectedId changes
  useEffect(() => {
    if (!mapRef.current) return;
    const source = mapRef.current.getSource("aircraft-source") as maplibregl.GeoJSONSource;
    if (!source) return;

    const features: GeoJSON.Feature<GeoJSON.Point>[] = filteredAircraft
      .filter((a) => a.lat !== null && a.lon !== null)
      .map((a) => ({
        type: "Feature",
        geometry: { type: "Point", coordinates: [a.lon!, a.lat!] },
        properties: { ...a },
      }));

    source.setData({ type: "FeatureCollection", features });

    // Update point selection highlight style
    if (mapRef.current.getLayer("unclustered-point")) {
      mapRef.current.setPaintProperty("unclustered-point", "circle-color", [
        "case",
        ["==", ["get", "id"], selectedId || ""],
        "#f59e0b",
        "#06b6d4",
      ]);
      mapRef.current.setPaintProperty("unclustered-point", "circle-radius", [
        "case",
        ["==", ["get", "id"], selectedId || ""],
        9,
        6,
      ]);
    }
  }, [filteredAircraft, selectedId]);

  // Update Trajectory Line when flightDetail waypoints change
  useEffect(() => {
    if (!mapRef.current) return;
    const trajSource = mapRef.current.getSource("trajectory-source") as maplibregl.GeoJSONSource;
    if (!trajSource) return;

    if (flightDetail && flightDetail.routeWaypoints.length > 0) {
      const coords = flightDetail.routeWaypoints.map((wp) => [wp.lon, wp.lat]);
      trajSource.setData({
        type: "FeatureCollection",
        features: [
          {
            type: "Feature",
            geometry: { type: "LineString", coordinates: coords },
            properties: {},
          },
        ],
      });
    } else {
      trajSource.setData({ type: "FeatureCollection", features: [] });
    }
  }, [flightDetail]);

  // Follow aircraft mode loop
  useEffect(() => {
    if (following && selectedAircraft && mapRef.current && selectedAircraft.lat !== null && selectedAircraft.lat !== undefined && selectedAircraft.lon !== null && selectedAircraft.lon !== undefined) {
      mapRef.current.panTo([selectedAircraft.lon, selectedAircraft.lat], { duration: 500 });
    }
  }, [following, selectedAircraft]);

  // 15-second telemetry auto refetch
  useEffect(() => {
    const interval = setInterval(() => {
      fetchTelemetry();
    }, 15000);
    return () => clearInterval(interval);
  }, [fetchTelemetry]);

  const handleResetView = () => {
    if (mapRef.current) {
      mapRef.current.flyTo({ center: DEFAULT_CENTER, zoom: DEFAULT_ZOOM });
    }
  };

  const formatAlt = (altFt: number | null) => {
    if (altFt === null || altFt === undefined) return "Unavailable";
    return altitudeUnit === "m" ? `${Math.round(altFt * 0.3048)} m` : `${altFt.toLocaleString()} ft`;
  };

  const formatSpd = (spdKt: number | null) => {
    if (spdKt === null || spdKt === undefined) return "Unavailable";
    return speedUnit === "kmh" ? `${Math.round(spdKt * 1.852)} km/h` : `${spdKt} kts`;
  };

  return (
    <div className="flex flex-col gap-3 w-full">
      {/* Search & Filter Controls */}
      <FlightFilters
        filters={filters}
        onFilterChange={(updated) => setFilters((prev) => ({ ...prev, ...updated }))}
        onResetFilters={() => setFilters(INITIAL_FILTERS)}
        availableAirlines={availableAirlines}
        onSelectSearchResult={handleSelectAircraft}
      />

      {/* Main Canvas Shell */}
      <div className="flex flex-col md:flex-row h-[calc(100vh-12rem)] w-full rounded-xl border border-slate-800 bg-slate-950 overflow-hidden relative shadow-2xl gap-0">
        {/* Map Canvas / List Area */}
        <div className="flex-1 relative w-full h-full overflow-hidden flex flex-col">
          {/* Top Status Bar */}
          <div className="p-3 bg-slate-900/90 backdrop-blur-md border-b border-slate-800 flex flex-wrap items-center justify-between gap-3 z-10 shrink-0">
            <div className="flex items-center gap-2">
              <DataSourceBadge type={dataSource} />
              <FreshnessLabel timestamp={lastUpdate} />
              {stale && (
                <Badge variant="destructive" className="gap-1 text-[10px] py-0.5">
                  <AlertTriangle className="w-3 h-3" /> STALE FEED
                </Badge>
              )}
            </div>

            <div className="flex items-center gap-2 flex-wrap">
              <div className="flex items-center bg-slate-950 border border-slate-800 rounded-lg p-0.5 text-xs">
                <button
                  onClick={handleToggleAltitudeUnit}
                  className="px-2 py-1 rounded-md hover:bg-slate-800 text-slate-300 font-mono"
                  title="Toggle Altitude Unit"
                >
                  Alt: <strong className="text-cyan-400">{altitudeUnit.toUpperCase()}</strong>
                </button>
                <div className="w-px h-3 bg-slate-800" />
                <button
                  onClick={handleToggleSpeedUnit}
                  className="px-2 py-1 rounded-md hover:bg-slate-800 text-slate-300 font-mono"
                  title="Toggle Speed Unit"
                >
                  Spd: <strong className="text-cyan-400">{speedUnit.toUpperCase()}</strong>
                </button>
              </div>

              {/* Map Style Switcher */}
              <div className="w-32">
                <Select
                  value={mapStyle}
                  onValueChange={(val) => {
                    setMapStyle(val);
                    if (mapRef.current) {
                      const map = mapRef.current;
                      map.setStyle(val);
                      map.once("style.load", () => {
                        if (!map.getSource("aircraft-source")) {
                          map.addSource("aircraft-source", {
                            type: "geojson",
                            data: { type: "FeatureCollection", features: [] },
                            cluster: true,
                            clusterMaxZoom: 6,
                            clusterRadius: 50,
                          });
                        }
                        if (!map.getSource("trajectory-source")) {
                          map.addSource("trajectory-source", {
                            type: "geojson",
                            data: { type: "FeatureCollection", features: [] },
                          });
                        }
                        if (!map.getLayer("trajectory-line")) {
                          map.addLayer({
                            id: "trajectory-line",
                            type: "line",
                            source: "trajectory-source",
                            paint: {
                              "line-color": "#38bdf8",
                              "line-width": 3,
                              "line-dasharray": [2, 2],
                            },
                          });
                        }
                        if (!map.getLayer("clusters")) {
                          map.addLayer({
                            id: "clusters",
                            type: "circle",
                            source: "aircraft-source",
                            filter: ["has", "point_count"],
                            paint: {
                              "circle-color": "#0ea5e9",
                              "circle-radius": ["step", ["get", "point_count"], 18, 10, 24, 50, 32],
                              "circle-opacity": 0.85,
                              "circle-stroke-width": 2,
                              "circle-stroke-color": "#38bdf8",
                            },
                          });
                        }
                        if (!map.getLayer("cluster-count")) {
                          map.addLayer({
                            id: "cluster-count",
                            type: "symbol",
                            source: "aircraft-source",
                            filter: ["has", "point_count"],
                            layout: {
                              "text-field": "{point_count_abbreviated}",
                              "text-size": 12,
                            },
                            paint: { "text-color": "#ffffff" },
                          });
                        }
                        if (!map.getLayer("unclustered-point")) {
                          map.addLayer({
                            id: "unclustered-point",
                            type: "circle",
                            source: "aircraft-source",
                            filter: ["!", ["has", "point_count"]],
                            paint: {
                              "circle-color": [
                                "case",
                                ["==", ["get", "id"], selectedId || ""],
                                "#f59e0b",
                                "#06b6d4",
                              ],
                              "circle-radius": [
                                "case",
                                ["==", ["get", "id"], selectedId || ""],
                                9,
                                6,
                              ],
                              "circle-stroke-width": 2,
                              "circle-stroke-color": "#ffffff",
                            },
                          });
                        }
                        fetchTelemetry();
                      });
                    }
                  }}
                >
                  <SelectTrigger className="h-8 bg-slate-950 border-slate-800 text-xs">
                    <SelectValue placeholder="Map Style" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="https://basemaps.cartocdn.com/gl/dark-matter-gl-style/style.json">Dark Matter</SelectItem>
                    <SelectItem value="https://basemaps.cartocdn.com/gl/positron-gl-style/style.json">Positron Light</SelectItem>
                    <SelectItem value="https://basemaps.cartocdn.com/gl/voyager-gl-style/style.json">Voyager Terrain</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <Button
                onClick={() => fetchTelemetry()}
                variant="outline"
                size="sm"
                disabled={loading}
                className="h-8 border-slate-800 bg-slate-950 hover:bg-slate-800 text-slate-200"
              >
                <RefreshCw className={`w-3.5 h-3.5 mr-1 ${loading ? "animate-spin text-cyan-400" : ""}`} />
                Refresh
              </Button>

              <div className="flex items-center bg-slate-950 border border-slate-800 rounded-lg p-0.5">
                <button
                  onClick={() => setViewMode("map")}
                  className={`p-1.5 rounded-md text-xs flex items-center gap-1 transition-colors ${
                    viewMode === "map" ? "bg-cyan-600/20 text-cyan-400 font-semibold" : "text-slate-400 hover:text-slate-200"
                  }`}
                >
                  <MapIcon className="w-3.5 h-3.5" />
                  <span>Canvas</span>
                </button>
                <button
                  onClick={() => setViewMode("table")}
                  className={`p-1.5 rounded-md text-xs flex items-center gap-1 transition-colors ${
                    viewMode === "table" ? "bg-cyan-600/20 text-cyan-400 font-semibold" : "text-slate-400 hover:text-slate-200"
                  }`}
                >
                  <List className="w-3.5 h-3.5" />
                  <span>List ({filteredAircraft.length})</span>
                </button>
              </div>
            </div>
          </div>

          {/* Map Container */}
          <div className="flex-1 relative w-full h-full overflow-hidden">
            {error && (
              <div className="absolute top-4 left-1/2 -translate-x-1/2 z-20 bg-red-950/90 border border-red-500/40 text-red-200 text-xs px-4 py-2 rounded-lg shadow-lg flex items-center gap-2">
                <AlertTriangle className="w-4 h-4 text-red-400" />
                <span>{error}</span>
              </div>
            )}

            <div
              ref={mapContainerRef}
              className={`w-full h-full ${viewMode === "map" ? "block" : "hidden"}`}
            />

            {/* Map Legend Overlay */}
            {viewMode === "map" && (
              <div className="absolute left-4 bottom-8 z-10 hidden sm:block">
                <MapLegend />
              </div>
            )}

            {/* Map Zoom Controls */}
            {viewMode === "map" && (
              <div className="absolute right-4 top-4 z-10 flex flex-col gap-1.5">
                <Button
                  onClick={() => mapRef.current?.zoomIn()}
                  variant="outline"
                  size="icon"
                  className="h-8 w-8 bg-slate-900/90 border-slate-800 hover:bg-slate-800 text-slate-200"
                  aria-label="Zoom in"
                >
                  <ZoomIn className="w-4 h-4" />
                </Button>
                <Button
                  onClick={() => mapRef.current?.zoomOut()}
                  variant="outline"
                  size="icon"
                  className="h-8 w-8 bg-slate-900/90 border-slate-800 hover:bg-slate-800 text-slate-200"
                  aria-label="Zoom out"
                >
                  <ZoomOut className="w-4 h-4" />
                </Button>
                <Button
                  onClick={handleResetView}
                  variant="outline"
                  size="icon"
                  className="h-8 w-8 bg-slate-900/90 border-slate-800 hover:bg-slate-800 text-slate-200"
                  aria-label="Reset map view"
                >
                  <RotateCcw className="w-4 h-4" />
                </Button>
              </div>
            )}

            {/* Accessible Table List View */}
            {viewMode === "table" && (
              <div className="w-full h-full p-4 overflow-y-auto bg-slate-950 text-slate-100 space-y-4">
                <div className="border border-slate-800 rounded-lg overflow-x-auto">
                  <table className="w-full text-left text-xs text-slate-300">
                    <thead className="bg-slate-900 border-b border-slate-800 text-slate-400 font-medium">
                      <tr>
                        <th className="p-3">Ident / Callsign</th>
                        <th className="p-3">Flight / Reg</th>
                        <th className="p-3">Type / Carrier</th>
                        <th className="p-3">Route</th>
                        <th className="p-3">Altitude</th>
                        <th className="p-3">Speed</th>
                        <th className="p-3">Heading</th>
                        <th className="p-3">Source</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-800/60">
                      {filteredAircraft.length === 0 ? (
                        <tr>
                          <td colSpan={8} className="p-8 text-center text-slate-500">
                            No aircraft found matching filters.
                          </td>
                        </tr>
                      ) : (
                        filteredAircraft.map((a) => {
                          const isSelected = a.id === selectedId;
                          return (
                            <tr
                              key={a.id}
                              onClick={() => handleSelectAircraft(a)}
                              className={`cursor-pointer transition-colors ${
                                isSelected ? "bg-cyan-950/40 border-l-2 border-l-cyan-400 font-medium" : "hover:bg-slate-900/80"
                              }`}
                            >
                              <td className="p-3 font-semibold text-cyan-400 flex items-center gap-2">
                                <Plane className="w-3.5 h-3.5 text-cyan-400 shrink-0" />
                                <span>{formatOrUnavailable(a.callsign || a.id)}</span>
                              </td>
                              <td className="p-3">
                                {formatOrUnavailable(a.flightNumber)}
                                {a.registration && <span className="text-slate-500 text-[10px] block">{a.registration}</span>}
                              </td>
                              <td className="p-3">
                                {formatOrUnavailable(a.aircraftType)}
                                {a.operator && <span className="text-slate-400 text-[10px] block">{a.operator}</span>}
                              </td>
                              <td className="p-3 font-mono text-[11px]">
                                {formatOrUnavailable(a.origin)} → {formatOrUnavailable(a.destination)}
                              </td>
                              <td className="p-3">{formatAlt(a.altitudeFt ?? null)}</td>
                              <td className="p-3">{formatSpd(a.groundSpeedKt ?? null)}</td>
                              <td className="p-3">{formatOrUnavailable(a.headingDeg, (h) => `${Math.round(h)}°`)}</td>
                              <td className="p-3">
                                <Badge variant="outline" className="text-[10px] py-0 px-1.5 border-slate-700">
                                  {a.source}
                                </Badge>
                              </td>
                            </tr>
                          );
                        })
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Selected Aircraft Detail Panel (Side on Desktop, Bottom Sheet overlay on Mobile) */}
        {selectedAircraft && (
          <div className="z-30 shrink-0 p-2 md:p-3 max-w-full">
            <FlightDetailPanel
              selectedAircraft={selectedAircraft}
              flightDetail={flightDetail}
              loading={detailLoading}
              onClose={handleCloseDetailPanel}
              following={following}
              onToggleFollow={() => setFollowing((prev) => !prev)}
              altitudeUnit={altitudeUnit}
              speedUnit={speedUnit}
            />
          </div>
        )}
      </div>
    </div>
  );
}
