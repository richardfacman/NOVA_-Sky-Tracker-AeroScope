import { NextRequest, NextResponse } from "next/server";
import { requireUser, AuthenticatedUser } from "@/lib/security/authHelpers";
import { db } from "@/db";
import { watchlists } from "@/db/schema";
import { eq, and } from "drizzle-orm";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function DELETE(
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

    const { id } = await params;

    const [deleted] = await db
      .delete(watchlists)
      .where(and(eq(watchlists.id, id), eq(watchlists.userId, user.id)))
      .returning();

    if (!deleted) {
      return NextResponse.json(
        { error: { code: "NOT_FOUND", message: "Watchlist not found or access denied." } },
        { status: 404 }
      );
    }

    return NextResponse.json({ data: deleted });
  } catch (error) {
    return handleUnknownError(error);
  }
}
