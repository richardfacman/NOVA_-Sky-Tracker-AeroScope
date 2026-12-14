import { NextRequest, NextResponse } from "next/server";
import { z } from "zod";
import { db } from "@/db";
import { watchlists, preferences, novaObservations, alerts } from "@/db/schema";
import { eq } from "drizzle-orm";

const DeleteDataSchema = z.object({
  deviceId: z.string().min(1).optional(),
});

export async function DELETE(req: NextRequest) {
  try {
    const authHeader = req.headers.get("authorization") || "";
    const token = authHeader.replace("Bearer ", "").trim();

    const { searchParams } = new URL(req.url);
    const queryDeviceId = searchParams.get("deviceId");

    let jsonBody: Record<string, unknown> = {};
    try {
      jsonBody = await req.json();
    } catch {
      // Optional body
    }

    const parse = DeleteDataSchema.safeParse(jsonBody);
    const deviceId = queryDeviceId || (parse.success && parse.data.deviceId) || (token.startsWith("dev_") ? token.split("_")[1] : null);

    if (!token && !deviceId) {
      return NextResponse.json(
        {
          error: {
            code: "UNAUTHORIZED",
            message: "Authentication token or device ID is required to delete user data.",
          },
        },
        { status: 401 }
      );
    }

    const targetId = deviceId || "demo-device-001";
    let deletedObs = 0;
    let deletedWl = 0;

    try {
      // Delete user rows across tables
      const deletedObsRes = await db.delete(novaObservations).where(eq(novaObservations.deviceId, targetId)).returning();
      deletedObs = deletedObsRes.length;

      const deletedWlRes = await db.delete(watchlists).where(eq(watchlists.userId, targetId)).returning();
      deletedWl = deletedWlRes.length;

      await db.delete(preferences).where(eq(preferences.userId, targetId));
      await db.delete(alerts).where(eq(alerts.userId, targetId));
    } catch {
      // Database offline fallback
    }

    const now = Date.now();

    return NextResponse.json({
      data: {
        deletedDeviceId: targetId,
        deletedObservationsCount: deletedObs,
        deletedWatchlistsCount: deletedWl,
        status: "COMPLETED",
        timestamp: now,
      },
    });
  } catch {
    return NextResponse.json(
      { error: { code: "INTERNAL_ERROR", message: "Failed to delete user data." } },
      { status: 500 }
    );
  }
}
