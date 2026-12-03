import { test, expect } from "@playwright/test";

const auditRoutes = [
  "/radar",
  "/flights",
  "/airports",
  "/weather",
  "/playback",
  "/analytics",
  "/copilot",
  "/alerts",
];

test.describe("Responsive Viewport Audit (Desktop 1440px & Mobile 390px)", () => {
  test.use({ viewport: { width: 1440, height: 900 } });

  for (const path of auditRoutes) {
    test(`Desktop (1440px): visits ${path} without horizontal overflow`, async ({ page }) => {
      await page.goto(path, { waitUntil: "domcontentloaded" });
      await page.waitForTimeout(500);

      const scrollWidth = await page.evaluate(() => document.documentElement.scrollWidth);
      const clientWidth = await page.evaluate(() => document.documentElement.clientWidth);

      expect(scrollWidth).toBeLessThanOrEqual(clientWidth + 1);

      await page.screenshot({ path: `e2e/screenshots/desktop_${path.replace("/", "") || "home"}.png` });
    });
  }
});

test.describe("Mobile Viewport Audit (Mobile 390px)", () => {
  test.use({ viewport: { width: 390, height: 844 } });

  for (const path of auditRoutes) {
    test(`Mobile (390px): visits ${path} without horizontal overflow`, async ({ page }) => {
      await page.goto(path, { waitUntil: "domcontentloaded" });
      await page.waitForTimeout(500);

      const scrollWidth = await page.evaluate(() => document.documentElement.scrollWidth);
      const clientWidth = await page.evaluate(() => document.documentElement.clientWidth);

      expect(scrollWidth).toBeLessThanOrEqual(clientWidth + 1);

      await page.screenshot({ path: `e2e/screenshots/mobile_${path.replace("/", "") || "home"}.png` });
    });
  }
});
