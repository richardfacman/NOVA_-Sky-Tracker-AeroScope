"use client";

import React, { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import { ScrollArea } from "@/components/ui/scroll-area";
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from "@/components/ui/tabs";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Toaster } from "@/components/ui/sonner";
import { toast } from "sonner";

import { DataSourceBadge } from "@/components/shared/DataSourceBadge";
import { FreshnessLabel } from "@/components/shared/FreshnessLabel";
import { LoadingSkeleton } from "@/components/shared/LoadingSkeleton";
import { EmptyState } from "@/components/shared/EmptyState";
import { ErrorState } from "@/components/shared/ErrorState";

import { Plane, Search, Settings, Shield, Bell, Moon, Sun, Layers } from "lucide-react";

export default function DesignSystemPage() {
  const [isDarkMode, setIsDarkMode] = useState(true);
  const sampleTimestamp = Date.now() - 12000; // 12s ago

  const toggleTheme = () => {
    setIsDarkMode((prev) => !prev);
    if (typeof document !== "undefined") {
      document.documentElement.classList.toggle("dark");
    }
  };

  return (
    <div className={`min-h-screen ${isDarkMode ? "dark bg-slate-950 text-slate-100" : "bg-slate-50 text-slate-900"} p-8 max-w-7xl mx-auto space-y-12 transition-colors duration-200`}>
      <Toaster />

      {/* Header */}
      <header className="flex flex-col md:flex-row items-start md:items-center justify-between pb-6 border-b border-slate-800 gap-4">
        <div>
          <div className="flex items-center gap-3">
            <h1 className="text-3xl font-extrabold tracking-tight">AeroScope AI Design System</h1>
            <Badge variant="default" className="text-xs font-mono">DEV ONLY</Badge>
          </div>
          <p className="text-sm text-slate-400 mt-1">
            Deep Navy & Charcoal surfaces • Restrained Cyan Accents • High Contrast Typography
          </p>
        </div>

        <Button
          onClick={toggleTheme}
          variant="outline"
          size="sm"
          className="gap-2 border-slate-700 bg-slate-900 hover:bg-slate-800"
        >
          {isDarkMode ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4 text-indigo-400" />}
          Toggle {isDarkMode ? "Light" : "Dark"} Mode
        </Button>
      </header>

      {/* Section 1: Color Palette & Typography */}
      <section className="space-y-4">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400 flex items-center gap-2">
          <Layers className="w-5 h-5" /> 1. Color Palette & Surfaces
        </h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-3">
          <div className="p-4 rounded-lg bg-slate-950 border border-slate-800 text-center space-y-1">
            <div className="text-xs font-mono text-slate-400">#080D1A</div>
            <div className="text-xs font-semibold">Deep Navy Bg</div>
          </div>
          <div className="p-4 rounded-lg bg-slate-900 border border-slate-800 text-center space-y-1">
            <div className="text-xs font-mono text-slate-400">#0D1527</div>
            <div className="text-xs font-semibold">Charcoal Card</div>
          </div>
          <div className="p-4 rounded-lg bg-slate-800 border border-slate-700 text-center space-y-1">
            <div className="text-xs font-mono text-slate-400">#1A2338</div>
            <div className="text-xs font-semibold">Surface Secondary</div>
          </div>
          <div className="p-4 rounded-lg bg-cyan-600 text-white text-center space-y-1 shadow">
            <div className="text-xs font-mono">#0EA5E9</div>
            <div className="text-xs font-semibold">Cyan Accent</div>
          </div>
          <div className="p-4 rounded-lg bg-emerald-950/60 border border-emerald-500/30 text-emerald-400 text-center space-y-1">
            <div className="text-xs font-mono">#10B981</div>
            <div className="text-xs font-semibold">Live / Success</div>
          </div>
          <div className="p-4 rounded-lg bg-amber-950/60 border border-amber-500/30 text-amber-400 text-center space-y-1">
            <div className="text-xs font-mono">#F59E0B</div>
            <div className="text-xs font-semibold">Demo / Warning</div>
          </div>
        </div>
      </section>

      <Separator />

      {/* Section 2: Core Components (Buttons, Badges, Inputs) */}
      <section className="space-y-6">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400">2. Buttons & Inputs</h2>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Button Variants & States</h3>
          <div className="flex flex-wrap items-center gap-3">
            <Button variant="default">Primary Cyan</Button>
            <Button variant="secondary">Secondary</Button>
            <Button variant="outline">Outline</Button>
            <Button variant="ghost">Ghost</Button>
            <Button variant="destructive">Destructive</Button>
            <Button variant="link">Link Button</Button>
            <Button disabled>Disabled</Button>
          </div>
        </div>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Button Sizes</h3>
          <div className="flex flex-wrap items-center gap-3">
            <Button size="sm">Small (sm)</Button>
            <Button size="default">Default</Button>
            <Button size="lg">Large (lg)</Button>
            <Button size="icon" aria-label="Settings"><Settings className="w-4 h-4" /></Button>
          </div>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 max-w-2xl">
          <div className="space-y-1.5">
            <label className="text-xs font-medium text-slate-300">Flight Search Input</label>
            <div className="relative">
              <Search className="absolute left-2.5 top-2.5 w-4 h-4 text-slate-500" />
              <Input placeholder="Enter Callsign or ICAO24 (e.g. AAL123)..." className="pl-9" />
            </div>
          </div>
          <div className="space-y-1.5">
            <label className="text-xs font-medium text-slate-300">Disabled Input State</label>
            <Input disabled value="Telemetry locked" />
          </div>
        </div>
      </section>

      <Separator />

      {/* Section 3: Shared Application Badges & Indicators */}
      <section className="space-y-6">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400">3. Status Indicators & Shared Badges</h2>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Data Source Badges (LIVE, DEMO, STALE with tooltips)</h3>
          <div className="flex flex-wrap items-center gap-4">
            <DataSourceBadge type="LIVE" />
            <DataSourceBadge type="DEMO" />
            <DataSourceBadge type="STALE" />
          </div>
        </div>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Freshness Labels</h3>
          <div className="flex flex-wrap items-center gap-6">
            <FreshnessLabel timestamp={sampleTimestamp} />
            <FreshnessLabel timestamp={Date.now() - 180000} />
            <FreshnessLabel timestamp={null} />
          </div>
        </div>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Standard Badges</h3>
          <div className="flex flex-wrap items-center gap-3">
            <Badge variant="default">Cyan Default</Badge>
            <Badge variant="success">Success</Badge>
            <Badge variant="warning">Warning</Badge>
            <Badge variant="destructive">Destructive</Badge>
            <Badge variant="secondary">Secondary</Badge>
            <Badge variant="outline">Outline</Badge>
          </div>
        </div>
      </section>

      <Separator />

      {/* Section 4: Overlay & Navigation Components (Dialog, Sheet, Tabs, Dropdown, Select) */}
      <section className="space-y-6">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400">4. Modals, Drawers & Selectors</h2>

        <div className="flex flex-wrap items-center gap-4">
          {/* Dialog Modal */}
          <Dialog>
            <DialogTrigger asChild>
              <Button variant="outline">Open Flight Details Modal</Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle className="flex items-center gap-2">
                  <Plane className="w-5 h-5 text-cyan-400" />
                  Flight Telemetry: AAL123
                </DialogTitle>
                <DialogDescription>
                  High-precision spatial coordinates provided by OpenSky Network.
                </DialogDescription>
              </DialogHeader>
              <div className="py-4 space-y-2 text-sm text-slate-300">
                <div className="flex justify-between border-b border-slate-800 pb-1">
                  <span>ICAO24:</span> <span className="font-mono text-cyan-300">a123b4</span>
                </div>
                <div className="flex justify-between border-b border-slate-800 pb-1">
                  <span>Altitude:</span> <span>32,000 ft</span>
                </div>
                <div className="flex justify-between border-b border-slate-800 pb-1">
                  <span>Speed:</span> <span>480 kts</span>
                </div>
                <div className="flex justify-between">
                  <span>Status:</span> <DataSourceBadge type="LIVE" />
                </div>
              </div>
              <DialogFooter>
                <Button variant="default">Close Panel</Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>

          {/* Sheet Drawer */}
          <Sheet>
            <SheetTrigger asChild>
              <Button variant="secondary">Open Airspace Drawer</Button>
            </SheetTrigger>
            <SheetContent side="right">
              <SheetHeader>
                <SheetTitle>Airspace Controls</SheetTitle>
                <SheetDescription>
                  Configure spatial boundaries, height filters, and radar sweeps.
                </SheetDescription>
              </SheetHeader>
              <div className="py-6 space-y-4">
                <div className="space-y-2">
                  <label className="text-xs font-medium text-slate-300">Filter Region</label>
                  <Select defaultValue="na">
                    <SelectTrigger>
                      <SelectValue placeholder="Select Region" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="na">North America (ICAO K/C)</SelectItem>
                      <SelectItem value="eu">Europe (ICAO E/L)</SelectItem>
                      <SelectItem value="asia">Asia-Pacific (ICAO V/R)</SelectItem>
                    </SelectContent>
                  </Select>
                </div>
              </div>
            </SheetContent>
          </Sheet>

          {/* Dropdown Menu */}
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline">Options Dropdown</Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent>
              <DropdownMenuLabel>Airspace Actions</DropdownMenuLabel>
              <DropdownMenuSeparator />
              <DropdownMenuItem><Shield className="w-4 h-4 mr-2 text-cyan-400" /> Export Geolocation</DropdownMenuItem>
              <DropdownMenuItem><Bell className="w-4 h-4 mr-2 text-amber-400" /> Set Proximity Alert</DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>

          {/* Toast Trigger */}
          <Button
            variant="default"
            onClick={() =>
              toast.success("Telemetry synchronized", {
                description: "Ingested 1,240 live flight position vectors.",
              })
            }
          >
            Trigger Toast Notification
          </Button>
        </div>

        {/* Tabs */}
        <div className="space-y-3 max-w-xl">
          <h3 className="text-sm font-semibold text-slate-300">Tabs Component</h3>
          <Tabs defaultValue="live">
            <TabsList className="grid w-full grid-cols-2">
              <TabsTrigger value="live">Live Telemetry</TabsTrigger>
              <TabsTrigger value="history">Flight Logs</TabsTrigger>
            </TabsList>
            <TabsContent value="live" className="p-4 bg-slate-900 border border-slate-800 rounded-lg text-xs text-slate-300">
              Active radar feed scanning airspace sector 4B.
            </TabsContent>
            <TabsContent value="history" className="p-4 bg-slate-900 border border-slate-800 rounded-lg text-xs text-slate-300">
              Historical flight logs indexed in PostGIS database.
            </TabsContent>
          </Tabs>
        </div>
      </section>

      <Separator />

      {/* Section 5: Feedback & Shared States (LoadingSkeleton, EmptyState, ErrorState) */}
      <section className="space-y-6">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400">5. Loading, Empty & Error States</h2>

        <div className="space-y-3">
          <h3 className="text-sm font-semibold text-slate-300">Loading Skeleton Variants</h3>
          <LoadingSkeleton count={3} variant="card" />
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="space-y-2">
            <h3 className="text-sm font-semibold text-slate-300">Empty State</h3>
            <EmptyState
              icon={Plane}
              title="No Airway Targets Selected"
              description="Click on an aircraft marker on the MapLibre canvas or use the search bar to inspect live flight parameters."
              action={<Button variant="outline" size="sm">Search Airspace</Button>}
            />
          </div>

          <div className="space-y-2">
            <h3 className="text-sm font-semibold text-slate-300">Error State</h3>
            <ErrorState
              title="OpenSky Network Disconnected"
              message="The rate limit for anonymous OpenSky requests has been exceeded. Please retry in 30 seconds."
              onRetry={() => toast.info("Retrying telemetry connection...")}
            />
          </div>
        </div>
      </section>

      <Separator />

      {/* Section 6: ScrollArea & Focus Outline Test */}
      <section className="space-y-4">
        <h2 className="text-xl font-bold tracking-tight text-cyan-400">6. Scroll Area & Visible Keyboard Focus Test</h2>
        <p className="text-xs text-slate-400">
          Press <kbd className="px-1.5 py-0.5 bg-slate-800 border border-slate-700 rounded text-slate-200">Tab</kbd> to verify high-contrast cyan focus outline ring states across interactive controls.
        </p>

        <ScrollArea className="h-40 w-full rounded-md border border-slate-800 bg-slate-900/60 p-4">
          <div className="space-y-2 text-xs text-slate-300">
            <h4 className="font-semibold text-white">Airspace Audit Log</h4>
            <p>[14:32:01] Ingested ADS-B packet 0x4B21 with 1,210 position reports.</p>
            <p>[14:32:05] PostGIS ST_DWithin spatial index queried for sectors 12-A and 12-B.</p>
            <p>[14:32:10] Anomaly detector: 0 altitude jumps recorded.</p>
            <p>[14:32:15] OpenSky OAuth client session extended.</p>
            <p>[14:32:20] MapLibre GL layer re-rendered at 60 FPS.</p>
          </div>
        </ScrollArea>
      </section>
    </div>
  );
}
