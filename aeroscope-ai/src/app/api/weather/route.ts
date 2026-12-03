import { NextRequest, NextResponse } from "next/server";
import { parseMetar } from "@/lib/metarParser";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const { searchParams } = new URL(req.url);
    const ids = searchParams.get("ids") || "KJFK,EGLL,LFPG,KATL,OMDB,RJTT,KLAX,EHAM";

    const url = `https://aviationweather.gov/api/data/metar?ids=${encodeURIComponent(ids)}&format=json`;

    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 8000);

    try {
      const res = await fetch(url, { signal: controller.signal });
      clearTimeout(timeoutId);

      if (!res.ok) {
        // Fallback sample METARs if NOAA API is unreachable
        return NextResponse.json({
          data: getFallbackMetars(ids),
          source: "AviationWeather.gov (Cached Sample)",
          fetchedAt: Date.now(),
        });
      }

      const json = await res.json();
      if (!Array.isArray(json) || json.length === 0) {
        return NextResponse.json({
          data: getFallbackMetars(ids),
          source: "AviationWeather.gov (Cached Sample)",
          fetchedAt: Date.now(),
        });
      }

      const parsed = json.map((item: Record<string, unknown>) => {
        const raw = String(item.rawOb || item.raw || `METAR ${item.icaoId || "UNKNOWN"}`);
        return parseMetar(raw);
      });

      return NextResponse.json({
        data: parsed,
        source: "AviationWeather.gov / NOAA",
        fetchedAt: Date.now(),
      });
    } catch {
      clearTimeout(timeoutId);
      return NextResponse.json({
        data: getFallbackMetars(ids),
        source: "AviationWeather.gov (Offline Fallback)",
        fetchedAt: Date.now(),
      });
    }
  } catch (error) {
    return handleUnknownError(error);
  }
}

function getFallbackMetars(ids: string) {
  const sampleMetars: Record<string, string> = {
    KJFK: "KJFK 011251Z 27012KT 10SM FEW250 12/03 A3002 RMK AO2 SLP165",
    EGLL: "EGLL 011200Z 18015KT 10SM SCT025 08/04 A2992",
    LFPG: "LFPG 011230Z 36008KT 6SM SCT020 M02/M05 A3010",
    KATL: "KATL 011252Z 22009KT 10SM CLR 18/08 A3005",
    OMDB: "OMDB 011200Z 31014KT 10SM NSC 28/16 A2995",
    RJTT: "RJTT 011200Z 04010KT 10SM FEW030 14/06 A3012",
    KLAX: "KLAX 011253Z 25008KT 10SM CLR 17/11 A2998",
    EHAM: "EHAM 011225Z 21016KT 10SM BKN020 07/03 A2988",
  };

  const stationList = ids.toUpperCase().split(",");
  return stationList.map((id) => {
    const raw = sampleMetars[id] || `${id} 011200Z AUTO 00000KT 10SM CLR 15/10 A3000`;
    return parseMetar(raw);
  });
}
