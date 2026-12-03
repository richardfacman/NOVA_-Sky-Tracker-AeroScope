import { NextResponse } from "next/server";
import { SimpleRateLimiter } from "./rateLimiter";
import { ProviderError } from "@/types";
import { ApiErrorEnvelope } from "../validation/apiSchemas";

export const globalApiLimiter = new SimpleRateLimiter({
  windowMs: 60000, // 1 minute
  maxRequests: 120, // 120 requests/min
});

export function checkRateLimit(ipKey: string): NextResponse | null {
  const result = globalApiLimiter.isRateLimited(ipKey);
  if (result.limited) {
    const resetSec = Math.ceil(result.resetMs / 1000);
    const body: ApiErrorEnvelope = {
      error: {
        code: "RATE_LIMITED",
        message: `API rate limit exceeded. Please wait ${resetSec} seconds before sending further telemetry requests.`,
      },
    };
    return NextResponse.json(body, {
      status: 429,
      headers: { "Retry-After": String(resetSec) },
    });
  }
  return null;
}

export function handleProviderError(err: ProviderError): NextResponse {
  if (err.code === "MISSING_CREDENTIALS") {
    const body: ApiErrorEnvelope = {
      error: {
        code: "SETUP_REQUIRED",
        message: err.message,
        actionableSteps: err.actionableSteps,
      },
    };
    return NextResponse.json(body, { status: 503 });
  }

  if (err.code === "NOT_FOUND") {
    const body: ApiErrorEnvelope = {
      error: {
        code: "NOT_FOUND",
        message: err.message,
        actionableSteps: err.actionableSteps,
      },
    };
    return NextResponse.json(body, { status: 404 });
  }

  if (err.code === "RATE_LIMITED") {
    const body: ApiErrorEnvelope = {
      error: {
        code: "RATE_LIMITED",
        message: err.message,
        actionableSteps: err.actionableSteps,
      },
    };
    return NextResponse.json(body, { status: 429 });
  }

  const body: ApiErrorEnvelope = {
    error: {
      code: "INTERNAL_ERROR",
      message: err.message || "Telemetry provider error.",
    },
  };
  return NextResponse.json(body, { status: 500 });
}

export function handleUnknownError(error: unknown): NextResponse {
  console.error("API Route Exception:", error);
  const body: ApiErrorEnvelope = {
    error: {
      code: "INTERNAL_SERVER_ERROR",
      message: "An internal server error occurred.",
    },
  };
  return NextResponse.json(body, { status: 500 });
}
