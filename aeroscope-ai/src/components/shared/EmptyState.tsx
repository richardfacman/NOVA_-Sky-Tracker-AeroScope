import React from "react";
import { LucideIcon, Inbox } from "lucide-react";
import { cn } from "@/lib/utils";

interface EmptyStateProps {
  icon?: LucideIcon;
  title: string;
  description: string;
  action?: React.ReactNode;
  className?: string;
}

export function EmptyState({
  icon: Icon = Inbox,
  title,
  description,
  action,
  className,
}: EmptyStateProps) {
  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center text-center p-8 bg-slate-900/40 border border-slate-800 rounded-xl space-y-4 max-w-lg mx-auto w-full",
        className
      )}
    >
      <div className="p-3.5 bg-slate-800/60 border border-slate-700/60 rounded-full text-slate-400">
        <Icon className="w-8 h-8 text-slate-300" />
      </div>
      <div className="space-y-1.5">
        <h3 className="text-base font-semibold text-slate-100">{title}</h3>
        <p className="text-xs text-slate-400 leading-relaxed max-w-sm">{description}</p>
      </div>
      {action && <div className="pt-2">{action}</div>}
    </div>
  );
}
