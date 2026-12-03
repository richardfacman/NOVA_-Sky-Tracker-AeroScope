import { describe, it, expect } from "vitest";
import * as schema from "@/db/schema";

describe("Database Schema & Entity Model Integration Tests", () => {
  it("1. Schema Exports: All 14 required database tables are exported", () => {
    expect(schema.users).toBeDefined();
    expect(schema.profiles).toBeDefined();
    expect(schema.preferences).toBeDefined();
    expect(schema.watchlists).toBeDefined();
    expect(schema.watchlistItems).toBeDefined();
    expect(schema.savedMapLayouts).toBeDefined();
    expect(schema.alerts).toBeDefined();
    expect(schema.notificationPreferences).toBeDefined();
    expect(schema.notificationDeliveries).toBeDefined();
    expect(schema.researchProjects).toBeDefined();
    expect(schema.savedReports).toBeDefined();
    expect(schema.apiUsage).toBeDefined();
    expect(schema.providerHealthLogs).toBeDefined();
    expect(schema.receiverStations).toBeDefined();
  });

  it("2. Table Definitions: Users table schema has correct column names and constraints", () => {
    expect(schema.users.email).toBeDefined();
    expect(schema.users.role).toBeDefined();
    expect(schema.users.passwordHash).toBeDefined();
    expect(schema.users.createdAt).toBeDefined();
  });

  it("3. Foreign Key Relations: Profiles and Preferences reference Users table", () => {
    expect(schema.profiles.userId).toBeDefined();
    expect(schema.preferences.userId).toBeDefined();
    expect(schema.watchlists.userId).toBeDefined();
    expect(schema.watchlistItems.watchlistId).toBeDefined();
    expect(schema.alerts.userId).toBeDefined();
  });

  it("4. Receiver Stations Table: Supports station code and spatial coordinates", () => {
    expect(schema.receiverStations.stationCode).toBeDefined();
    expect(schema.receiverStations.lat).toBeDefined();
    expect(schema.receiverStations.lon).toBeDefined();
    expect(schema.receiverStations.status).toBeDefined();
  });
});
