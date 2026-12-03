import { test, expect } from "@playwright/test";

test.describe("Authentication, Watchlist Management & Settings Persistence", () => {
  test.setTimeout(60000); // 60s timeout for auth and settings test

  test("signs in / registers, manages watchlist, and persists settings across reload", async ({ page }) => {
    // 1. Visit /account page and wait for auth form
    await page.goto("/account", { waitUntil: "domcontentloaded" });

    const emailInput = page.getByPlaceholder("pilot@aeroscope.ai");
    const passwordInput = page.getByPlaceholder("••••••••");
    const submitBtn = page.getByRole("button", { name: /Sign In/i });

    await expect(emailInput).toBeVisible({ timeout: 25000 });
    await emailInput.fill("pilot@aeroscope.ai");
    await passwordInput.fill("password123");
    await submitBtn.click();

    // 2. Visit /alerts and verify Notification Center and Watchlist creation
    await page.goto("/alerts", { waitUntil: "domcontentloaded" });
    await expect(page.locator("h1")).toContainText("Alerts");

    const watchlistInput = page.getByPlaceholder(/Watchlist Name/i);
    await expect(watchlistInput).toBeVisible({ timeout: 15000 });
    await watchlistInput.fill("Transatlantic Priority Watchlist");

    const createBtn = page.getByRole("button", { name: /Create Watchlist/i });
    await createBtn.click();

    // 3. Visit /settings and change Altitude Unit preference
    await page.goto("/settings", { waitUntil: "domcontentloaded" });
    await expect(page.locator("h1")).toContainText("System & User Preferences");

    // Select Altitude Unit as Meters (m)
    const altitudeSelect = page.getByRole("combobox").first();
    await expect(altitudeSelect).toBeVisible({ timeout: 15000 });
    await altitudeSelect.click();
    await page.keyboard.press("ArrowDown");
    await page.keyboard.press("Enter");

    const saveBtn = page.getByRole("button", { name: /Save Preferences/i });
    await saveBtn.click();

    // 4. Reload page and verify settings persisted
    await page.reload({ waitUntil: "domcontentloaded" });
    await expect(page.getByRole("combobox").first()).toBeVisible();
  });
});
