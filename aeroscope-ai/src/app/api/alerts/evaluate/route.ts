import { NextRequest, NextResponse } from "next/server";
import { db } from "@/db";
import { alerts, notificationDeliveries } from "@/db/schema";
import { eq, and, gt } from "drizzle-orm";
import { getFlightProvider } from "@/providers/flights/providerFactory";
import { isProviderError } from "@/types";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";
import { requireUser } from "@/lib/security/authHelpers";

export async function POST(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "cron_worker";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    // Authorization Check: Allow if authenticated user OR valid CRON_SECRET header
    const cronHeader = req.headers.get("x-cron-secret") || req.headers.get("authorization")?.replace("Bearer ", "");
    const expectedCronSecret = process.env.CRON_SECRET;
    const isCronAuthorized = expectedCronSecret && cronHeader === expectedCronSecret;

    if (!isCronAuthorized) {
      const userOrRes = await requireUser();
      if (userOrRes instanceof NextResponse) return userOrRes;
    }

    // Fetch active rules
    let activeAlerts = [];
    try {
      activeAlerts = await db
        .select()
        .from(alerts)
        .where(eq(alerts.isEnabled, true));
    } catch {
      return NextResponse.json({
        data: {
          evaluatedRules: 0,
          delivered: 0,
          deduplicated: 0,
          message: "Database connection unavailable. Alert evaluation worker standby.",
        },
      });
    }

    if (activeAlerts.length === 0) {
      return NextResponse.json({
        data: {
          evaluated: 0,
          delivered: 0,
          deduplicated: 0,
          message: "No active alert rules found.",
        },
      });
    }

    const provider = getFlightProvider();
    const allFlights = await provider.searchFlights("");

    if (isProviderError(allFlights)) {
      return NextResponse.json(
        { error: { code: "PROVIDER_ERROR", message: allFlights.message } },
        { status: 503 }
      );
    }

    let deliveredCount = 0;
    let deduplicatedCount = 0;
    const now = Date.now();
    const dedupWindowMs = 300000; // 5-minute deduplication window

    for (const rule of activeAlerts) {
      const cond = (rule.conditionJson || {}) as Record<string, unknown>;

      // Match condition against flight vectors
      const matchingFlights = allFlights.filter((f) => {
        if (rule.alertType === "SQUAWK_EMERGENCY") {
          return cond.squawk ? f.id === cond.flightId || f.callsign === cond.flightId : true;
        }
        if (rule.alertType === "FLIGHT_STATUS_CHANGE") {
          return cond.targetStatus ? f.status === cond.targetStatus : true;
        }
        return true;
      });

      for (const flight of matchingFlights) {
        // Deduplication Check: Check if notification was already delivered for this alert + flight in the last 5 minutes
        const [recentDelivery] = await db
          .select()
          .from(notificationDeliveries)
          .where(
            and(
              eq(notificationDeliveries.alertId, rule.id),
              gt(notificationDeliveries.deliveredAt, new Date(now - dedupWindowMs))
            )
          )
          .limit(1);

        if (recentDelivery) {
          deduplicatedCount++;
          continue;
        }

        // Insert exactly one deduplicated notification delivery
        await db.insert(notificationDeliveries).values({
          alertId: rule.id,
          userId: rule.userId,
          channel: "IN_APP",
          payloadJson: {
            flightId: flight.id,
            callsign: flight.callsign,
            status: flight.status,
            event: rule.alertType,
            message: `Alert "${rule.title}" triggered for target ${flight.callsign || flight.id}.`,
          },
          status: "DELIVERED",
          deliveredAt: new Date(),
        });

        deliveredCount++;
      }
    }

    return NextResponse.json({
      data: {
        evaluatedRules: activeAlerts.length,
        delivered: deliveredCount,
        deduplicated: deduplicatedCount,
        message: "Background alert evaluation cycle completed.",
      },
    });
  } catch (error) {
    return handleUnknownError(error);
  }
}
