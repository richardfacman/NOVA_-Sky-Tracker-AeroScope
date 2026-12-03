import { NextRequest, NextResponse } from "next/server";
import { requireUser, AuthenticatedUser } from "@/lib/security/authHelpers";
import { db } from "@/db";
import { watchlists, watchlistItems } from "@/db/schema";
import { eq, and } from "drizzle-orm";
import { AddWatchlistItemSchema } from "@/lib/validation/watchlistSchemas";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function POST(
  req: NextRequest,
  { params }: { params: Promise<{ id: string }> }
) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const userOrRes = await requireUser();
    if (userOrRes instanceof NextResponse) return userOrRes;
    const user = userOrRes as AuthenticatedUser;

    const { id: watchlistId } = await params;

    // Verify watchlist ownership
    const [wl] = await db
      .select()
      .from(watchlists)
      .where(and(eq(watchlists.id, watchlistId), eq(watchlists.userId, user.id)))
      .limit(1);

    if (!wl) {
      return NextResponse.json(
        { error: { code: "NOT_FOUND", message: "Watchlist not found or access denied." } },
        { status: 404 }
      );
    }

    const json = await req.json();
    const parseResult = AddWatchlistItemSchema.safeParse(json);
    if (!parseResult.success) {
      return NextResponse.json(
        { error: { code: "INVALID_BODY", message: "Invalid watchlist item payload." } },
        { status: 400 }
      );
    }

    const { targetType, targetValue, notes } = parseResult.data;

    const [item] = await db
      .insert(watchlistItems)
      .values({
        watchlistId: wl.id,
        targetType,
        targetValue,
        notes: notes || null,
      })
      .returning();

    return NextResponse.json({ data: item }, { status: 201 });
  } catch (error) {
    return handleUnknownError(error);
  }
}
