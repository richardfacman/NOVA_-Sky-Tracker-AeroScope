import { NextRequest, NextResponse } from "next/server";
import { requireUser, AuthenticatedUser } from "@/lib/security/authHelpers";
import { db } from "@/db";
import { watchlists, watchlistItems } from "@/db/schema";
import { eq, and } from "drizzle-orm";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function DELETE(
  req: NextRequest,
  { params }: { params: Promise<{ id: string; itemId: string }> }
) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const userOrRes = await requireUser();
    if (userOrRes instanceof NextResponse) return userOrRes;
    const user = userOrRes as AuthenticatedUser;

    const { id: watchlistId, itemId } = await params;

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

    const [deleted] = await db
      .delete(watchlistItems)
      .where(and(eq(watchlistItems.id, itemId), eq(watchlistItems.watchlistId, wl.id)))
      .returning();

    if (!deleted) {
      return NextResponse.json(
        { error: { code: "NOT_FOUND", message: "Watchlist item not found." } },
        { status: 404 }
      );
    }

    return NextResponse.json({ data: deleted });
  } catch (error) {
    return handleUnknownError(error);
  }
}
