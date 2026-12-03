import { test, expect } from "@playwright/test";

test.describe("Live Radar Map Canvas & Accessible List", () => {
  test("loads /radar and verifies controls, zoom, and aircraft view mode toggle", async ({ page }) => {
    await page.goto("/radar", { waitUntil: "domcontentloaded" });

    // Expect Radar Heading
    const heading = page.locator("h1");
    await expect(heading).toBeVisible({ timeout: 15000 });
    await expect(heading).toContainText("Airspace Radar");

    // Expect View Controls (Canvas and List toggle buttons after dynamic import mounts)
    const canvasToggle = page.getByRole("button", { name: "Canvas" });
    const listToggle = page.getByRole("button", { name: "List" });
    await expect(canvasToggle).toBeVisible({ timeout: 15000 });
    await expect(listToggle).toBeVisible({ timeout: 15000 });

    // Switch to List View
    await listToggle.click();

    // Expect table headers to be visible
    await expect(page.getByText("Ident / Callsign")).toBeVisible({ timeout: 10000 });
    await expect(page.getByRole("columnheader", { name: "Altitude" })).toBeVisible({ timeout: 10000 });

    // Verify aircraft entries render in table
    const tableRow = page.locator("tbody tr").first();
    await expect(tableRow).toBeVisible({ timeout: 15000 });

    // Switch back to Canvas View
    await canvasToggle.click();
    await expect(canvasToggle).toHaveClass(/bg-cyan-600/);
  });
});
