import { test, expect } from "@playwright/test";

test.describe("Aircraft Search, Selection, URL Sync & Detail Panel", () => {
  test.setTimeout(60000); // 60s timeout for map reload test

  test("searches, selects aircraft, displays detail panel, updates URL, and restores on reload", async ({ page }) => {
    // 1. Visit radar canvas
    await page.goto("/radar", { waitUntil: "domcontentloaded" });

    // 2. Switch to List view
    const listToggle = page.getByRole("button", { name: "List" });
    await expect(listToggle).toBeVisible({ timeout: 15000 });
    await listToggle.click();

    // 3. Search for AAL100 in FlightFilters input
    const searchInput = page.getByPlaceholder(/Search flight/i);
    await expect(searchInput).toBeVisible({ timeout: 15000 });
    await searchInput.fill("AAL100");

    // 4. Click AAL100 in search dropdown results
    const aalOption = page.getByText("AAL100").first();
    await expect(aalOption).toBeVisible({ timeout: 15000 });
    await aalOption.click();

    // 5. Detail Panel opens with complete flight parameters
    await expect(page.getByTestId("flight-detail-panel")).toBeVisible({ timeout: 15000 });
    await expect(page.getByText("American Airlines").first()).toBeVisible({ timeout: 10000 });
    await expect(page.getByText("B788").first()).toBeVisible({ timeout: 10000 });
    await expect(page.getByText("JFK").first()).toBeVisible({ timeout: 10000 });
    await expect(page.getByText("LHR").first()).toBeVisible({ timeout: 10000 });

    // 6. Verify URL contains ?flight=a00001
    await expect(page).toHaveURL(/flight=a00001/);

    // 7. Reload page with URL parameter ?flight=a00001 and verify auto-restoration
    await page.goto("/radar?flight=a00001", { waitUntil: "domcontentloaded" });
    await expect(page.getByTestId("flight-detail-panel")).toBeVisible({ timeout: 25000 });
    await expect(page.getByText("American Airlines").first()).toBeVisible({ timeout: 15000 });

    // 8. Search incomplete aircraft (N123AB / a00014) which has null flight number & destination
    const searchInputAfterReload = page.getByPlaceholder(/Search flight/i);
    await searchInputAfterReload.fill("N123AB");

    const gaOption = page.getByText("N123AB").first();
    await expect(gaOption).toBeVisible({ timeout: 15000 });
    await gaOption.click();

    // Verify "Unavailable" displays for missing fields
    const unavailableBadge = page.getByText("Unavailable").first();
    await expect(unavailableBadge).toBeVisible({ timeout: 15000 });
  });
});
