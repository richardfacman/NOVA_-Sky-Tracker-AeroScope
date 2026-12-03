import { test, expect } from "@playwright/test";

const routes = [
  { path: "/radar", expectedTitle: "Airspace Radar" },
  { path: "/flights", expectedTitle: "Live Flights" },
  { path: "/airports", expectedTitle: "Airports" },
  { path: "/aircraft", expectedTitle: "Aircraft Fleet" },
  { path: "/playback", expectedTitle: "Playback" },
  { path: "/weather", expectedTitle: "Aviation Weather" },
  { path: "/copilot", expectedTitle: "Copilot" },
  { path: "/analytics", expectedTitle: "Airspace Analytics" },
  { path: "/alerts", expectedTitle: "Alerts" },
  { path: "/news", expectedTitle: "Aviation News" },
  { path: "/learn", expectedTitle: "Aviation Knowledge" },
  { path: "/research", expectedTitle: "Spatial Aviation Research" },
  { path: "/receivers", expectedTitle: "ADS-B Receiver Station" },
  { path: "/settings", expectedTitle: "System & User Preferences" },
  { path: "/account", expectedTitle: "Sign In" },
  { path: "/admin", expectedTitle: "Restricted Admin Portal" },
];

test.describe("App Shell Navigation & Route Verification", () => {
  for (const { path, expectedTitle } of routes) {
    test(`visits route ${path} and verifies heading "${expectedTitle}"`, async ({ page }) => {
      await page.goto(path, { waitUntil: "domcontentloaded" });

      const heading = page.locator("h1");
      await expect(heading).toBeVisible({ timeout: 15000 });
      await expect(heading).toContainText(expectedTitle);
    });
  }
});
