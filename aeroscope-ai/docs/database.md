# AeroScope AI - Database Architecture & Migration Guide

## Overview
AeroScope AI uses **PostgreSQL 15+** with **PostGIS** extensions for high-performance spatial tracking and telemetry analysis. The schema and database interactions are managed via **Drizzle ORM**.

---

## Environment Setup

### 1. Start Local Postgres + PostGIS via Docker
Start the Docker container running PostgreSQL 15 + PostGIS:

```bash
docker-compose up -d
```

This starts a local PostGIS instance exposed on port `5432`:
- **Database:** `aeroscope`
- **User:** `postgres`
- **Password:** `postgrespassword`
- **Connection URL:** `postgresql://postgres:postgrespassword@localhost:5432/aeroscope`

---

## Migration & Schema Management Commands

### 1. Generate SQL Migrations
Generate SQL migration files from Drizzle schema definitions ([`src/db/schema.ts`](../src/db/schema.ts)):

```bash
npx drizzle-kit generate
```

Migration files will be generated in `./src/db/migrations/`.

### 2. Apply Migrations to Database
Push schema changes or execute pending migrations:

```bash
npx drizzle-kit push
```

### 3. Seed Database
Run the seed script ([`src/db/seed.ts`](../src/db/seed.ts)) to populate initial test users, profiles, watchlists, alerts, and receiver stations:

```bash
npx tsx src/db/seed.ts
```

---

## Schema & Tables Summary

| Table Name | Purpose | Primary / Foreign Keys & Indexes |
| :--- | :--- | :--- |
| `users` | User accounts and authentication credentials | `id` (PK), Unique Index on `email` |
| `profiles` | User profile, organization, and bio | `user_id` (FK -> `users.id`, Unique) |
| `preferences` | Map units (`ft`/`m`, `kt`/`kmh`), theme, and default coordinates | `user_id` (FK -> `users.id`, Unique) |
| `watchlists` | Saved custom watchlists | `user_id` (FK -> `users.id`) |
| `watchlist_items` | Tracked callsigns, tail numbers, squawks | `watchlist_id` (FK -> `watchlists.id`), Index on `target_value` |
| `saved_map_layouts` | Saved map center, zoom, and active layers | `user_id` (FK -> `users.id`) |
| `alerts` | Custom geofence & squawk emergency triggers | `user_id` (FK -> `users.id`), Index on `alert_type` |
| `notification_preferences` | Email, push, and webhook preferences | `user_id` (FK -> `users.id`, Unique) |
| `notification_deliveries` | Log of dispatched alert notifications | `alert_id` (FK -> `alerts.id`), `user_id` (FK -> `users.id`) |
| `research_projects` | Spatial analysis query configurations | `user_id` (FK -> `users.id`) |
| `saved_reports` | Generated flight density PDF reports | `project_id` (FK -> `research_projects.id`) |
| `api_usage` | Telemetry API request metrics | `user_id` (FK -> `users.id`), Indexes on `endpoint` & `timestamp` |
| `provider_health_logs` | AirNav / OpenSky provider health logs | Indexes on `provider_name` & `recorded_at` |
| `receiver_stations` | ADS-B ground receiver feeder stations | Spatial Coordinate Index on (`lat`, `lon`), Unique Index on `station_code` |
