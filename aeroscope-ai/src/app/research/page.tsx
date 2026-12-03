"use client";

import React, { useState } from "react";
import { Microscope, Plus, MapPin, Calendar, Info, CheckCircle2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { toast } from "sonner";

interface ResearchProject {
  id: string;
  title: string;
  description: string;
  minLat: number;
  maxLat: number;
  minLon: number;
  maxLon: number;
  startTime: string;
  endTime: string;
  createdAt: string;
}

export default function ResearchPage() {
  const [projects, setProjects] = useState<ResearchProject[]>([
    {
      id: "proj_01",
      title: "North Atlantic Oceanic Corridor Airspace Density Study",
      description: "Analysis of High-Level Airway (NAT HLA) trajectory density and entry point latency.",
      minLat: 45.0,
      maxLat: 65.0,
      minLon: -60.0,
      maxLon: -10.0,
      startTime: "2026-02-01T00:00",
      endTime: "2026-02-28T23:59",
      createdAt: new Date().toLocaleDateString(),
    },
  ]);

  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [minLat, setMinLat] = useState("30.0");
  const [maxLat, setMaxLat] = useState("50.0");
  const [minLon, setMinLon] = useState("-90.0");
  const [maxLon, setMaxLon] = useState("-60.0");
  const [startTime, setStartTime] = useState("2026-03-01T00:00");
  const [endTime, setEndTime] = useState("2026-03-02T23:59");

  const handleCreateProject = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim()) {
      toast.error("Project title is required.");
      return;
    }

    const newProj: ResearchProject = {
      id: `proj_${Date.now()}`,
      title,
      description,
      minLat: Number(minLat),
      maxLat: Number(maxLat),
      minLon: Number(minLon),
      maxLon: Number(maxLon),
      startTime,
      endTime,
      createdAt: new Date().toLocaleDateString(),
    };

    setProjects([newProj, ...projects]);
    setTitle("");
    setDescription("");
    toast.success("Spatial research project saved successfully.");
  };

  return (
    <div className="space-y-6 max-w-6xl mx-auto">
      {/* Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Microscope className="w-6 h-6 text-purple-400" />
            Spatial Aviation Research Projects
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Configure research bounding boxes, define observation time horizons, and analyze spatial quality notes.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Create Project Form */}
        <form onSubmit={handleCreateProject} className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4 shadow-xl h-fit">
          <h2 className="text-sm font-bold text-white flex items-center gap-2 border-b border-slate-800 pb-2">
            <Plus className="w-4 h-4 text-purple-400" /> Save Research Project
          </h2>

          <div className="space-y-1.5">
            <label className="text-xs text-slate-400 font-medium">Project Title</label>
            <Input
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              placeholder="e.g. JFK Terminal Radar Vector Analysis"
              className="bg-slate-950 border-slate-800 text-xs"
            />
          </div>

          <div className="space-y-1.5">
            <label className="text-xs text-slate-400 font-medium">Description & Methodology</label>
            <textarea
              value={description}
              onChange={(e: React.ChangeEvent<HTMLTextAreaElement>) => setDescription(e.target.value)}
              placeholder="Research objective and sampling methodology..."
              className="w-full p-2.5 rounded-md bg-slate-950 border border-slate-800 text-xs focus:outline-none focus:ring-2 focus:ring-cyan-500 h-20 text-slate-200 resize-none"
            />
          </div>

          {/* Bounding Box Inputs */}
          <div className="space-y-2">
            <label className="text-xs text-slate-400 font-medium flex items-center gap-1">
              <MapPin className="w-3.5 h-3.5 text-cyan-400" /> Bounding Box Coordinates (°Lat, °Lon)
            </label>

            <div className="grid grid-cols-2 gap-2">
              <Input
                type="number"
                step="0.1"
                value={minLat}
                onChange={(e) => setMinLat(e.target.value)}
                placeholder="Min Lat"
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
              <Input
                type="number"
                step="0.1"
                value={maxLat}
                onChange={(e) => setMaxLat(e.target.value)}
                placeholder="Max Lat"
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
              <Input
                type="number"
                step="0.1"
                value={minLon}
                onChange={(e) => setMinLon(e.target.value)}
                placeholder="Min Lon"
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
              <Input
                type="number"
                step="0.1"
                value={maxLon}
                onChange={(e) => setMaxLon(e.target.value)}
                placeholder="Max Lon"
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>
          </div>

          {/* Time Horizon Inputs */}
          <div className="space-y-2">
            <label className="text-xs text-slate-400 font-medium flex items-center gap-1">
              <Calendar className="w-3.5 h-3.5 text-cyan-400" /> Time Range Horizon
            </label>

            <div className="grid grid-cols-1 gap-2">
              <Input
                type="datetime-local"
                value={startTime}
                onChange={(e) => setStartTime(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
              <Input
                type="datetime-local"
                value={endTime}
                onChange={(e) => setEndTime(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>
          </div>

          <Button type="submit" className="w-full bg-purple-600 hover:bg-purple-500 text-white font-semibold text-xs gap-1.5">
            <Plus className="w-4 h-4" /> Save Research Project
          </Button>
        </form>

        {/* Saved Projects & Data Quality Notes */}
        <div className="lg:col-span-2 space-y-6">
          {/* Data Quality Methodology Notes Card */}
          <div className="p-4 bg-slate-900/80 border border-slate-800 rounded-xl space-y-2 text-xs text-slate-300">
            <div className="flex items-center gap-2 border-b border-slate-800 pb-2">
              <Info className="w-4 h-4 text-cyan-400 shrink-0" />
              <strong className="text-white font-semibold">Data Quality & Sensor Methodology Notes</strong>
            </div>

            <ul className="space-y-1.5 list-disc list-inside text-slate-400 leading-relaxed text-[11px]">
              <li>
                <strong className="text-slate-200">ADS-B Ground Station Density:</strong> Oceanic regions (&gt; 200 NM offshore) rely on satellite ADS-B with ~15–30s latency compared to 1s terrestrial feeds.
              </li>
              <li>
                <strong className="text-slate-200">Terrain Occlusion:</strong> Low-altitude vectors (&lt; 3,000 ft AGL) in mountainous terrain may experience line-of-sight signal dropouts.
              </li>
              <li>
                <strong className="text-slate-200">Timestamp Synchronization:</strong> Telemetry timestamps reflect GPS UTC time. Stale flags (`stale: true`) trigger when feed update gap exceeds 60 seconds.
              </li>
            </ul>
          </div>

          {/* Projects Directory */}
          <div className="space-y-4">
            <h2 className="text-sm font-bold text-white uppercase tracking-wider">Active Spatial Research Projects ({projects.length})</h2>

            {projects.map((p) => (
              <div key={p.id} className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-3 shadow-xl text-xs">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <h3 className="text-sm font-bold text-white">{p.title}</h3>
                    <p className="text-slate-400 mt-1">{p.description}</p>
                  </div>
                  <Badge variant="outline" className="font-mono text-[10px] border-slate-800 text-purple-300">
                    Created {p.createdAt}
                  </Badge>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2 border-t border-slate-800 font-mono text-[11px]">
                  <div className="p-2 bg-slate-950 border border-slate-800 rounded space-y-0.5">
                    <span className="text-slate-500 text-[10px] flex items-center gap-1">
                      <MapPin className="w-3 h-3 text-cyan-400" /> BOUNDS
                    </span>
                    <span className="text-slate-200 block">
                      {p.minLat}°, {p.minLon}° $\to$ {p.maxLat}°, {p.maxLon}°
                    </span>
                  </div>

                  <div className="p-2 bg-slate-950 border border-slate-800 rounded space-y-0.5">
                    <span className="text-slate-500 text-[10px] flex items-center gap-1">
                      <Calendar className="w-3 h-3 text-purple-400" /> TIME HORIZON
                    </span>
                    <span className="text-slate-200 block">
                      {p.startTime.replace("T", " ")} $\to$ {p.endTime.replace("T", " ")}
                    </span>
                  </div>
                </div>

                <div className="flex justify-end pt-1">
                  <Badge variant="success" className="text-[10px] gap-1">
                    <CheckCircle2 className="w-3 h-3" /> SAMPLING ACTIVE
                  </Badge>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
