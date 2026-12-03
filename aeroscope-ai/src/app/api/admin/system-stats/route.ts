import { NextRequest, NextResponse } from "next/server";
import { requireAdmin } from "@/lib/security/authHelpers";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const adminOrRes = await requireAdmin();
    if (adminOrRes instanceof NextResponse) {
      return adminOrRes;
    }

    return NextResponse.json({
      data: {
        status: "OPERATIONAL",
        adminUser: adminOrRes.email,
        activeRateLimiters: 1,
        systemHealth: "100%",
        telemetryFeed: "AirNav Radar Provider Active",
      },
      fetchedAt: Date.now(),
    });
  } catch (error) {
    return handleUnknownError(error);
  }
}
