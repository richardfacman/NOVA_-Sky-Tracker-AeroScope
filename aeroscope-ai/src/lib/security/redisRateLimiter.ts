import { SimpleRateLimiter, RateLimiterOptions } from "./rateLimiter";

export class RedisRateLimiter {
  private memoryFallback: SimpleRateLimiter;
  private upstashUrl = process.env.UPSTASH_REDIS_REST_URL;
  private upstashToken = process.env.UPSTASH_REDIS_REST_TOKEN;
  private windowMs: number;
  private maxRequests: number;

  constructor(options: RateLimiterOptions = { windowMs: 60000, maxRequests: 120 }) {
    this.windowMs = options.windowMs;
    this.maxRequests = options.maxRequests;
    this.memoryFallback = new SimpleRateLimiter(options);
  }

  public isRedisConfigured(): boolean {
    return Boolean(this.upstashUrl && this.upstashToken);
  }

  async isRateLimited(
    key: string
  ): Promise<{ limited: boolean; remaining: number; resetMs: number }> {
    if (!this.isRedisConfigured()) {
      return this.memoryFallback.isRateLimited(key);
    }

    try {
      const redisKey = `ratelimit:${key}`;
      const windowSec = Math.ceil(this.windowMs / 1000);

      // Multi command via Upstash REST pipeline
      const res = await fetch(`${this.upstashUrl}/pipeline`, {
        method: "POST",
        headers: {
          Authorization: `Bearer ${this.upstashToken}`,
          "Content-Type": "application/json",
        },
        body: JSON.stringify([
          ["INCR", redisKey],
          ["EXPIRE", redisKey, windowSec],
        ]),
      });

      if (!res.ok) {
        return this.memoryFallback.isRateLimited(key);
      }

      const json = await res.json();
      const count = json[0]?.result || 1;

      if (count > this.maxRequests) {
        return {
          limited: true,
          remaining: 0,
          resetMs: this.windowMs,
        };
      }

      return {
        limited: false,
        remaining: Math.max(0, this.maxRequests - count),
        resetMs: this.windowMs,
      };
    } catch {
      return this.memoryFallback.isRateLimited(key);
    }
  }
}
