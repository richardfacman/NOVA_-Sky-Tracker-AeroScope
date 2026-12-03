"use client";

import React, { useState, useEffect } from "react";
import { Bell, ShieldAlert, Plus, RefreshCw, CheckCircle2, Clock } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { toast } from "sonner";

interface WatchlistItem {
  id: string;
  targetType: string;
  targetValue: string;
  notes?: string;
}

interface Watchlist {
  id: string;
  name: string;
  description?: string;
  items?: WatchlistItem[];
}

export default function AlertsPage() {
  const [watchlists, setWatchlists] = useState<Watchlist[]>([]);
  const [loading, setLoading] = useState(true);
  const [evaluating, setEvaluating] = useState(false);
  const [newWatchlistName, setNewWatchlistName] = useState("");

  const fetchWatchlists = async () => {
    setLoading(true);
    try {
      const res = await fetch("/api/watchlists");
      const json = await res.json();
      if (res.ok && Array.isArray(json.data)) {
        setWatchlists(json.data);
      }
    } catch {
      // Fallback
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchWatchlists();
  }, []);

  const handleCreateWatchlist = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newWatchlistName.trim()) return;

    try {
      const res = await fetch("/api/watchlists", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name: newWatchlistName }),
      });

      if (res.ok) {
        toast.success(`Watchlist "${newWatchlistName}" created.`);
        setNewWatchlistName("");
        fetchWatchlists();
      } else {
        const json = await res.json();
        toast.error(json.error?.message || "Failed to create watchlist. Sign in required.");
      }
    } catch {
      toast.error("Network error creating watchlist.");
    }
  };

  const handleEvaluateAlerts = async () => {
    setEvaluating(true);
    try {
      const res = await fetch("/api/alerts/evaluate", { method: "POST" });
      const json = await res.json();
      if (res.ok && json.data) {
        toast.success("Background evaluation cycle completed", {
          description: `Processed ${json.data.evaluatedRules || 0} rules. Dispatched ${json.data.delivered || 0} notifications (${json.data.deduplicated || 0} deduplicated).`,
        });
      }
    } catch {
      toast.error("Failed to run alert evaluation.");
    } finally {
      setEvaluating(false);
    }
  };

  return (
    <div className="space-y-8 max-w-5xl mx-auto">
      {/* Page Header */}
      <div className="pb-4 border-b border-slate-800 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <Bell className="w-6 h-6 text-cyan-400" />
            Watchlists & Custom In-App Alerts
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            Configure target watchlists, status triggers, and emergency squawk alerts.
          </p>
        </div>

        <Button
          onClick={handleEvaluateAlerts}
          disabled={evaluating}
          variant="default"
          className="bg-cyan-600 hover:bg-cyan-500 text-white gap-2"
        >
          <RefreshCw className={`w-4 h-4 ${evaluating ? "animate-spin" : ""}`} />
          Run Background Alert Sweep
        </Button>
      </div>

      {/* Requirement 4 Compliance Notice */}
      <div className="p-4 bg-slate-900/80 border border-slate-800 rounded-xl flex items-start gap-3 text-xs text-slate-300">
        <Clock className="w-4 h-4 text-cyan-400 shrink-0 mt-0.5" />
        <div>
          <strong className="text-slate-100 block mb-0.5">Evaluation Interval Notice:</strong>
          In-app alert notifications are checked periodically via background evaluation worker cycles based on ingested telemetry feeds. Instant real-time delivery is not guaranteed.
        </div>
      </div>

      {/* Watchlist Creation Form */}
      <div className="p-5 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        <h3 className="text-sm font-semibold text-slate-200 flex items-center gap-2">
          <Plus className="w-4 h-4 text-cyan-400" /> Create New Watchlist
        </h3>

        <form onSubmit={handleCreateWatchlist} className="flex gap-3">
          <Input
            value={newWatchlistName}
            onChange={(e) => setNewWatchlistName(e.target.value)}
            placeholder="Watchlist Name (e.g. European Cargo Fleet, Squawk 7700 Targets)..."
            className="bg-slate-950 border-slate-800 text-xs flex-1"
          />
          <Button type="submit" variant="secondary" size="sm">
            Create Watchlist
          </Button>
        </form>
      </div>

      {/* Watchlists Display Grid */}
      <div className="space-y-4">
        <h2 className="text-base font-bold text-slate-200 flex items-center gap-2">
          <ShieldAlert className="w-4 h-4 text-cyan-400" /> Active Watchlists ({watchlists.length})
        </h2>

        {loading ? (
          <div className="p-8 text-center text-slate-500 text-xs">Loading user watchlists...</div>
        ) : watchlists.length === 0 ? (
          <div className="p-8 bg-slate-900/40 border border-slate-800 rounded-xl text-center space-y-2">
            <Bell className="w-8 h-8 text-slate-600 mx-auto" />
            <p className="text-sm text-slate-300 font-semibold">No Watchlists Configured</p>
            <p className="text-xs text-slate-500 max-w-sm mx-auto">
              Create a watchlist above or click the &quot;Watch&quot; button in the Flight Detail Panel to track specific aircraft.
            </p>
          </div>
        ) : (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {watchlists.map((w) => (
              <div key={w.id} className="p-4 bg-slate-900/60 border border-slate-800 rounded-xl space-y-3">
                <div className="flex items-center justify-between">
                  <h4 className="font-semibold text-slate-100">{w.name}</h4>
                  <Badge variant="outline" className="text-[10px] border-slate-700">
                    {w.items?.length || 0} Targets
                  </Badge>
                </div>

                <div className="space-y-1.5 pt-2 border-t border-slate-800">
                  {(!w.items || w.items.length === 0) ? (
                    <p className="text-xs text-slate-500 italic">No targets added to this watchlist.</p>
                  ) : (
                    w.items.map((item) => (
                      <div key={item.id} className="flex items-center justify-between text-xs p-2 bg-slate-950/60 rounded border border-slate-800/80">
                        <span className="font-mono font-semibold text-cyan-400">{item.targetValue}</span>
                        <Badge variant="secondary" className="text-[9px]">
                          {item.targetType}
                        </Badge>
                      </div>
                    ))
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Pre-configured Alert Rules */}
      <div className="p-5 bg-slate-900/60 border border-slate-800 rounded-xl space-y-3">
        <h3 className="text-sm font-semibold text-slate-200">Active Alert Evaluation Rules</h3>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs text-slate-300">
          <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
            <span className="font-semibold text-amber-300 flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5 text-amber-400" /> Emergency Squawk (7700)
            </span>
            <p className="text-[11px] text-slate-400">Triggers in-app notification when an aircraft squawks emergency code 7700.</p>
          </div>

          <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
            <span className="font-semibold text-cyan-300 flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5 text-cyan-400" /> Status Change Vector
            </span>
            <p className="text-[11px] text-slate-400">Triggers when tracked watchlist flights transition status to LANDED or DEPARTED.</p>
          </div>

          <div className="p-3 bg-slate-950/60 border border-slate-800/80 rounded-lg space-y-1">
            <span className="font-semibold text-purple-300 flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5 text-purple-400" /> Airport METAR Weather
            </span>
            <p className="text-[11px] text-slate-400">Triggers when destination airport encounters SIGMET weather condition updates.</p>
          </div>
        </div>
      </div>
    </div>
  );
}
