"use client";

import React, { useState, useEffect } from "react";
import { Settings, Save, MapPin, Gauge, SunMoon, Check } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { toast } from "sonner";

export default function SettingsPage() {
  const [altitudeUnit, setAltitudeUnit] = useState<"ft" | "m">("ft");
  const [speedUnit, setSpeedUnit] = useState<"kt" | "kmh">("kt");
  const [defaultLat, setDefaultLat] = useState("40.7128");
  const [defaultLon, setDefaultLon] = useState("-74.0060");
  const [defaultZoom, setDefaultZoom] = useState("7");
  const [theme, setTheme] = useState("dark");
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    // Load local storage defaults
    const localAlt = localStorage.getItem("aeroscope_altitude_unit") as "ft" | "m";
    const localSpeed = localStorage.getItem("aeroscope_speed_unit") as "kt" | "kmh";
    if (localAlt) setAltitudeUnit(localAlt);
    if (localSpeed) setSpeedUnit(localSpeed);

    // Fetch user preferences from DB if signed in
    const fetchDbPref = async () => {
      try {
        const res = await fetch("/api/user/preferences");
        if (res.ok) {
          const json = await res.json();
          if (json.data) {
            setAltitudeUnit(json.data.altitudeUnit || "ft");
            setSpeedUnit(json.data.speedUnit || "kt");
            setDefaultLat(String(json.data.defaultMapLat || 40.7128));
            setDefaultLon(String(json.data.defaultMapLon || -74.006));
            setDefaultZoom(String(json.data.defaultMapZoom || 7));
            setTheme(json.data.theme || "dark");
          }
        }
      } catch {
        // Fall back to local settings
      }
    };

    fetchDbPref();
  }, []);

  const handleSaveSettings = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setSaved(false);

    // Save to localStorage
    localStorage.setItem("aeroscope_altitude_unit", altitudeUnit);
    localStorage.setItem("aeroscope_speed_unit", speedUnit);

    try {
      const res = await fetch("/api/user/preferences", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          altitudeUnit,
          speedUnit,
          defaultMapLat: Number(defaultLat),
          defaultMapLon: Number(defaultLon),
          defaultMapZoom: Number(defaultZoom),
          theme,
        }),
      });

      if (res.ok) {
        toast.success("Settings saved and synced to account.");
        setSaved(true);
      } else {
        toast.info("Settings saved locally to browser storage.");
      }
    } catch {
      toast.info("Settings saved locally to browser storage.");
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="space-y-6 max-w-4xl mx-auto">
      <div className="pb-4 border-b border-slate-800 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Settings className="w-6 h-6 text-cyan-400" />
            System & User Preferences
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Configure telemetry measurement units, map camera defaults, and account preferences.
          </p>
        </div>
      </div>

      <form onSubmit={handleSaveSettings} className="space-y-6">
        {/* Telemetry Units */}
        <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4">
          <h2 className="text-sm font-bold text-white flex items-center gap-2">
            <Gauge className="w-4 h-4 text-cyan-400" />
            Telemetry Units & Measurement Standards
          </h2>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Altitude Unit</label>
              <Select value={altitudeUnit} onValueChange={(v: "ft" | "m") => setAltitudeUnit(v)}>
                <SelectTrigger className="bg-slate-950 border-slate-800 text-xs">
                  <SelectValue placeholder="Altitude Unit" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ft">Aviation Imperial (Feet - ft)</SelectItem>
                  <SelectItem value="m">Metric System (Meters - m)</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Speed Unit</label>
              <Select value={speedUnit} onValueChange={(v: "kt" | "kmh") => setSpeedUnit(v)}>
                <SelectTrigger className="bg-slate-950 border-slate-800 text-xs">
                  <SelectValue placeholder="Speed Unit" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="kt">Aviation Knots (kts / NM/h)</SelectItem>
                  <SelectItem value="kmh">Kilometers Per Hour (km/h)</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
        </div>

        {/* Map Center & Camera Preferences */}
        <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4">
          <h2 className="text-sm font-bold text-white flex items-center gap-2">
            <MapPin className="w-4 h-4 text-cyan-400" />
            Default Radar Map Viewport Bounds
          </h2>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Latitude (°)</label>
              <Input
                type="number"
                step="0.0001"
                value={defaultLat}
                onChange={(e) => setDefaultLat(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>

            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Longitude (°)</label>
              <Input
                type="number"
                step="0.0001"
                value={defaultLon}
                onChange={(e) => setDefaultLon(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>

            <div className="space-y-1.5">
              <label className="text-xs text-slate-400 font-medium">Initial Zoom Level</label>
              <Input
                type="number"
                min={1}
                max={18}
                value={defaultZoom}
                onChange={(e) => setDefaultZoom(e.target.value)}
                className="bg-slate-950 border-slate-800 text-xs font-mono"
              />
            </div>
          </div>
        </div>

        {/* Theme Settings */}
        <div className="p-5 bg-slate-900/70 border border-slate-800 rounded-xl space-y-4">
          <h2 className="text-sm font-bold text-white flex items-center gap-2">
            <SunMoon className="w-4 h-4 text-cyan-400" />
            Visual Theme & Styling
          </h2>

          <div className="w-64">
            <Select value={theme} onValueChange={setTheme}>
              <SelectTrigger className="bg-slate-950 border-slate-800 text-xs">
                <SelectValue placeholder="Theme" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="dark">Deep Navy & Charcoal Dark Theme</SelectItem>
                <SelectItem value="light">High Contrast Tactical Light Mode</SelectItem>
              </SelectContent>
            </Select>
          </div>
        </div>

        {/* Submit */}
        <div className="flex items-center gap-3 pt-2">
          <Button type="submit" disabled={saving} className="bg-cyan-600 hover:bg-cyan-500 text-white gap-2 px-6">
            {saved ? <Check className="w-4 h-4 text-emerald-300" /> : <Save className="w-4 h-4" />}
            <span>{saving ? "Saving..." : saved ? "Settings Saved" : "Save Preferences"}</span>
          </Button>
        </div>
      </form>
    </div>
  );
}
