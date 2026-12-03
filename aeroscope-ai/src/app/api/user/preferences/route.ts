import { NextRequest, NextResponse } from "next/server";
import { requireUser, AuthenticatedUser } from "@/lib/security/authHelpers";
import { db } from "@/db";
import { preferences } from "@/db/schema";
import { eq } from "drizzle-orm";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";
import { z } from "zod";

const PreferencesBodySchema = z.object({
  altitudeUnit: z.enum(["ft", "m"]).optional(),
  speedUnit: z.enum(["kt", "kmh"]).optional(),
  defaultMapLat: z.number().min(-90).max(90).optional(),
  defaultMapLon: z.number().min(-180).max(180).optional(),
  defaultMapZoom: z.number().min(0).max(22).optional(),
  theme: z.enum(["dark", "light"]).optional(),
});

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const userOrRes = await requireUser();
    if (userOrRes instanceof NextResponse) return userOrRes;
    const user = userOrRes as AuthenticatedUser;

    const [userPref] = await db
      .select()
      .from(preferences)
      .where(eq(preferences.userId, user.id))
      .limit(1);

    return NextResponse.json({ data: userPref || null });
  } catch (error) {
    return handleUnknownError(error);
  }
}

export async function POST(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const userOrRes = await requireUser();
    if (userOrRes instanceof NextResponse) return userOrRes;
    const user = userOrRes as AuthenticatedUser;

    const json = await req.json();
    const parseResult = PreferencesBodySchema.safeParse(json);
    if (!parseResult.success) {
      return NextResponse.json(
        { error: { code: "INVALID_BODY", message: "Invalid preferences payload." } },
        { status: 400 }
      );
    }

    const data = parseResult.data;

    const [updated] = await db
      .insert(preferences)
      .values({
        userId: user.id,
        ...data,
      })
      .onConflictDoUpdate({
        target: preferences.userId,
        set: {
          ...data,
          updatedAt: new Date(),
        },
      })
      .returning();

    return NextResponse.json({ data: updated });
  } catch (error) {
    return handleUnknownError(error);
  }
}
