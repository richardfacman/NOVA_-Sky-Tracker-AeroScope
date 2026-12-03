import { describe, it, expect, vi, beforeEach } from "vitest";
import { NextRequest, NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { requireUser, requireAdmin, requireEntitlement } from "@/lib/security/authHelpers";
import { GET as getAdminStats } from "@/app/api/admin/system-stats/route";
import { hasEntitlement } from "@/lib/auth";

vi.mock("next-auth", async () => {
  const actual = await vi.importActual("next-auth");
  return {
    ...actual,
    getServerSession: vi.fn(),
  };
});

describe("Authentication & RBAC Security Tests", () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  describe("Server-Side Security Helpers", () => {
    it("1. requireUser: Returns 401 Unauthorized envelope when unauthenticated", async () => {
      vi.mocked(getServerSession).mockResolvedValue(null);

      const result = await requireUser();
      expect(result).toBeInstanceOf(NextResponse);
      if (result instanceof NextResponse) {
        expect(result.status).toBe(401);
        const json = await result.json();
        expect(json.error.code).toBe("UNAUTHORIZED");
      }
    });

    it("2. requireAdmin: Returns 403 Forbidden envelope when user role is not admin", async () => {
      vi.mocked(getServerSession).mockResolvedValue({
        user: {
          id: "user_123",
          email: "pilot@aeroscope.ai",
          role: "user",
          plan: "explorer",
        },
      });

      const result = await requireAdmin();
      expect(result).toBeInstanceOf(NextResponse);
      if (result instanceof NextResponse) {
        expect(result.status).toBe(403);
        const json = await result.json();
        expect(json.error.code).toBe("FORBIDDEN");
        expect(json.error.message).toContain("Administrator privilege required");
      }
    });

    it("3. requireAdmin: Succeeds when user role is admin", async () => {
      vi.mocked(getServerSession).mockResolvedValue({
        user: {
          id: "admin_123",
          email: "admin@aeroscope.ai",
          role: "admin",
          plan: "professional",
        },
      });

      const result = await requireAdmin();
      expect(result).not.toBeInstanceOf(NextResponse);
      if (!(result instanceof NextResponse)) {
        expect(result.role).toBe("admin");
        expect(result.email).toBe("admin@aeroscope.ai");
      }
    });

    it("4. requireEntitlement: Returns 403 Forbidden when user plan lacks feature", async () => {
      vi.mocked(getServerSession).mockResolvedValue({
        user: {
          id: "user_456",
          email: "explorer@aeroscope.ai",
          role: "user",
          plan: "explorer",
        },
      });

      const result = await requireEntitlement("export_geojson");
      expect(result).toBeInstanceOf(NextResponse);
      if (result instanceof NextResponse) {
        expect(result.status).toBe(403);
        const json = await result.json();
        expect(json.error.code).toBe("FORBIDDEN");
        expect(json.error.message).toContain("not available on the \"explorer\" plan");
      }
    });

    it("5. requireEntitlement: Succeeds when user plan possesses required feature", async () => {
      vi.mocked(getServerSession).mockResolvedValue({
        user: {
          id: "user_789",
          email: "plus@aeroscope.ai",
          role: "user",
          plan: "plus",
        },
      });

      const result = await requireEntitlement("export_geojson");
      expect(result).not.toBeInstanceOf(NextResponse);
      if (!(result instanceof NextResponse)) {
        expect(result.plan).toBe("plus");
      }
    });
  });

  describe("Plan Entitlements Matrix", () => {
    it("validates features for each plan tier", () => {
      expect(hasEntitlement("explorer", "user", "live_telemetry")).toBe(true);
      expect(hasEntitlement("explorer", "user", "export_geojson")).toBe(false);

      expect(hasEntitlement("plus", "user", "export_geojson")).toBe(true);
      expect(hasEntitlement("plus", "user", "historical_playback")).toBe(false);

      expect(hasEntitlement("researcher", "user", "historical_playback")).toBe(true);
      expect(hasEntitlement("researcher", "user", "ai_copilot_unlimited")).toBe(false);

      expect(hasEntitlement("professional", "user", "ai_copilot_unlimited")).toBe(true);
      expect(hasEntitlement("professional", "user", "admin_portal")).toBe(false);

      expect(hasEntitlement("professional", "admin", "admin_portal")).toBe(true);
    });
  });

  describe("Protected Admin Route Handler /api/admin/system-stats", () => {
    it("returns 401 when unauthenticated request reaches route", async () => {
      vi.mocked(getServerSession).mockResolvedValue(null);

      const req = new NextRequest("http://localhost:3000/api/admin/system-stats");
      const res = await getAdminStats(req);
      expect(res.status).toBe(401);
    });
  });
});
