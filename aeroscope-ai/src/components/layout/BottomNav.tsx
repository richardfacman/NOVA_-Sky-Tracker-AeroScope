"use client";

import React, { useState } from "react";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { NAV_ITEMS } from "@/lib/navigation";
import { MoreHorizontal } from "lucide-react";
import { cn } from "@/lib/utils";
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from "@/components/ui/sheet";

export function BottomNav() {
  const pathname = usePathname();
  const [sheetOpen, setSheetOpen] = useState(false);

  const primaryItems = NAV_ITEMS.filter((item) => item.isPrimaryMobile);
  const secondaryItems = NAV_ITEMS.filter((item) => !item.isPrimaryMobile);

  return (
    <nav className="md:hidden fixed bottom-0 left-0 right-0 h-16 bg-slate-900/95 border-t border-slate-800 backdrop-blur-md z-40 px-2 flex items-center justify-around">
      {primaryItems.map((item) => {
        const isActive = pathname === item.href;
        const Icon = item.icon;

        return (
          <Link
            key={item.href}
            href={item.href}
            className={cn(
              "flex flex-col items-center justify-center w-14 py-1 rounded-lg text-[10px] font-medium transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-cyan-500",
              isActive ? "text-cyan-400 font-semibold" : "text-slate-400 hover:text-slate-200"
            )}
          >
            <Icon className={cn("w-5 h-5 mb-0.5", isActive ? "text-cyan-400" : "text-slate-400")} />
            <span className="truncate max-w-full">{item.label.split(" ")[0]}</span>
          </Link>
        );
      })}

      {/* "More" Sheet Drawer */}
      <Sheet open={sheetOpen} onOpenChange={setSheetOpen}>
        <SheetTrigger asChild>
          <button
            className={cn(
              "flex flex-col items-center justify-center w-14 py-1 rounded-lg text-[10px] font-medium text-slate-400 hover:text-slate-200 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-cyan-500",
              secondaryItems.some((item) => item.href === pathname) && "text-cyan-400 font-semibold"
            )}
          >
            <MoreHorizontal className="w-5 h-5 mb-0.5 text-slate-400" />
            <span>More</span>
          </button>
        </SheetTrigger>
        <SheetContent side="bottom" className="max-h-[80vh] rounded-t-2xl border-t border-slate-800 bg-slate-900 p-4 overflow-y-auto">
          <SheetHeader className="pb-3 border-b border-slate-800">
            <SheetTitle className="text-left text-base text-white">All Navigation Modules</SheetTitle>
            <SheetDescription className="text-left text-xs text-slate-400">
              Access aviation tracking, analytics, community feeds, and system controls.
            </SheetDescription>
          </SheetHeader>

          <div className="py-4 grid grid-cols-2 gap-2">
            {secondaryItems.map((item) => {
              const isActive = pathname === item.href;
              const Icon = item.icon;

              return (
                <Link
                  key={item.href}
                  href={item.href}
                  onClick={() => setSheetOpen(false)}
                  className={cn(
                    "flex items-center gap-3 p-3 rounded-lg text-xs font-medium border transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-cyan-500",
                    isActive
                      ? "bg-cyan-600/20 border-cyan-500/40 text-cyan-300 font-semibold"
                      : "bg-slate-950/60 border-slate-800/80 text-slate-300 hover:bg-slate-800"
                  )}
                >
                  <Icon className={cn("w-4 h-4 shrink-0", isActive ? "text-cyan-400" : "text-slate-400")} />
                  <span className="truncate">{item.label}</span>
                </Link>
              );
            })}
          </div>
        </SheetContent>
      </Sheet>
    </nav>
  );
}
