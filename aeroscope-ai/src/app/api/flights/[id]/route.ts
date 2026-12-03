import { NextRequest, NextResponse } from "next/server";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { isProviderError } from "@/types";
import { FlightIdParamSchema, ApiResponseEnvelope, ApiErrorEnvelope } from "@/lib/validation/apiSchemas";
import { checkRateLimit, handleProviderError, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(
  req: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const resolvedParams = await params;
    const parseResult = FlightIdParamSchema.safeParse(resolvedParams);

    if (!parseResult.success) {
      const errorBody: ApiErrorEnvelope = {
        error: {
          code: "INVALID_ID",
          message: "Invalid or missing flight ID parameter.",
        },
      };
      return NextResponse.json(errorBody, { status: 400 });
    }

    const { id } = parseResult.data;
    const provider = getFlightProvider();
    const result = await provider.getFlightDetail(id);

    if (isProviderError(result)) {
      return handleProviderError(result);
    }

    const now = Date.now();
    const status = await provider.getStatus();
    const source = result.position.source;
    const ts = result.position.sourceTimestamp;

    const body: ApiResponseEnvelope<typeof result> = {
      data: result,
      mode: status.mode,
      source,
      fetchedAt: now,
      sourceTimestamp: ts,
      stale: now - ts > 60000,
    };

    return NextResponse.json(body);
  } catch (error) {
    return handleUnknownError(error);
  }
}
