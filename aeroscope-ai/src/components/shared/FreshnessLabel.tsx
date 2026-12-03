"use client";

import React, { useEffect, useState } from "react";
import { Clock } from "lucide-react";
import { formatOrUnavailable } from "@/lib/utils";
import { cn } from "@/lib/utils";

interface FreshnessLabelProps {
  timestamp?: number | Date | string | null;
  className?: string;
  autoUpdate?: boolean;
}

export function FreshnessLabel({
  timestamp,
  className,
  autoUpdate = true,
}: FreshnessLabelProps) {
  const [now, setNow] = useState<number>(Date.now());

  useEffect(() => {
    if (!autoUpdate || !timestamp) return;
    const interval = setInterval(() => {
      setNow(Date.now());
    }, 1000);
    return () => clearInterval(interval);
  }, [autoUpdate, timestamp]);

  if (!timestamp) {
    return (
      <span className={cn("inline-flex items-center gap-1 text-xs text-slate-500", className)}>
        <Clock className="w-3 h-3 text-slate-500" />
        <span>Updated {formatOrUnavailable(null)}</span>
      </span>
    );
  }

  const timeMs =
    typeof timestamp === "number"
      ? timestamp
      : typeof timestamp === "string"
      ? new Date(timestamp).getTime()
      : timestamp.getTime();

  if (isNaN(timeMs)) {
    return (
      <span className={cn("inline-flex items-center gap-1 text-xs text-slate-500", className)}>
        <Clock className="w-3 h-3 text-slate-500" />
        <span>Updated {formatOrUnavailable(null)}</span>
      </span>
    );
  }

  const elapsedSeconds = Math.max(0, Math.floor((now - timeMs) / 1000));

  let labelText = `${elapsedSeconds}s ago`;
  if (elapsedSeconds >= 60) {
    const elapsedMinutes = Math.floor(elapsedSeconds / 60);
    labelText = `${elapsedMinutes}m ago`;
  }

  return (
    <span className={cn("inline-flex items-center gap-1.5 text-xs font-mono text-slate-400", className)}>
      <Clock className="w-3.5 h-3.5 text-slate-500" />
      <span>Updated {labelText}</span>
    </span>
  );
}
