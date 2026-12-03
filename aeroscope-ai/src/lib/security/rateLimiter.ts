export interface RateLimiterOptions {
  windowMs: number;
  maxRequests: number;
}

export class SimpleRateLimiter {
  private requests = new Map<string, number[]>();
  private windowMs: number;
  private maxRequests: number;

  constructor(options: RateLimiterOptions = { windowMs: 60000, maxRequests: 60 }) {
    this.windowMs = options.windowMs;
    this.maxRequests = options.maxRequests;
  }

  isRateLimited(key: string): { limited: boolean; remaining: number; resetMs: number } {
    const now = Date.now();
    const timestamps = (this.requests.get(key) || []).filter(
      (time) => now - time < this.windowMs
    );

    if (timestamps.length >= this.maxRequests) {
      const oldest = timestamps[0];
      const resetMs = this.windowMs - (now - oldest);
      return { limited: true, remaining: 0, resetMs };
    }

    timestamps.push(now);
    this.requests.set(key, timestamps);
    return {
      limited: false,
      remaining: this.maxRequests - timestamps.length,
      resetMs: this.windowMs,
    };
  }

  reset(key?: string): void {
    if (key) {
      this.requests.delete(key);
    } else {
      this.requests.clear();
    }
  }
}
