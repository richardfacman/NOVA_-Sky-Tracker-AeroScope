import { NextRequest, NextResponse } from "next/server";
import { z } from "zod";

const ExplorerQuerySchema = z.object({
  geohashPrefix: z.string().min(0).max(4).default(""),
});

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);
  const parsed = ExplorerQuerySchema.safeParse({
    geohashPrefix: searchParams.get("geohashPrefix") || "",
  });

  if (!parsed.success) {
    return NextResponse.json(
      { error: { code: "INVALID_QUERY", message: "Invalid geohash prefix query." } },
      { status: 400 }
    );
  }

  const { geohashPrefix } = parsed.data;
  const now = Date.now();

  const mockAggregates = [
    { geohash: "wh50", activeObserversCount: 18, flightDensityCount: 12, avgSkyVisibilityScore: 82 },
    { geohash: "wh51", activeObserversCount: 8, flightDensityCount: 5, avgSkyVisibilityScore: 78 },
    { geohash: "u10j", activeObserversCount: 24, flightDensityCount: 30, avgSkyVisibilityScore: 65 },
  ];

  const filtered = geohashPrefix
    ? mockAggregates.filter((a) => a.geohash.startsWith(geohashPrefix))
    : mockAggregates;

  const kAnonymized = filtered.filter((cell) => cell.activeObserversCount >= 5);

  return NextResponse.json({
    data: kAnonymized,
    kAnonymityThreshold: 5,
    source: "AeroScope Explorer Aggregates Engine",
    fetchedAt: now,
    stale: false,
  });
}
