"use client";

import React, { useState } from "react";
import { Radio, Plus, MapPin, CheckCircle2, AlertCircle } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Badge } from "@/components/ui/badge";
import { toast } from "sonner";

interface ReceiverStation {
  id: string;
  stationCode: string;
  name: string;
  operator: string;
  lat: number;
  lon: number;
  altitudeM: number;
  status: "ONLINE" | "MAINTENANCE" | "STANDBY";
  lastPing: string;
}

export default function ReceiversPage() {
  const [stations, setStations] = useState<ReceiverStation[]>([
    {
      id: "st_01",
      stationCode: "ADS-B-JFK-01",
      name: "JFK Terminal Receiver Tower",
      operator: "AeroScope Community Network",
      lat: 40.6413,
      lon: -73.7781,
      altitudeM: 25,
      status: "ONLINE",
      lastPing: new Date().toLocaleTimeString(),
    },
    {
      id: "st_02",
      stationCode: "ADS-B-LHR-02",
      name: "Heathrow West ADS-B Receiver",
      operator: "UK Air Traffic Group",
      lat: 51.47,
      lon: -0.4543,
      altitudeM: 40,
      status: "ONLINE",
      lastPing: new Date().toLocaleTimeString(),
    },
  ]);

  const [stationCode, setStationCode] = useState("");
  const [name, setName] = useState("");
  const [operator, setOperator] = useState("");
  const [lat, setLat] = useState("40.7128");
  const [lon, setLon] = useState("-74.0060");
  const [altitudeM, setAltitudeM] = useState("30");
  const [status, setStatus] = useState<"ONLINE" | "MAINTENANCE" | "STANDBY">("ONLINE");
  const [submitting, setSubmitting] = useState(false);

  const handleRegisterReceiver = (e: React.FormEvent) => {
    e.preventDefault();
    if (!stationCode.trim() || !name.trim()) {
      toast.error("Station code and name are required.");
      return;
    }

    setSubmitting(true);

    const newStation: ReceiverStation = {
      id: `st_${Date.now()}`,
      stationCode,
      name,
      operator: operator || "Private Station Feeder",
      lat: Number(lat),
      lon: Number(lon),
      altitudeM: Number(altitudeM),
      status,
      lastPing: new Date().toLocaleTimeString(),
    };

    setStations([newStation, ...stations]);
    setStationCode("");
    setName("");
    setOperator("");
    setSubmitting(false);
    toast.success(`Receiver Station "${stationCode}" registered successfully.`);
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Radio className="w-6 h-6 text-cyan-400" />
            ADS-B Receiver Station Network
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Register feeder receiver stations, inspect station coordinates, and monitor feeder ping connectivity.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Register Station Form */}
        <form onSubmit={handleRegisterReceiver} className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4 shadow-xl h-fit">
          <h2 className="text-sm font-bold text-white flex items-center gap-2 border-b border-slate-800 pb-2">
            <Plus className="w-4 h-4 text-cyan-400" /> Register ADS-B Receiver
          </h2>

          <div className="space-y-1.5">
            <label className="text-xs text-slate-400 font-medium">Station Code (Unique ID)</label>
            <Input
              value={stationCode}
              onChange={(e) => setStationCode(e.target.value)}
              placeholder="e.g. ADS-B-DAC-01"
              className="bg-slate-950 border-slate-800 text-xs font-mono"
            />
          </div>

          <div className="space-y-1.5">
            <label className="text-xs text-slate-400 font-medium">Station Name</label>
            <Input
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g. Dhaka Shahjalal Feeder Station"
              className="bg-slate-950 border-slate-800 text-xs"
            />
          </div>

          <div className="space-y-1.5">
            <label className="text-xs text-slate-400 font-medium">Operator Name</label>
            <Input
              value={operator}
              onChange={(e) => setOperator(e.target.value)}
              placeholder="e.g. Bangladesh Aviation Group"
              className="bg-slate-950 border-slate-800 text-xs"
            />
          </div>

          <div className="grid grid-cols-2 gap-2">
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Latitude (°)</label>
              <Input
                type="number"
                step="0.0001"
                value={lat}
                onChange={(e) => setLat(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>

            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Longitude (°)</label>
              <Input
                type="number"
                step="0.0001"
                value={lon}
                onChange={(e) => setLon(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-2">
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Elevation (m)</label>
              <Input
                type="number"
                value={altitudeM}
                onChange={(e) => setAltitudeM(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>

            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Initial Status</label>
              <Select value={status} onValueChange={(v: "ONLINE" | "MAINTENANCE" | "STANDBY") => setStatus(v)}>
                <SelectTrigger className="bg-slate-950 border-slate-800 text-xs">
                  <SelectValue placeholder="Status" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ONLINE">Online Active</SelectItem>
                  <SelectItem value="STANDBY">Standby Mode</SelectItem>
                  <SelectItem value="MAINTENANCE">Maintenance</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>

          <Button type="submit" disabled={submitting} className="w-full bg-cyan-600 hover:bg-cyan-500 text-white font-semibold text-xs gap-1.5">
            <Plus className="w-4 h-4" /> Register Station
          </Button>
        </form>

        {/* Registered Stations Directory */}
        <div className="lg:col-span-2 space-y-4">
          <h2 className="text-sm font-bold text-white uppercase tracking-wider">Registered Receiver Stations ({stations.length})</h2>

          <div className="grid grid-cols-1 gap-4">
            {stations.map((st) => (
              <div key={st.id} className="p-4 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl text-xs">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <div className="flex items-center gap-2">
                      <h3 className="text-sm font-bold text-white">{st.name}</h3>
                      <Badge variant={st.status === "ONLINE" ? "success" : "warning"} className="text-[10px] py-0 px-2 font-mono">
                        {st.status}
                      </Badge>
                    </div>
                    <p className="text-[11px] text-slate-400 mt-0.5">Code: <span className="font-mono text-cyan-300">{st.stationCode}</span> • Operator: {st.operator}</p>
                  </div>
                </div>

                <div className="grid grid-cols-3 gap-2 pt-2 border-t border-slate-800 font-mono text-[11px] text-slate-300">
                  <div className="p-2 bg-slate-950 border border-slate-800 rounded">
                    <span className="text-slate-500 text-[10px] block">GEOLOCATION</span>
                    <span className="text-white flex items-center gap-1 mt-0.5">
                      <MapPin className="w-3 h-3 text-cyan-400" /> {st.lat.toFixed(4)}°, {st.lon.toFixed(4)}°
                    </span>
                  </div>

                  <div className="p-2 bg-slate-950 border border-slate-800 rounded">
                    <span className="text-slate-500 text-[10px] block">ELEVATION</span>
                    <span className="text-white font-bold block mt-0.5">{st.altitudeM} meters</span>
                  </div>

                  <div className="p-2 bg-slate-950 border border-slate-800 rounded">
                    <span className="text-slate-500 text-[10px] block">LAST PING</span>
                    <span className="text-emerald-400 font-bold block mt-0.5 flex items-center gap-1">
                      {st.status === "ONLINE" ? <CheckCircle2 className="w-3 h-3 text-emerald-400" /> : <AlertCircle className="w-3 h-3 text-amber-400" />}
                      {st.lastPing}
                    </span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
