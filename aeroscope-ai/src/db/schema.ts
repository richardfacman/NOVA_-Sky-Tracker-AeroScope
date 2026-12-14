import {
  pgTable,
  uuid,
  varchar,
  text,
  boolean,
  integer,
  doublePrecision,
  timestamp,
  jsonb,
  index,
  uniqueIndex,
} from "drizzle-orm/pg-core";

// 1. Users Table
export const users = pgTable(
  "users",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    email: varchar("email", { length: 255 }).notNull().unique(),
    passwordHash: varchar("password_hash", { length: 255 }),
    role: varchar("role", { length: 50 }).notNull().default("user"), // "user" | "admin"
    plan: varchar("plan", { length: 50 }).notNull().default("explorer"), // "explorer" | "plus" | "researcher" | "professional"
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    uniqueIndex("users_email_idx").on(table.email),
  ]
);

// 2. Profiles Table
export const profiles = pgTable(
  "profiles",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" })
      .unique(),
    fullName: varchar("full_name", { length: 255 }),
    avatarUrl: text("avatar_url"),
    organization: varchar("organization", { length: 255 }),
    bio: text("bio"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("profiles_user_id_idx").on(table.userId),
  ]
);

// 3. Preferences Table
export const preferences = pgTable(
  "preferences",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" })
      .unique(),
    altitudeUnit: varchar("altitude_unit", { length: 10 }).notNull().default("ft"),
    speedUnit: varchar("speed_unit", { length: 10 }).notNull().default("kt"),
    defaultMapLat: doublePrecision("default_map_lat").notNull().default(40.7128),
    defaultMapLon: doublePrecision("default_map_lon").notNull().default(-74.006),
    defaultMapZoom: doublePrecision("default_map_zoom").notNull().default(7),
    theme: varchar("theme", { length: 20 }).notNull().default("dark"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("preferences_user_id_idx").on(table.userId),
  ]
);

// 4. Watchlists Table
export const watchlists = pgTable(
  "watchlists",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    name: varchar("name", { length: 255 }).notNull(),
    description: text("description"),
    isDefault: boolean("is_default").notNull().default(false),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("watchlists_user_id_idx").on(table.userId),
  ]
);

// 5. Watchlist Items Table
export const watchlistItems = pgTable(
  "watchlist_items",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    watchlistId: uuid("watchlist_id")
      .notNull()
      .references(() => watchlists.id, { onDelete: "cascade" }),
    targetType: varchar("target_type", { length: 50 }).notNull(), // AIRCRAFT, AIRLINE, AIRPORT, SQUAWK
    targetValue: varchar("target_value", { length: 100 }).notNull(),
    notes: text("notes"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
  },
  (table) => [
    index("watchlist_items_watchlist_id_idx").on(table.watchlistId),
    index("watchlist_items_target_val_idx").on(table.targetValue),
  ]
);

// 6. Saved Map Layouts Table
export const savedMapLayouts = pgTable(
  "saved_map_layouts",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    name: varchar("name", { length: 255 }).notNull(),
    centerLat: doublePrecision("center_lat").notNull(),
    centerLon: doublePrecision("center_lon").notNull(),
    zoomLevel: doublePrecision("zoom_level").notNull(),
    activeLayers: jsonb("active_layers").default([]),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("saved_map_layouts_user_id_idx").on(table.userId),
  ]
);

// 7. Alerts Table
export const alerts = pgTable(
  "alerts",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    title: varchar("title", { length: 255 }).notNull(),
    alertType: varchar("alert_type", { length: 50 }).notNull(), // GEOFENCE, SQUAWK_EMERGENCY, ALTITUDE_THRESHOLD, PROXIMITY
    conditionJson: jsonb("condition_json").notNull(),
    isEnabled: boolean("is_enabled").notNull().default(true),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("alerts_user_id_idx").on(table.userId),
    index("alerts_type_idx").on(table.alertType),
  ]
);

// 8. Notification Preferences Table
export const notificationPreferences = pgTable(
  "notification_preferences",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" })
      .unique(),
    emailEnabled: boolean("email_enabled").notNull().default(true),
    pushEnabled: boolean("push_enabled").notNull().default(true),
    webhookUrl: text("webhook_url"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("notification_pref_user_id_idx").on(table.userId),
  ]
);

// 9. Notification Deliveries Table
export const notificationDeliveries = pgTable(
  "notification_deliveries",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    alertId: uuid("alert_id")
      .notNull()
      .references(() => alerts.id, { onDelete: "cascade" }),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    channel: varchar("channel", { length: 50 }).notNull(), // EMAIL, PUSH, WEBHOOK
    payloadJson: jsonb("payload_json"),
    status: varchar("status", { length: 50 }).notNull().default("SENT"),
    deliveredAt: timestamp("delivered_at").notNull().defaultNow(),
  },
  (table) => [
    index("notification_deliv_alert_id_idx").on(table.alertId),
    index("notification_deliv_user_id_idx").on(table.userId),
  ]
);

// 10. Research Projects Table
export const researchProjects = pgTable(
  "research_projects",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    title: varchar("title", { length: 255 }).notNull(),
    description: text("description"),
    queryConfig: jsonb("query_config"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    index("research_projects_user_id_idx").on(table.userId),
  ]
);

// 11. Saved Reports Table
export const savedReports = pgTable(
  "saved_reports",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id")
      .notNull()
      .references(() => users.id, { onDelete: "cascade" }),
    projectId: uuid("project_id").references(() => researchProjects.id, { onDelete: "set null" }),
    title: varchar("title", { length: 255 }).notNull(),
    format: varchar("format", { length: 20 }).notNull().default("PDF"),
    fileUrl: text("file_url"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
  },
  (table) => [
    index("saved_reports_user_id_idx").on(table.userId),
    index("saved_reports_project_id_idx").on(table.projectId),
  ]
);

// 12. API Usage Table
export const apiUsage = pgTable(
  "api_usage",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    userId: uuid("user_id").references(() => users.id, { onDelete: "set null" }),
    endpoint: varchar("endpoint", { length: 255 }).notNull(),
    statusCode: integer("status_code").notNull(),
    requestCount: integer("request_count").notNull().default(1),
    timestamp: timestamp("timestamp").notNull().defaultNow(),
  },
  (table) => [
    index("api_usage_user_id_idx").on(table.userId),
    index("api_usage_endpoint_idx").on(table.endpoint),
    index("api_usage_timestamp_idx").on(table.timestamp),
  ]
);

// 13. Provider Health Logs Table
export const providerHealthLogs = pgTable(
  "provider_health_logs",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    providerName: varchar("provider_name", { length: 100 }).notNull(),
    mode: varchar("mode", { length: 20 }).notNull(),
    isHealthy: boolean("is_healthy").notNull(),
    message: text("message"),
    responseTimeMs: integer("response_time_ms"),
    recordedAt: timestamp("recorded_at").notNull().defaultNow(),
  },
  (table) => [
    index("provider_health_name_idx").on(table.providerName),
    index("provider_health_recorded_idx").on(table.recordedAt),
  ]
);

// 14. Receiver Stations Table
export const receiverStations = pgTable(
  "receiver_stations",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    stationCode: varchar("station_code", { length: 100 }).notNull().unique(),
    name: varchar("name", { length: 255 }).notNull(),
    operator: varchar("operator", { length: 255 }),
    lat: doublePrecision("lat").notNull(),
    lon: doublePrecision("lon").notNull(),
    altitudeM: doublePrecision("altitude_m"),
    locationGeom: text("location_geom"), // PostGIS Point geometry text representation
    status: varchar("status", { length: 50 }).notNull().default("ONLINE"),
    lastPing: timestamp("last_ping").notNull().defaultNow(),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  },
  (table) => [
    uniqueIndex("receiver_station_code_idx").on(table.stationCode),
    index("receiver_coords_idx").on(table.lat, table.lon),
  ]
);

// 15. NOVA Anonymous Device Accounts Table
export const deviceAccounts = pgTable(
  "device_accounts",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    deviceId: varchar("device_id", { length: 255 }).notNull().unique(),
    tokenHash: varchar("token_hash", { length: 255 }).notNull(),
    createdAt: timestamp("created_at").notNull().defaultNow(),
    revokedAt: timestamp("revoked_at"),
  },
  (table) => [
    uniqueIndex("device_acc_device_id_idx").on(table.deviceId),
  ]
);

// 16. NOVA Synced Observations Table (Privacy-Preserving Coarse Geohash, NO exact Lat/Lon)
export const novaObservations = pgTable(
  "nova_observations",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    deviceId: varchar("device_id", { length: 255 }).notNull(),
    targetId: varchar("target_id", { length: 255 }).notNull(),
    targetName: varchar("target_name", { length: 255 }).notNull(),
    objectType: varchar("object_type", { length: 50 }).notNull(),
    coarseGeohash: varchar("coarse_geohash", { length: 10 }).notNull(), // Level 5 (~5km cell)
    coarseTimeBucket: varchar("coarse_time_bucket", { length: 50 }).notNull(),
    evidenceFingerprint: varchar("evidence_fingerprint", { length: 255 }).notNull(),
    notes: text("notes"),
    createdAt: timestamp("created_at").notNull().defaultNow(),
  },
  (table) => [
    index("nova_obs_device_id_idx").on(table.deviceId),
    index("nova_obs_geohash_idx").on(table.coarseGeohash),
  ]
);

// 17. NOVA Mission Progress Sync Table
export const novaMissionSync = pgTable(
  "nova_mission_sync",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    deviceId: varchar("device_id", { length: 255 }).notNull(),
    missionId: varchar("mission_id", { length: 255 }).notNull(),
    progress: integer("progress").notNull().default(0),
    completedAt: timestamp("completed_at"),
  },
  (table) => [
    index("nova_mission_device_id_idx").on(table.deviceId),
  ]
);

// 18. NOVA Global Sky Explorer Aggregates Table (K-Anonymity Threshold k >= 5)
export const novaExplorerAggregates = pgTable(
  "nova_explorer_aggregates",
  {
    geohash: varchar("geohash", { length: 10 }).primaryKey(),
    activeObserversCount: integer("active_observers_count").notNull().default(0),
    flightDensityCount: integer("flight_density_count").notNull().default(0),
    avgSkyVisibilityScore: integer("avg_sky_visibility_score").notNull().default(0),
    updatedAt: timestamp("updated_at").notNull().defaultNow(),
  }
);

// 19. Audit Logs Table for Admin Actions
export const auditLogs = pgTable(
  "audit_logs",
  {
    id: uuid("id").primaryKey().defaultRandom(),
    action: varchar("action", { length: 255 }).notNull(),
    actorId: varchar("actor_id", { length: 255 }).notNull(),
    details: text("details"),
    timestamp: timestamp("timestamp").notNull().defaultNow(),
  },
  (table) => [
    index("audit_logs_actor_idx").on(table.actorId),
    index("audit_logs_timestamp_idx").on(table.timestamp),
  ]
);
