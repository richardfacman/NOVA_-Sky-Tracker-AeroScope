import { NextRequest, NextResponse } from "next/server";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { isProviderError, AircraftPosition } from "@/types";
import { BboxStringSchema, BoundsQuerySchema, ApiResponseEnvelope } from "@/lib/validation/apiSchemas";
import { checkRateLimit, handleProviderError, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const { searchParams } = new URL(req.url);
    const bboxParam = searchParams.get("bbox");

    let minLat: number, maxLat: number, minLon: number, maxLon: number;

    if (bboxParam) {
      const parseBbox = BboxStringSchema.safeParse(bboxParam);
      if (!parseBbox.success) {
        return NextResponse.json(
          {
            error: {
              code: "INVALID_BOUNDS",
              message: "Invalid bbox parameter. Expected format: 'minLon,minLat,maxLon,maxLat'.",
            },
          },
          { status: 400 }
        );
      }
      const [w, s, e, n] = bboxParam.split(",").map(Number);
      minLon = w;
      minLat = s;
      maxLon = e;
      maxLat = n;
    } else {
      const rawBounds = {
        north: searchParams.get("north"),
        south: searchParams.get("south"),
        east: searchParams.get("east"),
        west: searchParams.get("west"),
      };

      const parseResult = BoundsQuerySchema.safeParse(rawBounds);
      if (!parseResult.success) {
        return NextResponse.json(
          {
            error: {
              code: "INVALID_BOUNDS",
              message: "Bounding box parameters (bbox or north/south/east/west) are required and must be valid.",
            },
          },
          { status: 400 }
        );
      }
      minLat = parseResult.data.south;
      maxLat = parseResult.data.north;
      minLon = parseResult.data.west;
      maxLon = parseResult.data.east;
    }

    const bbox = { minLat, maxLat, minLon, maxLon };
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
