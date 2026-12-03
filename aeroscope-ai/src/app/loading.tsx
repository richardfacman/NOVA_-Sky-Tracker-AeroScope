import { LoadingSkeleton } from "@/components/shared/LoadingSkeleton";

export default function Loading() {
  return (
    <div className="p-8 max-w-7xl mx-auto w-full space-y-6 animate-in fade-in-50">
      <div className="space-y-2">
        <div className="h-8 w-48 bg-slate-800 rounded animate-pulse" />
        <div className="h-4 w-80 bg-slate-800/60 rounded animate-pulse" />
      </div>
      <LoadingSkeleton count={3} variant="card" />
    </div>
  );
}
