import React from "react";
import { AlertTriangle, RefreshCw } from "lucide-react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";

interface ErrorStateProps {
  message: string;
  onRetry?: () => void;
  title?: string;
  className?: string;
}

export function ErrorState({
  message,
  onRetry,
  title = "Telemetry Ingestion Error",
  className,
}: ErrorStateProps) {
  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center text-center p-6 bg-red-950/20 border border-red-500/30 rounded-xl space-y-3 max-w-md mx-auto w-full text-slate-100",
        className
      )}
    >
      <div className="p-3 bg-red-500/10 border border-red-500/20 rounded-full text-red-400">
        <AlertTriangle className="w-6 h-6" />
      </div>
      <div className="space-y-1">
        <h4 className="text-sm font-semibold text-red-200">{title}</h4>
        <p className="text-xs text-red-300/80 leading-relaxed">{message}</p>
      </div>
      {onRetry && (
        <Button
          onClick={onRetry}
          variant="outline"
          size="sm"
          className="mt-2 border-red-500/30 bg-red-950/40 hover:bg-red-900/60 text-red-200"
        >
          <RefreshCw className="w-3.5 h-3.5 mr-1.5" />
          Retry Connection
        </Button>
      )}
    </div>
  );
}
