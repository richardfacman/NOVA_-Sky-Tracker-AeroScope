"use client";

import React, { useState } from "react";
import { signIn, signOut, useSession } from "next-auth/react";
import { User, KeyRound, Shield, Zap, LogOut, Mail, Lock } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { PLAN_FEATURES, UserPlan } from "@/lib/plans";

export default function AccountPage() {
  const { data: session, status } = useSession();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const handleSignIn = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMsg(null);
    setLoading(true);

    try {
      const res = await signIn("credentials", {
        email,
        password,
        redirect: false,
      });

      if (res?.error) {
        setErrorMsg("Invalid email or password.");
      }
    } catch {
      setErrorMsg("An unexpected error occurred during sign in.");
    } finally {
      setLoading(false);
    }
  };

  if (status === "loading") {
    return (
      <div className="p-8 max-w-md mx-auto text-center space-y-4">
        <div className="animate-spin w-8 h-8 border-2 border-cyan-500 border-t-transparent rounded-full mx-auto" />
        <p className="text-xs text-slate-400">Verifying session...</p>
      </div>
    );
  }

  if (session && session.user) {
    const u = session.user as unknown as {
      email: string;
      role: string;
      plan: UserPlan;
    };

    const userPlan = u.plan || "explorer";
    const features = PLAN_FEATURES[userPlan] || [];

    return (
      <div className="space-y-6 max-w-2xl mx-auto">
        <div className="pb-4 border-b border-slate-800 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2.5">
              <User className="w-6 h-6 text-cyan-400" />
              Account Profile
            </h1>
            <p className="text-sm text-slate-400 mt-1">
              Active session details, role entitlements, and security.
            </p>
          </div>
          <Button
            onClick={() => signOut()}
            variant="outline"
            size="sm"
            className="border-slate-800 bg-slate-900 hover:bg-slate-800 text-slate-200"
          >
            <LogOut className="w-4 h-4 mr-1.5" /> Sign Out
          </Button>
        </div>

        <div className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
          <div className="flex items-center justify-between border-b border-slate-800 pb-3">
            <div className="flex items-center gap-3">
              <div className="p-3 bg-cyan-600/20 border border-cyan-500/30 rounded-full text-cyan-400 font-bold text-lg">
                {u.email[0].toUpperCase()}
              </div>
              <div>
                <h3 className="text-base font-semibold text-white">{u.email}</h3>
                <span className="text-xs text-slate-400">Signed in via credentials</span>
              </div>
            </div>

            <div className="flex items-center gap-2">
              <Badge variant={u.role === "admin" ? "destructive" : "default"}>
                <Shield className="w-3 h-3 mr-1" />
                {u.role.toUpperCase()}
              </Badge>
              <Badge variant="warning">
                <Zap className="w-3 h-3 mr-1" />
                {userPlan.toUpperCase()} PLAN
              </Badge>
            </div>
          </div>

          <div className="space-y-2">
            <h4 className="text-xs font-semibold text-slate-300 uppercase tracking-wider">
              Plan Entitlements ({userPlan.toUpperCase()})
            </h4>
            <ul className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs text-slate-300">
              {features.map((f) => (
                <li key={f} className="p-2 bg-slate-950/60 border border-slate-800 rounded flex items-center gap-2">
                  <span className="w-1.5 h-1.5 rounded-full bg-cyan-400" />
                  <span className="font-mono">{f}</span>
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-md mx-auto py-8">
      <div className="text-center space-y-2">
        <div className="p-3.5 bg-cyan-600/20 border border-cyan-500/30 rounded-full text-cyan-400 w-12 h-12 mx-auto flex items-center justify-center">
          <KeyRound className="w-6 h-6" />
        </div>
        <h1 className="text-2xl font-bold tracking-tight text-white">Sign In to AeroScope AI</h1>
        <p className="text-xs text-slate-400">
          Enter credentials to synchronize watchlists, alerts, and map preferences.
        </p>
      </div>

      <form onSubmit={handleSignIn} className="p-6 bg-slate-900/60 border border-slate-800 rounded-xl space-y-4">
        {errorMsg && (
          <div className="p-3 bg-red-950/40 border border-red-500/30 rounded text-red-200 text-xs">
            {errorMsg}
          </div>
        )}

        <div className="space-y-1.5">
          <label className="text-xs font-medium text-slate-300 flex items-center gap-1">
            <Mail className="w-3.5 h-3.5 text-slate-500" /> Email Address
          </label>
          <Input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="pilot@aeroscope.ai"
            required
            className="bg-slate-950 border-slate-800"
          />
        </div>

        <div className="space-y-1.5">
          <label className="text-xs font-medium text-slate-300 flex items-center gap-1">
            <Lock className="w-3.5 h-3.5 text-slate-500" /> Password
          </label>
          <Input
            type="password"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            placeholder="••••••••"
            required
            className="bg-slate-950 border-slate-800"
          />
        </div>

        <Button type="submit" disabled={loading} className="w-full bg-cyan-600 hover:bg-cyan-500 text-white">
          {loading ? "Signing in..." : "Sign In with Credentials"}
        </Button>

        <div className="pt-3 border-t border-slate-800 text-[11px] text-slate-500 text-center">
          Demo Credentials: <br />
          <code className="text-cyan-400 font-mono">admin@aeroscope.ai</code> / <code className="text-cyan-400 font-mono">pilot@aeroscope.ai</code>
        </div>
      </form>
    </div>
  );
}
