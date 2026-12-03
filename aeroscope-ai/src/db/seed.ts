import { db } from "./index";
import * as schema from "./schema";

export async function seed() {
  console.log("Seeding database...");

  // 1. Users
  const [adminUser] = await db
    .insert(schema.users)
    .values({
      email: "admin@aeroscope.ai",
      passwordHash: "hashed_admin_password_123",
      role: "admin",
    })
    .onConflictDoNothing()
    .returning();

  const [normalUser] = await db
    .insert(schema.users)
    .values({
      email: "pilot@aeroscope.ai",
      passwordHash: "hashed_pilot_password_123",
      role: "user",
    })
    .onConflictDoNothing()
    .returning();

  const userId = normalUser?.id || adminUser?.id;
  if (!userId) {
    console.log("Users already exist or seeded.");
    return;
  }

  // 2. Profiles
  await db.insert(schema.profiles).values({
    userId,
    fullName: "AeroScope Field Test Pilot",
    organization: "Civil Air Patrol",
    bio: "Avid aviation enthusiast and flight tracking analyst.",
  }).onConflictDoNothing();

  // 3. Preferences
  await db.insert(schema.preferences).values({
    userId,
    altitudeUnit: "ft",
    speedUnit: "kt",
    defaultMapLat: 40.7128,
    defaultMapLon: -74.006,
    defaultMapZoom: 8,
    theme: "dark",
  }).onConflictDoNothing();

  // 4. Watchlist
  const [watchlist] = await db
    .insert(schema.watchlists)
    .values({
      userId,
      name: "High Priority Fleet",
      description: "Transatlantic widebody aircraft and emergency squawks",
      isDefault: true,
    })
    .returning();

  if (watchlist) {
    // 5. Watchlist Items
    await db.insert(schema.watchlistItems).values([
      {
        watchlistId: watchlist.id,
        targetType: "AIRCRAFT",
        targetValue: "AAL100",
        notes: "JFK to LHR flagship flight",
      },
      {
        watchlistId: watchlist.id,
        targetType: "SQUAWK",
        targetValue: "7700",
        notes: "Emergency squawk code",
      },
    ]);
  }

  // 6. Saved Map Layouts
  await db.insert(schema.savedMapLayouts).values({
    userId,
    name: "NY Approach Sector",
    centerLat: 40.6413,
    centerLon: -73.7781,
    zoomLevel: 9,
    activeLayers: ["weather_nexrad", "airway_vectors"],
  });

  // 7. Alerts
  const [alert] = await db
    .insert(schema.alerts)
    .values({
      userId,
      title: "Emergency Squawk 7700 Trigger",
      alertType: "SQUAWK_EMERGENCY",
      conditionJson: { squawk: "7700", notifyImmediate: true },
      isEnabled: true,
    })
    .returning();

  // 8. Notification Preferences
  await db.insert(schema.notificationPreferences).values({
    userId,
    emailEnabled: true,
    pushEnabled: true,
    webhookUrl: "https://api.aeroscope.ai/webhooks/alerts",
  }).onConflictDoNothing();

  if (alert) {
    // 9. Notification Deliveries
    await db.insert(schema.notificationDeliveries).values({
      alertId: alert.id,
      userId,
      channel: "EMAIL",
      payloadJson: { flight: "AAL100", squawk: "7700", altitude: 35000 },
      status: "SENT",
    });
  }

  // 10. Research Projects
  const [project] = await db
    .insert(schema.researchProjects)
    .values({
      userId,
      title: "Transatlantic Flight Corridor Density",
      description: "Analysis of North Atlantic Tracks (NAT-A/B/C) traffic volume.",
      queryConfig: { minLat: 40, maxLat: 60, minLon: -60, maxLon: -10 },
    })
    .returning();

  if (project) {
    // 11. Saved Reports
    await db.insert(schema.savedReports).values({
      userId,
      projectId: project.id,
      title: "NAT Airspace Q1 Density Report",
      format: "PDF",
      fileUrl: "https://storage.aeroscope.ai/reports/nat_q1_2026.pdf",
    });
  }

  // 12. Receiver Stations
  await db.insert(schema.receiverStations).values([
    {
      stationCode: "RADAR_JFK_01",
      name: "JFK International Ground ADS-B Feeder",
      operator: "AeroScope Community Network",
      lat: 40.6413,
      lon: -73.7781,
      altitudeM: 15,
      status: "ONLINE",
    },
    {
      stationCode: "RADAR_LHR_02",
      name: "London Heathrow West Feeder",
      operator: "UK Flight Watch",
      lat: 51.47,
      lon: -0.4543,
      altitudeM: 25,
      status: "ONLINE",
    },
  ]).onConflictDoNothing();

  console.log("Database seeded successfully!");
}

if (require.main === module) {
  seed()
    .then(() => process.exit(0))
    .catch((err) => {
      console.error("Seed error:", err);
      process.exit(1);
    });
}
