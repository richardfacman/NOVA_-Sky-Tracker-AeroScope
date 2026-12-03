import React from "react";
import { Skeleton } from "@/components/ui/skeleton";
import { cn } from "@/lib/utils";

interface LoadingSkeletonProps {
  count?: number;
  className?: string;
  variant?: "card" | "row" | "list";
}

export function LoadingSkeleton({
  count = 3,
  className,
  variant = "card",
}: LoadingSkeletonProps) {
  const items = Array.from({ length: count });

  if (variant === "row") {
    return (
      <div className={cn("space-y-2 w-full", className)}>
        {items.map((_, i) => (
          <div key={i} className="flex items-center gap-4 p-3 bg-slate-900/60 border border-slate-800/80 rounded-lg">
            <Skeleton className="h-10 w-10 rounded-full" />
            <div className="space-y-1.5 flex-1">
              <Skeleton className="h-4 w-1/3" />
              <Skeleton className="h-3 w-1/2" />
            </div>
            <Skeleton className="h-6 w-16 rounded-md" />
          </div>
        ))}
      </div>
    );
  }

  if (variant === "list") {
    return (
      <div className={cn("space-y-3 w-full", className)}>
        {items.map((_, i) => (
          <Skeleton key={i} className="h-12 w-full rounded-md" />
        ))}
      </div>
    );
  }

  return (
    <div className={cn("grid grid-cols-1 md:grid-cols-3 gap-4 w-full", className)}>
      {items.map((_, i) => (
        <div key={i} className="p-5 bg-slate-900/60 border border-slate-800 rounded-xl space-y-3">
          <div className="flex items-center justify-between">
            <Skeleton className="h-4 w-24" />
            <Skeleton className="h-5 w-5 rounded-full" />
          </div>
          <Skeleton className="h-8 w-36" />
          <Skeleton className="h-3 w-48" />
        </div>
      ))}
    </div>
  );
}
