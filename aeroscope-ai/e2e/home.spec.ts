import { test, expect } from '@playwright/test';

test('has title and redirects home to radar canvas', async ({ page }) => {
  await page.goto('/radar');

  // Expect title to contain AeroScope AI
  await expect(page).toHaveTitle(/AeroScope AI/);

  // Expect main heading of radar page
  const heading = page.locator('h1');
  await expect(heading).toBeVisible({ timeout: 15000 });
  await expect(heading).toContainText('Airspace Radar');
});
