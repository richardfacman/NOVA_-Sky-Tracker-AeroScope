import { NextRequest, NextResponse } from "next/server";
import { z } from "zod";
import { getFlightProvider } from "@/providers/flights/providerFactory";

const NearbyQuerySchema = z.object({
  lat: z.coerce.number().min(-90).max(90).default(23.8103),
  lon: z.coerce.number().min(-180).max(180).default(90.4125),
  radiusKm: z.coerce.number().min(1).max(300).default(50),
});

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);
  const parsed = NearbyQuerySchema.safeParse({
    lat: searchParams.get("lat"),
    lon: searchParams.get("lon"),
    radiusKm: searchParams.get("radiusKm"),
  });

  if (!parsed.success) {
    return NextResponse.json(
      {
        error: {
          code: "INVALID_QUERY",
          message: "Invalid location parameters.",
          details: parsed.error.format(),
        },
      },
      { status: 400 }
    );
  }

  const { lat, lon, radiusKm } = parsed.data;
  const deltaDeg = radiusKm / 111.0;

  const bbox = {
    minLat: lat - deltaDeg,
    maxLat: lat + deltaDeg,
    minLon: lon - deltaDeg,
    maxLon: lon + deltaDeg,
  };

  const provider = getFlightProvider();
  const status = await provider.getStatus();
  const result = await provider.getLiveInViewport(bbox);

  const now = Date.now();
  const isDemo = status.mode === "demo" || status.providerName === "FixtureProvider";

  if ("code" in result) {
    return NextResponse.json(
      {
        error: {
          code: result.code,
          message: result.message,
          actionableSteps: result.actionableSteps,
        },
      },
      { status: 500 }
    );
  }

  const aircraft = result.map((item) => ({
    id: item.id,
    callsign: item.callsign || item.flightNumber || "UNK",
    lat: item.lat,
    lon: item.lon,
    altitudeFt: item.altitudeFt || 30000,
    groundSpeedKt: item.groundSpeedKt || 450,
    headingDeg: item.headingDeg || 0,
    source: isDemo ? "SIMULATED" : (item.source || "LIVE"),
    sourceTimestamp: item.sourceTimestamp || now,
    fetchedAt: now,
  }));

  return NextResponse.json({
    data: aircraft,
    source: isDemo ? "SIMULATED" : "LIVE",
    fetchedAt: now,
    stale: false,
  });
}
