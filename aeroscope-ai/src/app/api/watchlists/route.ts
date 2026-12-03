import { NextRequest, NextResponse } from "next/server";
import { requireUser, AuthenticatedUser } from "@/lib/security/authHelpers";
import { db } from "@/db";
import { watchlists, watchlistItems } from "@/db/schema";
import { eq, desc } from "drizzle-orm";
import { CreateWatchlistSchema } from "@/lib/validation/watchlistSchemas";
import { checkRateLimit, handleUnknownError } from "@/lib/security/routeSecurity";

export async function GET(req: NextRequest) {
  try {
    const ipKey = req.headers.get("x-forwarded-for") || "client_ip";
    const rateLimitError = checkRateLimit(ipKey);
    if (rateLimitError) return rateLimitError;

    const userOrRes = await requireUser();
    if (userOrRes instanceof NextResponse) return userOrRes;
    const user = userOrRes as AuthenticatedUser;

    const userWatchlists = await db
      .select()
      .from(watchlists)
      .where(eq(watchlists.userId, user.id))
      .orderBy(desc(watchlists.createdAt));

    // Fetch items for each watchlist
    const results = await Promise.all(
      userWatchlists.map(async (w) => {
        const items = await db
          .select()
          .from(watchlistItems)
          .where(eq(watchlistItems.watchlistId, w.id));
        return { ...w, items };
      })
    );

    return NextResponse.json({ data: results });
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
    const parseResult = CreateWatchlistSchema.safeParse(json);
    if (!parseResult.success) {
      return NextResponse.json(
        { error: { code: "INVALID_BODY", message: "Invalid watchlist payload." } },
        { status: 400 }
      );
    }

    const { name, description, isDefault } = parseResult.data;

    const [created] = await db
      .insert(watchlists)
      .values({
        userId: user.id,
        name,
        description: description || null,
        isDefault,
      })
      .returning();

    return NextResponse.json({ data: created }, { status: 201 });
  } catch (error) {
    return handleUnknownError(error);
  }
}
