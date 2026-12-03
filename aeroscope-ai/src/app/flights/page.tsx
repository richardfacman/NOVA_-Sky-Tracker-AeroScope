import { Plane } from "lucide-react";
import { EmptyState } from "@/components/shared/EmptyState";

export default function FlightsPage() {
  return (
    <div className="space-y-6">
      <div className="pb-4 border-b border-slate-800">
        <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
          <Plane className="w-6 h-6 text-cyan-400" />
          Live Flights
        </h1>
        <p className="text-sm text-slate-400 mt-1">
          Interactive flight directory, state vector search, and position telemetry.
        </p>
      </div>

      <EmptyState
        icon={Plane}
        title="Live Flight Directory Pending"
        description="PostgreSQL + PostGIS spatial persistence, OpenSky Network ingestion, and live telemetry table will be implemented in Phase 3 - Spatial Database & Feed Ingestion."
      />
    </div>
  );
}
