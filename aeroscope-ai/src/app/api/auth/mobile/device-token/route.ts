import { NextRequest, NextResponse } from "next/server";
import { z } from "zod";
import crypto from "crypto";

const DeviceTokenSchema = z.object({
  deviceId: z.string().min(8).max(255),
});

export async function POST(req: NextRequest) {
  try {
    const json = await req.json();
    const parse = DeviceTokenSchema.safeParse(json);

    if (!parse.success) {
      return NextResponse.json(
        { error: { code: "INVALID_BODY", message: "Valid deviceId required." } },
        { status: 400 }
      );
    }

    const { deviceId } = parse.data;

    const rawToken = crypto.randomBytes(32).toString("hex");
    const tokenHash = crypto.createHash("sha256").update(rawToken).digest("hex");
    const now = Date.now();

    const deviceToken = `dev_${deviceId}_${rawToken}`;

    return NextResponse.json({
      data: {
        token: deviceToken,
        deviceId,
        tokenHash: tokenHash.substring(0, 16),
        createdAt: now,
      },
    });
  } catch {
    return NextResponse.json(
      { error: { code: "INTERNAL_ERROR", message: "Failed to generate device token." } },
      { status: 500 }
    );
  }
}
