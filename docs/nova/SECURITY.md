# NOVA Backend & Mobile Security Specification

## 1. Route Authorization Matrix (`aeroscope-ai`)

| Route Endpoint | HTTP Method | Auth Strategy | Rate Limit | Input Validation | Sensitive Data Handling |
| :--- | :---: | :--- | :--- | :--- | :--- |
| `/api/auth/mobile/device-token` | `POST` | Device Auth (Public) | 10 req/min IP | Zod (`deviceId`) | Hashes tokens in DB |
| `/api/nova/chat` | `POST` | Bearer JWT / Cron Secret | 30 req/min User | Zod (`NovaChatSchema`) | Number Grounding Guard + Prompt-Injection Sanitizer |
| `/api/nova/aircraft/nearby` | `GET` | Public / Bearer JWT | 60 req/min IP | Zod (`NearbyQuerySchema`) | Transmits coarse Geohash cell only |
| `/api/explorer/aggregates` | `GET` | Public | 60 req/min IP | Zod (`ExplorerQuerySchema`) | Enforces $k$-anonymity threshold ($k \ge 5$) |
| `/api/user/data` | `DELETE` | Bearer JWT / Device Token | 5 req/hour User | Zod (`DeleteDataSchema`) | Hard deletes device rows across all DB tables |
| `/api/flights/live` | `GET` | Public | 60 req/min IP | Zod (`BoundingBoxSchema`) | Non-exact bounding box filtering |
| `/api/watchlists` | `POST` | Bearer JWT | 30 req/min User | Zod (`WatchlistSchema`) | User-isolated CRUD |

---

## 2. Production Rate Limiter Fail-Closed Policy

In production deployment, the rate limiter uses Upstash Redis for distributed state tracking. If Upstash configuration keys (`UPSTASH_REDIS_REST_URL`, `UPSTASH_REDIS_REST_TOKEN`) are missing or unreachable in production, the rate limiter **fails closed** (`503 Service Unavailable / RATE_LIMITER_UNAVAILABLE`). Local development environment bypasses this with in-memory fallback.

---

## 3. Secret Isolation & Owner Replacement Notice

> **CRITICAL OWNER SECURITY NOTICE**: `NEXTAUTH_SECRET` and `CRON_SECRET` contained in developer documentation and development `.env.example` templates MUST be rotated and replaced with newly generated 64-character random cryptographic secrets prior to any staging or production deployment. No development secret keys exist in source control.

---

## 4. Security Headers (`next.config.js`)

All HTTP responses served by `aeroscope-ai` enforce the following security headers:
- `Content-Security-Policy`: `default-src 'self'; script-src 'self' 'unsafe-inline'; object-src 'none'; frame-ancestors 'none'`
- `X-Content-Type-Options`: `nosniff`
- `X-Frame-Options`: `DENY`
- `Strict-Transport-Security`: `max-age=31536000; includeSubDomains; preload`
- `Referrer-Policy`: `strict-origin-when-cross-origin`
