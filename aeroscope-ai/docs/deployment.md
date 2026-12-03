# AeroScope AI - Production Deployment Guide (Vercel + Neon + Upstash)

This guide provides exact step-by-step instructions for deploying AeroScope AI to production using **Vercel** (hosting & cron jobs), **Neon.tech** (managed PostgreSQL with PostGIS), and **Upstash** (serverless Redis caching and rate limiting).

---

## 1. Managed Database Provisioning (Neon.tech PostgreSQL + PostGIS)

1. Sign in to [Neon.tech](https://neon.tech) and create a new project named `aeroscope-prod`.
2. In the Neon SQL Console, enable the PostGIS extension:
   ```sql
   CREATE EXTENSION IF NOT EXISTS postgis;
   ```
3. Copy the pooled connection string from the Neon dashboard:
   ```text
   DATABASE_URL="postgresql://user:password@ep-cool-db.us-east-2.aws.neon.tech/neondb?sslmode=require"
   ```

---

## 2. Distributed Cache & Rate Limiting Provisioning (Upstash Redis)

1. Sign in to [Upstash Console](https://console.upstash.com) and create a new serverless Redis database named `aeroscope-redis`.
2. Select Regional or Global replication.
3. In the Upstash Dashboard under **REST API**, copy:
   - `UPSTASH_REDIS_REST_URL` (e.g. `https://cool-name-12345.upstash.io`)
   - `UPSTASH_REDIS_REST_TOKEN` (bearer token string)

---

## 3. Database Schema Migrations & Seeding

From your local machine or CI/CD deployment runner, configure `DATABASE_URL` pointing to Neon PostgreSQL and execute:

```bash
# 1. Apply Drizzle DDL migration statements to Neon database
npm run db:push

# 2. Seed initial admin user accounts and preference defaults
npm run db:seed
```

---

## 4. Vercel Hosting & Environment Variable Configuration

1. Push your repository to GitHub or GitLab.
2. Import project into [Vercel Dashboard](https://vercel.com/new).
3. Vercel automatically detects Next.js framework settings and reads [`vercel.json`](file:///C:/Users/mdfai/StudioProjects/SkyTracker/aeroscope-ai/vercel.json) to configure Vercel Cron jobs (`/api/alerts/evaluate` scheduled every 5 minutes).
4. Configure the complete list of Production Environment Variables in Vercel Project Settings:

### Complete Production Environment Variables List

| Variable Name | Required | Example / Description |
| :--- | :---: | :--- |
| `DATABASE_URL` | **Yes** | `postgresql://user:pass@ep-cool-db.us-east-2.aws.neon.tech/neondb?sslmode=require` |
| `NEXTAUTH_SECRET` | **Yes** | `a_super_secure_32_plus_character_nextauth_secret_key_2026` (Must be $\ge 32$ characters) |
| `NEXTAUTH_URL` | **Yes** | `https://your-aeroscope-app.vercel.app` (Canonical domain) |
| `AEROSCOPE_DATA_MODE` | **Yes** | `live` (or `demo` for static seed fixtures) |
| `NEXT_PUBLIC_DEMO_MODE` | **Yes** | `false` (or `true` if operating without live key) |
| `AIRNAV_API_KEY` | Optional | AirNav Radar REST API Key for live ADS-B flight feeds |
| `ANTHROPIC_API_KEY` | Optional | Anthropic Claude API Key for server AI Copilot tool calling |
| `ANTHROPIC_MODEL` | Optional | `claude-sonnet-5-5` (or `claude-3-5-sonnet-20241022`) |
| `CRON_SECRET` | **Yes** | `aeroscope_cron_worker_secret_2026` (Secret key header for Vercel Cron `/api/alerts/evaluate`) |
| `UPSTASH_REDIS_REST_URL` | Optional | `https://your-upstash-redis-url.upstash.io` |
| `UPSTASH_REDIS_REST_TOKEN` | Optional | `your_upstash_redis_bearer_token` |
| `NEXT_PUBLIC_APP_URL` | **Yes** | `https://your-aeroscope-app.vercel.app` |
| `NEXT_PUBLIC_WEATHER_TILE_URL` | Optional | `https://tile.openweathermap.org/map/precipitation_new/{z}/{x}/{y}.png` |

5. Click **Deploy**. Vercel compiles static pages and deploys serverless route handlers and cron schedules.

---

## 5. Vercel Cron Verification

Vercel automatically registers the `/api/alerts/evaluate` cron job specified in `vercel.json`:
- **Schedule:** `*/5 * * * *` (Every 5 minutes)
- **Security:** Vercel automatically passes `Authorization: Bearer <CRON_SECRET>` matching `process.env.CRON_SECRET`.

---

## 6. Alternative Docker Production Container Deployment

```bash
# Build production Docker image
docker build -t aeroscope-ai:latest .

# Run container with environment variables
docker run -d \
  -p 3000:3000 \
  -e DATABASE_URL="postgresql://user:pass@host:5432/dbname?sslmode=require" \
  -e NEXTAUTH_SECRET="a_super_secure_32_plus_character_nextauth_secret_key" \
  -e NEXTAUTH_URL="http://localhost:3000" \
  -e AEROSCOPE_DATA_MODE="demo" \
  --name aeroscope \
  aeroscope-ai:latest
```
