import { MemoryCache } from "./memoryCache";

export interface CacheStore<T> {
  get(key: string): Promise<T | null> | T | null;
  set(key: string, value: T, ttlMs: number): Promise<void> | void;
  delete(key: string): Promise<void> | void;
}

export class RedisCache<T> implements CacheStore<T> {
  private memoryFallback = new MemoryCache<T>();
  private upstashUrl = process.env.UPSTASH_REDIS_REST_URL;
  private upstashToken = process.env.UPSTASH_REDIS_REST_TOKEN;

  public isRedisConfigured(): boolean {
    return Boolean(this.upstashUrl && this.upstashToken);
  }

  async get(key: string): Promise<T | null> {
    if (!this.isRedisConfigured()) {
      return this.memoryFallback.get(key);
    }

    try {
      const res = await fetch(`${this.upstashUrl}/get/${encodeURIComponent(key)}`, {
        headers: { Authorization: `Bearer ${this.upstashToken}` },
      });
      if (!res.ok) return this.memoryFallback.get(key);
      const json = await res.json();
      if (!json.result) return null;
      return JSON.parse(json.result) as T;
    } catch {
      return this.memoryFallback.get(key);
    }
  }

  async set(key: string, value: T, ttlMs: number): Promise<void> {
    if (!this.isRedisConfigured()) {
      this.memoryFallback.set(key, value, ttlMs);
      return;
    }

    try {
      const ttlSec = Math.max(1, Math.ceil(ttlMs / 1000));
      const strValue = JSON.stringify(value);
      await fetch(
        `${this.upstashUrl}/set/${encodeURIComponent(key)}/${encodeURIComponent(strValue)}/EX/${ttlSec}`,
        {
          headers: { Authorization: `Bearer ${this.upstashToken}` },
        }
      );
    } catch {
      this.memoryFallback.set(key, value, ttlMs);
    }
  }

  async delete(key: string): Promise<void> {
    if (!this.isRedisConfigured()) {
      this.memoryFallback.delete(key);
      return;
    }

    try {
      await fetch(`${this.upstashUrl}/del/${encodeURIComponent(key)}`, {
        headers: { Authorization: `Bearer ${this.upstashToken}` },
      });
    } catch {
      this.memoryFallback.delete(key);
    }
  }
}
