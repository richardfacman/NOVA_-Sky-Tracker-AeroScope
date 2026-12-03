"use client";

import React, { useState } from "react";
import Link from "next/link";
import { Plane, Search, PanelLeftClose, PanelLeftOpen, Sparkles } from "lucide-react";
import { Button } from "@/components/ui/button";
import { DataSourceBadge } from "@/components/shared/DataSourceBadge";
import { SearchOverlay } from "./SearchOverlay";

interface TopBarProps {
  sidebarCollapsed: boolean;
  onToggleSidebar: () => void;
}

export function TopBar({ sidebarCollapsed, onToggleSidebar }: TopBarProps) {
  const [searchOpen, setSearchOpen] = useState(false);

  return (
    <>
      <header className="h-14 border-b border-slate-800 bg-slate-900/90 backdrop-blur-md px-4 flex items-center justify-between sticky top-0 z-40">
        {/* Left Side: Collapse Button + Brand */}
        <div className="flex items-center gap-3">
          <Button
            onClick={onToggleSidebar}
            variant="ghost"
            size="icon"
            className="hidden md:flex text-slate-400 hover:text-slate-100 hover:bg-slate-800 h-8 w-8"
            aria-label={sidebarCollapsed ? "Expand sidebar" : "Collapse sidebar"}
          >
            {sidebarCollapsed ? (
              <PanelLeftOpen className="w-4 h-4" />
            ) : (
              <PanelLeftClose className="w-4 h-4" />
            )}
          </Button>

          <Link href="/radar" className="flex items-center gap-2.5 group">
            <div className="p-1.5 bg-cyan-600/20 border border-cyan-500/30 rounded-lg text-cyan-400 group-hover:bg-cyan-500/30 transition-colors">
              <Plane className="w-4 h-4" />
            </div>
            <span className="font-extrabold text-base tracking-tight text-white group-hover:text-cyan-400 transition-colors">
              AeroScope <span className="text-cyan-400 font-mono text-xs px-1 py-0.5 bg-cyan-500/10 border border-cyan-500/20 rounded">AI</span>
            </span>
          </Link>
        </div>

        {/* Center: Search Bar Trigger */}
        <button
          onClick={() => setSearchOpen(true)}
          className="flex items-center gap-2 px-3 py-1.5 bg-slate-950/80 border border-slate-800 hover:border-slate-700 rounded-lg text-slate-400 hover:text-slate-200 text-xs transition-colors w-44 md:w-64 justify-between"
        >
          <span className="flex items-center gap-2">
            <Search className="w-3.5 h-3.5 text-slate-500" />
            <span className="truncate">Search flights...</span>
          </span>
          <kbd className="hidden sm:inline-block px-1.5 py-0.5 text-[10px] bg-slate-800 border border-slate-700 rounded text-slate-400 font-mono">
            ⌘K
          </kbd>
        </button>

        {/* Right Side: Telemetry Status & Actions */}
        <div className="flex items-center gap-2">
          <div className="hidden sm:block">
            <DataSourceBadge type="LIVE" />
          </div>

          <Link href="/copilot">
            <Button
              variant="outline"
              size="sm"
              className="h-8 px-2.5 text-xs border-slate-800 bg-slate-950 hover:bg-slate-800 text-slate-200"
            >
              <Sparkles className="w-3.5 h-3.5 text-purple-400 mr-1" />
              <span className="hidden md:inline">Copilot</span>
            </Button>
          </Link>
        </div>
      </header>

      <SearchOverlay open={searchOpen} onOpenChange={setSearchOpen} />
    </>
  );
}
