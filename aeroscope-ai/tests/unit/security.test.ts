import { describe, it, expect, beforeEach, afterEach, vi } from "vitest";
import { NextRequest } from "next/server";
import { getValidNextAuthSecret } from "@/lib/auth";
import { POST as evaluateAlerts } from "@/app/api/alerts/evaluate/route";
import { POST as copilotPost } from "@/app/api/copilot/route";
import { getServerSession } from "next-auth";

vi.mock("next-auth", async () => {
  const actual = await vi.importActual("next-auth");
  return {
    ...actual,
    getServerSession: vi.fn(),
  };
});

describe("FIX 2 - Security Enforcement Unit Tests", () => {
  const originalEnv = process.env;

  beforeEach(() => {
    process.env = { ...originalEnv };
    vi.restoreAllMocks();
  });

  afterEach(() => {
    process.env = originalEnv;
  });

  it("1. getValidNextAuthSecret: Throws error in production if NEXTAUTH_SECRET is missing or < 32 chars", () => {
    (process.env as Record<string, string>).NODE_ENV = "production";
    delete process.env.NEXTAUTH_SECRET;

    expect(() => getValidNextAuthSecret()).toThrowError(/NEXTAUTH_SECRET environment variable is missing or shorter than 32 characters in production/);

    process.env.NEXTAUTH_SECRET = "short_secret_key";
    expect(() => getValidNextAuthSecret()).toThrowError(/NEXTAUTH_SECRET environment variable is missing or shorter than 32 characters in production/);
  });

  it("2. getValidNextAuthSecret: Returns secret when valid 32+ char key is configured", () => {
    (process.env as Record<string, string>).NODE_ENV = "production";
    process.env.NEXTAUTH_SECRET = "a_super_secure_32_plus_character_nextauth_secret_key_123456";

    expect(getValidNextAuthSecret()).toBe("a_super_secure_32_plus_character_nextauth_secret_key_123456");
  });

  it("3. /api/alerts/evaluate: Returns 401 Unauthorized when unauthenticated and CRON_SECRET is invalid", async () => {
    vi.mocked(getServerSession).mockResolvedValue(null);

    const req = new NextRequest("http://localhost:3000/api/alerts/evaluate", {
      method: "POST",
    });
    const res = await evaluateAlerts(req);

    expect(res.status).toBe(401);
    const json = await res.json();
    expect(json.error.code).toBe("UNAUTHORIZED");
  });

  it("4. /api/alerts/evaluate: Accepts request when valid CRON_SECRET header is provided", async () => {
    process.env.CRON_SECRET = "test_cron_secret_key_999";

    const req = new NextRequest("http://localhost:3000/api/alerts/evaluate", {
      method: "POST",
      headers: {
        "x-cron-secret": "test_cron_secret_key_999",
      },
    });
    const res = await evaluateAlerts(req);

    expect(res.status).toBe(200);
    const json = await res.json();
    expect(json.data).toBeDefined();
  });

  it("5. /api/copilot: Returns 401 Unauthorized when unauthenticated and CRON_SECRET is missing", async () => {
    vi.mocked(getServerSession).mockResolvedValue(null);

    const req = new NextRequest("http://localhost:3000/api/copilot", {
      method: "POST",
      body: JSON.stringify({ messages: [{ role: "user", content: "Test" }] }),
    });
    const res = await copilotPost(req);

    expect(res.status).toBe(401);
    const json = await res.json();
    expect(json.error.code).toBe("UNAUTHORIZED");
  });
});
