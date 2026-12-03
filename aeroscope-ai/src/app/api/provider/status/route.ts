import { NextRequest, NextResponse } from "next/server";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const provider = getFlightProvider();
    const status = await provider.getStatus();
    const now = Date.now();

    return NextResponse.json({
      data: status,
      mode: status.mode,
      source: status.mode === "live" ? "LIVE" : "DEMO",
      fetchedAt: now,
    });
  } catch (error) {
    return handleUnknownError(error);
  }
}
