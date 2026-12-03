"use client";

import React from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { NAV_ITEMS, NavItem } from "@/lib/navigation";
import { cn } from "@/lib/utils";
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/components/ui/tooltip";

interface SidebarProps {
  collapsed: boolean;
}

export function Sidebar({ collapsed }: SidebarProps) {
  const pathname = usePathname();

  const categories: { key: NavItem["category"]; label: string }[] = [
    { key: "main", label: "Core Operations" },
    { key: "analytics", label: "Spatial & Analytics" },
    { key: "community", label: "Knowledge & Feeds" },
    { key: "system", label: "System & Settings" },
  ];

  return (
    <aside
      className={cn(
        "hidden md:flex flex-col border-r border-slate-800 bg-slate-900/60 transition-all duration-200 shrink-0 select-none",
        collapsed ? "w-16" : "w-60"
      )}
    >
      <TooltipProvider delayDuration={100}>
        <div className="flex-1 overflow-y-auto py-3 space-y-4">
          {categories.map((cat) => {
            const items = NAV_ITEMS.filter((item) => item.category === cat.key);
            if (items.length === 0) return null;

            return (
              <div key={cat.key} className="px-2 space-y-1">
                {!collapsed && (
                  <div className="px-3 py-1 text-[10px] font-bold text-slate-500 tracking-wider uppercase">
                    {cat.label}
                  </div>
                )}

                {items.map((item) => {
                  const isActive = pathname === item.href;
                  const Icon = item.icon;

                  const linkContent = (
                    <Link
                      href={item.href}
                      className={cn(
                        "flex items-center gap-3 px-3 py-2 rounded-lg text-xs font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-cyan-500",
                        isActive
                          ? "bg-cyan-600/20 text-cyan-300 border border-cyan-500/30 font-semibold"
                          : "text-slate-400 hover:text-slate-100 hover:bg-slate-800/80"
                      )}
                    >
                      <Icon className={cn("w-4 h-4 shrink-0", isActive ? "text-cyan-400" : "text-slate-400")} />
                      {!collapsed && <span className="truncate">{item.label}</span>}
                    </Link>
                  );

                  if (collapsed) {
                    return (
                      <Tooltip key={item.href}>
                        <TooltipTrigger asChild>{linkContent}</TooltipTrigger>
                        <TooltipContent side="right">
                          <p className="font-semibold">{item.label}</p>
                          <p className="text-[10px] text-slate-400">{item.description}</p>
                        </TooltipContent>
                      </Tooltip>
                    );
                  }

                  return <React.Fragment key={item.href}>{linkContent}</React.Fragment>;
                })}
              </div>
            );
          })}
        </div>
      </TooltipProvider>

      {/* Footer Info */}
      {!collapsed && (
        <div className="p-3 border-t border-slate-800 text-[11px] text-slate-500 flex items-center justify-between">
          <span>Version 0.1.0</span>
          <span className="font-mono text-cyan-400/80">ADS-B v2</span>
        </div>
      )}
    </aside>
  );
}
