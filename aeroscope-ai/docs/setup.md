# AeroScope AI - Setup & Installation Guide

Welcome to AeroScope AI. This guide provides step-by-step setup instructions for local development, environment configuration, database seeding, and testing.

---

## Prerequisites
- **Node.js:** v18.17+ or v20.0+ (LTS recommended)
- **npm:** v9+
- **Docker & Docker Compose:** Required for running local PostgreSQL 15 with PostGIS (`postgis/postgis:15-3.3`)

---

## 1. Local Environment Configuration

### Windows PowerShell Commands
```powershell
Copy-Item .env.example .env.local
```

### Windows CMD Commands
```cmd
copy .env.example .env.local
```

### Complete Environment Variables Matrix

| Variable Name | Required | Default / Mode | Description |
| :--- | :---: | :--- | :--- |
| `AEROSCOPE_DATA_MODE` | **Yes** | `demo` or `live` | Mode switch: `demo` loads ~30 seeded flight vectors; `live` connects to AirNav Radar API |
| `NEXT_PUBLIC_DEMO_MODE` | **Yes** | `true` | Client-side flag displaying `DemoBanner` whenever demo mode is active |
| `DATABASE_URL` | **Yes** | `postgresql://aeroscope:aeroscope_secret@localhost:5432/aeroscope_db` | PostgreSQL + PostGIS database connection string |
| `NEXTAUTH_SECRET` | **Yes** | 32+ char secret | Auth.js JWT signing secret (required 32+ characters in production) |
| `NEXTAUTH_URL` | **Yes** | `http://localhost:3000` | Canonical app origin URL |
| `AIRNAV_API_KEY` | Optional | Server-Only Secret | AirNav Radar REST API Key for live telemetry mode |
| `ANTHROPIC_API_KEY` | Optional | Server-Only Secret | Anthropic API Key for server-side AI Copilot tool calling |
| `ANTHROPIC_MODEL` | Optional | `claude-3-5-sonnet-20241022` | Configurable Claude model name for server AI Copilot tool use |
| `CRON_SECRET` | Optional | Server-Only Secret | Secret token header (`x-cron-secret`) for Vercel Cron background alert evaluation worker |
| `UPSTASH_REDIS_REST_URL` | Optional | Server-Only URL | Upstash Redis REST URL for distributed caching and IP rate limiting (falls back to memory in dev) |
| `UPSTASH_REDIS_REST_TOKEN` | Optional | Server-Only Secret | Upstash Redis REST bearer token |
| `NEXT_PUBLIC_WEATHER_TILE_URL` | Optional | Public Client URL | Optional NEXRAD precipitation radar tile template URL for MapLibre GL overlay |

---

## 2. PostgreSQL + PostGIS Windows Docker Setup

Start local PostGIS database using Docker Desktop (PowerShell / CMD):
```powershell
docker compose up -d
```

Verify PostGIS container status:
```powershell
docker compose ps
```

Generate Drizzle SQL migrations into `database/migrations/`:
```powershell
npm run db:generate
```

Push database schema to PostgreSQL:
```powershell
npm run db:push
```

Seed initial database fixtures (admin users, preference defaults, receiver stations):
```powershell
npm run db:seed
```

---

## 3. Running Development Server

Start Next.js App Router in development mode:
```powershell
npm run dev
```

Open [http://localhost:3000](http://localhost:3000) in your browser. The app will automatically load the `/radar` live canvas.

---

## 4. Verification & Testing Commands

Execute non-interactive linting check:
```powershell
npm run lint
```

Execute TypeScript strict compiler check:
```powershell
npm run typecheck
```

Execute Vitest unit & integration test suite (71 tests across 14 test files):
```powershell
npm test
```

Execute Playwright end-to-end test suite (35 tests including desktop 1440px and mobile 390px viewport audits):
```powershell
npm run test:e2e
```

Build Next.js production bundle:
```powershell
npm run build
```

Run production server locally:
```powershell
npm start
```
