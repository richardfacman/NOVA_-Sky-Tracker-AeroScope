import { NextRequest, NextResponse } from "next/server";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { isProviderError, AircraftPosition } from "@/types";
import { BoundsQuerySchema, ApiResponseEnvelope, ApiErrorEnvelope } from "@/lib/validation/apiSchemas";
import { checkRateLimit, handleProviderError, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const { searchParams } = new URL(req.url);
    const rawBounds = {
      north: searchParams.get("north"),
      south: searchParams.get("south"),
      east: searchParams.get("east"),
      west: searchParams.get("west"),
    };

    const parseResult = BoundsQuerySchema.safeParse(rawBounds);
    if (!parseResult.success) {
      const issues = parseResult.error.issues.map((i) => i.message).join(" ");
      const errorBody: ApiErrorEnvelope = {
        error: {
          code: "INVALID_BOUNDS",
          message: issues || "Invalid or missing bounding box coordinates (north, south, east, west required).",
        },
      };
      return NextResponse.json(errorBody, { status: 400 });
    }

    const { north, south, east, west } = parseResult.data;
    const bbox = {
      minLat: south,
      maxLat: north,
      minLon: west,
      maxLon: east,
    };

    const provider = getFlightProvider();
    const result = await provider.getLiveInViewport(bbox);

    if (isProviderError(result)) {
      return handleProviderError(result);
    }

    const now = Date.now();
    const status = await provider.getStatus();
    const source = result.length > 0 ? result[0].source : (status.mode === "live" ? "LIVE" : "DEMO");
    const oldestTs = result.reduce((min: number, f: AircraftPosition) => (f.sourceTimestamp < min ? f.sourceTimestamp : min), now);

    const body: ApiResponseEnvelope<typeof result> = {
      data: result,
      mode: status.mode,
      source,
      fetchedAt: now,
      sourceTimestamp: oldestTs,
      stale: now - oldestTs > 60000,
    };

    return NextResponse.json(body);
  } catch (error) {
    return handleUnknownError(error);
  }
}
