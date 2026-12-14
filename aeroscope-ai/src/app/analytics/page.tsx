"use client";

import React, { useState, useEffect } from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip as RechartsTooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from "recharts";
import { BarChart3, Download, RefreshCw, Building2, Tag, Calendar, Database } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Badge } from "@/components/ui/badge";
import { DataSourceBadge } from "@/components/shared/DataSourceBadge";
import { EmptyState } from "@/components/shared/EmptyState";
import { AircraftPosition } from "@/types";
import seedData from "../../../database/seed/demo-flights.json";
import {
  aggregateHourlyTraffic,
  aggregateAirportMovements,
  aggregateRouteFrequency,
  aggregateAirlineDistribution,
} from "@/lib/analyticsAggregator";
import { exportAnalyticsCsv } from "@/lib/analyticsExporter";

const COLORS = ["#0ea5e9", "#10b981", "#a855f7", "#f59e0b", "#ec4899", "#3b82f6"];

export default function AnalyticsPage() {
  const [rawFlights, setRawFlights] = useState<AircraftPosition[]>([]);
  const [loading, setLoading] = useState(true);

  // Filters
  const [dateRange, setDateRange] = useState("24h");
  const [selectedAirport, setSelectedAirport] = useState("ALL");
  const [selectedAirline, setSelectedAirline] = useState("ALL");
  const [selectedType, setSelectedType] = useState("ALL");

  const fetchTelemetryData = async () => {
    setLoading(true);
    try {
      const res = await fetch("/api/flights/search?q=");
      const json = await res.json();
      if (res.ok && Array.isArray(json.data)) {
        setRawFlights(json.data);
      } else {
        setRawFlights(seedData as unknown as AircraftPosition[]);
      }
    } catch {
      setRawFlights(seedData as unknown as AircraftPosition[]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchTelemetryData();
  }, []);

  // Filter raw flights
  const now = Date.now();
  const periodWindowMs =
    dateRange === "24h"
      ? 24 * 3600 * 1000
      : dateRange === "7d"
      ? 7 * 86400 * 1000
      : dateRange === "30d"
      ? 30 * 86400 * 1000
      : 0;

  const filteredFlights = rawFlights.filter((f) => {
    if (periodWindowMs > 0 && f.sourceTimestamp) {
      if (now - f.sourceTimestamp > periodWindowMs) {
        return false;
      }
    }

    if (selectedAirport !== "ALL") {
      const apt = selectedAirport.toUpperCase();
      if (f.origin?.toUpperCase() !== apt && f.destination?.toUpperCase() !== apt) {
        return false;
      }
    }

    if (selectedAirline !== "ALL" && f.operator !== selectedAirline) {
      return false;
    }

    if (selectedType !== "ALL" && f.aircraftType !== selectedType) {
      return false;
    }

    return true;
  });

  // Aggregated Chart Data
  const hourlyData = aggregateHourlyTraffic(filteredFlights);
  const airportData = aggregateAirportMovements(filteredFlights);
  const routeData = aggregateRouteFrequency(filteredFlights);
  const airlineData = aggregateAirlineDistribution(filteredFlights);

  const availableAirports = Array.from(
    new Set(rawFlights.flatMap((f) => [f.origin, f.destination]).filter(Boolean) as string[])
  ).sort();

  const availableAirlines = Array.from(
    new Set(rawFlights.map((f) => f.operator).filter(Boolean) as string[])
  ).sort();

  const availableTypes = Array.from(
    new Set(rawFlights.map((f) => f.aircraftType).filter(Boolean) as string[])
  ).sort();

  const handleExportCsv = () => {
    exportAnalyticsCsv(hourlyData, airportData, routeData, airlineData);
  };

  return (
    <div className="space-y-6 max-w-7xl mx-auto">
      {/* Header Bar */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <BarChart3 className="w-6 h-6 text-cyan-400" />
            Airspace Analytics Lab
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Real-time traffic metrics, sector density, airport throughput, and route frequency.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <Button
            onClick={handleExportCsv}
            disabled={filteredFlights.length === 0}
            variant="outline"
            size="sm"
            className="border-slate-800 bg-slate-900 text-slate-200 text-xs gap-1.5"
          >
            <Download className="w-3.5 h-3.5 text-cyan-400" /> Export CSV Analytics
          </Button>

          <Button
            onClick={fetchTelemetryData}
            variant="outline"
            size="sm"
            disabled={loading}
            className="border-slate-800 bg-slate-900 text-slate-200 text-xs"
          >
            <RefreshCw className={`w-3.5 h-3.5 mr-1 ${loading ? "animate-spin text-cyan-400" : ""}`} />
            Sync
          </Button>
        </div>
      </div>

      {/* Filter Toolbar */}
      <div className="p-4 bg-slate-900/80 border border-slate-800 rounded-xl flex flex-wrap items-center gap-3 text-xs shadow-lg">
        <div className="flex items-center gap-2">
          <Calendar className="w-4 h-4 text-slate-500" />
          <Select value={dateRange} onValueChange={setDateRange}>
            <SelectTrigger className="w-32 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="Period" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="24h">Last 24 Hours</SelectItem>
              <SelectItem value="7d">Last 7 Days</SelectItem>
              <SelectItem value="30d">Last 30 Days</SelectItem>
            </SelectContent>
          </Select>
        </div>

        <div className="flex items-center gap-2">
          <Building2 className="w-4 h-4 text-slate-500" />
          <Select value={selectedAirport} onValueChange={setSelectedAirport}>
            <SelectTrigger className="w-40 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="All Airports" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Airports</SelectItem>
              {availableAirports.map((apt) => (
                <SelectItem key={apt} value={apt}>{apt}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div className="flex items-center gap-2">
          <Tag className="w-4 h-4 text-slate-500" />
          <Select value={selectedAirline} onValueChange={setSelectedAirline}>
            <SelectTrigger className="w-44 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="All Airlines" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Airlines</SelectItem>
              {availableAirlines.map((al) => (
                <SelectItem key={al} value={al}>{al}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div className="flex items-center gap-2">
          <Select value={selectedType} onValueChange={setSelectedType}>
            <SelectTrigger className="w-36 bg-slate-950 border-slate-800 text-xs">
              <SelectValue placeholder="All Types" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="ALL">All Types</SelectItem>
              {availableTypes.map((type) => (
                <SelectItem key={type} value={type}>{type}</SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        <div className="ml-auto flex items-center gap-2">
          <DataSourceBadge type="DEMO" />
          <Badge variant="outline" className="font-mono text-slate-400 border-slate-800">
            Sample Size: <strong className="text-white ml-1">{filteredFlights.length}</strong>
          </Badge>
        </div>
      </div>

      {/* Main Charts Grid */}
      {filteredFlights.length === 0 ? (
        <EmptyState
          icon={Database}
          title="No Telemetry Metrics Match Filters"
          description="Try adjusting your airport, airline, or aircraft type filters to view airspace analytics."
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {/* Chart 1: Hourly Traffic */}
          <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-2">
              <div>
                <h3 className="text-sm font-bold text-white">Hourly Traffic Distribution</h3>
                <span className="text-[10px] text-slate-400">Period: {dateRange.toUpperCase()} • Units: Flights / Hour</span>
              </div>
              <Badge variant="outline" className="text-[10px] border-slate-800 text-slate-400">
                Sample: {filteredFlights.length} flights
              </Badge>
            </div>

            <div className="h-52 w-full pt-2">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={hourlyData}>
                  <XAxis dataKey="hour" stroke="#64748b" fontSize={10} tickLine={false} />
                  <YAxis stroke="#64748b" fontSize={10} tickLine={false} />
                  <RechartsTooltip
                    contentStyle={{ backgroundColor: "#0f172a", borderColor: "#1e293b", borderRadius: "0.5rem", fontSize: "0.75rem" }}
                  />
                  <Bar dataKey="flights" fill="#0ea5e9" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Chart 2: Airport Movements */}
          <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-2">
              <div>
                <h3 className="text-sm font-bold text-white">Airport Arrivals vs. Departures</h3>
                <span className="text-[10px] text-slate-400">Period: {dateRange.toUpperCase()} • Units: Movements</span>
              </div>
              <Badge variant="outline" className="text-[10px] border-slate-800 text-slate-400">
                Top 8 Airport Hubs
              </Badge>
            </div>

            <div className="h-52 w-full pt-2">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={airportData}>
                  <XAxis dataKey="airport" stroke="#64748b" fontSize={10} tickLine={false} />
                  <YAxis stroke="#64748b" fontSize={10} tickLine={false} />
                  <RechartsTooltip
                    contentStyle={{ backgroundColor: "#0f172a", borderColor: "#1e293b", borderRadius: "0.5rem", fontSize: "0.75rem" }}
                  />
                  <Bar dataKey="arrivals" name="Arrivals" fill="#10b981" radius={[4, 4, 0, 0]} />
                  <Bar dataKey="departures" name="Departures" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Chart 3: Route Frequency */}
          <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-2">
              <div>
                <h3 className="text-sm font-bold text-white">Route Corridor Frequency</h3>
                <span className="text-[10px] text-slate-400">Period: {dateRange.toUpperCase()} • Units: Corridors</span>
              </div>
              <Badge variant="outline" className="text-[10px] border-slate-800 text-slate-400">
                Top Flight Routes
              </Badge>
            </div>

            <div className="h-52 w-full pt-2">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={routeData} layout="vertical">
                  <XAxis type="number" stroke="#64748b" fontSize={10} tickLine={false} />
                  <YAxis dataKey="route" type="category" stroke="#64748b" fontSize={10} tickLine={false} width={80} />
                  <RechartsTooltip
                    contentStyle={{ backgroundColor: "#0f172a", borderColor: "#1e293b", borderRadius: "0.5rem", fontSize: "0.75rem" }}
                  />
                  <Bar dataKey="count" fill="#a855f7" radius={[0, 4, 4, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Chart 4: Airline Distribution */}
          <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl">
            <div className="flex items-center justify-between border-b border-slate-800 pb-2">
              <div>
                <h3 className="text-sm font-bold text-white">Airline Fleet Distribution</h3>
                <span className="text-[10px] text-slate-400">Period: {dateRange.toUpperCase()} • Units: Fleet Count</span>
              </div>
              <Badge variant="outline" className="text-[10px] border-slate-800 text-slate-400">
                Top Operators
              </Badge>
            </div>

            <div className="h-52 w-full pt-2 flex items-center justify-center">
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={airlineData}
                    dataKey="count"
                    nameKey="airline"
                    cx="50%"
                    cy="50%"
                    outerRadius={65}
                    innerRadius={35}
                    label={({ name }) => String(name).split(" ")[0]}
                  >
                    {airlineData.map((_, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <RechartsTooltip
                    contentStyle={{ backgroundColor: "#0f172a", borderColor: "#1e293b", borderRadius: "0.5rem", fontSize: "0.75rem" }}
                  />
                </PieChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
