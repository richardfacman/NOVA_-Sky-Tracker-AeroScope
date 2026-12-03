import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { ShieldAlert, Lock } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { ErrorState } from "@/components/shared/ErrorState";
import { EmptyState } from "@/components/shared/EmptyState";

export default async function AdminPage() {
  const session = await getServerSession(authOptions);

  if (!session || !session.user) {
    return (
      <div className="space-y-6">
        <div className="pb-4 border-b border-slate-800 flex items-center justify-between">
          <h1 className="text-2xl font-bold text-white flex items-center gap-2">
            <ShieldAlert className="w-6 h-6 text-red-400" />
            Restricted Admin Portal
          </h1>
          <Badge variant="destructive" className="gap-1">
            <Lock className="w-3 h-3" />
            HTTP 401 Unauthorized
          </Badge>
        </div>
        <ErrorState
          title="Authentication Required"
          message="You must be signed in as an administrator account to view the Admin Portal."
        />
      </div>
    );
  }

  const role = (session.user as unknown as { role: string }).role;
  if (role !== "admin") {
    return (
      <div className="space-y-6">
        <div className="pb-4 border-b border-slate-800 flex items-center justify-between">
          <h1 className="text-2xl font-bold text-white flex items-center gap-2">
            <ShieldAlert className="w-6 h-6 text-red-400" />
            Restricted Admin Portal
          </h1>
          <Badge variant="destructive" className="gap-1">
            <Lock className="w-3 h-3" />
            HTTP 403 Forbidden
          </Badge>
        </div>
        <ErrorState
          title="Administrator Privileges Required"
          message={`Your account (${session.user.email}) has role "${role}". Access is restricted to administrator accounts.`}
        />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="pb-4 border-b border-slate-800 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
            <ShieldAlert className="w-6 h-6 text-red-400" />
            Admin Control Center
          </h1>
          <p className="text-sm text-slate-400 mt-1">
            System diagnostics, rate-limit overrides, telemetry provider logs, and user roles.
          </p>
        </div>
        <Badge variant="destructive" className="gap-1 px-3 py-1 text-xs">
          <Lock className="w-3 h-3" />
          Admin Mode Active
        </Badge>
      </div>

      <EmptyState
        icon={ShieldAlert}
        title="Admin Portal Active"
        description={`Authenticated as administrator (${session.user.email}). Server-side RBAC protection enabled.`}
      />
    </div>
  );
}
