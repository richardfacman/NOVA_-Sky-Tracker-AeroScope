import React from "react";
import { Badge } from "@/components/ui/badge";
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/components/ui/tooltip";
import { Radio, Database, AlertCircle } from "lucide-react";
import { cn } from "@/lib/utils";

export type DataSourceType = "LIVE" | "DEMO" | "STALE";

interface DataSourceBadgeProps {
  type: DataSourceType;
  customTooltip?: string;
  className?: string;
}

export function DataSourceBadge({
  type,
  customTooltip,
  className,
}: DataSourceBadgeProps) {
  let badgeConfig: {
    variant: "success" | "warning" | "destructive" | "default";
    label: string;
    icon: React.ComponentType<{ className?: string }>;
    tooltip: string;
    iconClass: string;
  } = {
    variant: "success",
    label: "LIVE",
    icon: Radio,
    tooltip: customTooltip || "Connected to live OpenSky Network / ADS-B feed",
    iconClass: "text-emerald-400 animate-pulse",
  };

  if (type === "DEMO") {
    badgeConfig = {
      variant: "warning",
      label: "DEMO DATA",
      icon: Database,
      tooltip: customTooltip || "Isolated fixture dataset for demonstration purposes",
      iconClass: "text-amber-400",
    };
  } else if (type === "STALE") {
    badgeConfig = {
      variant: "destructive",
      label: "STALE",
      icon: AlertCircle,
      tooltip: customTooltip || "Feed update delayed (> 60s). Re-establishing telemetry link",
      iconClass: "text-red-400",
    };
  }

  const Icon = badgeConfig.icon;

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className="inline-block cursor-help">
            <Badge
              variant={badgeConfig.variant}
              className={cn("gap-1.5 py-1 px-2.5 font-medium tracking-wide", className)}
            >
              <Icon className={cn("w-3 h-3", badgeConfig.iconClass)} />
              <span>{badgeConfig.label}</span>
            </Badge>
          </div>
        </TooltipTrigger>
        <TooltipContent side="top">
          <p className="max-w-xs">{badgeConfig.tooltip}</p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  );
}
