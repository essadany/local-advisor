import { test, expect } from '@playwright/test'

test('home page renders the hero', async ({ page }) => {
  await page.goto('/')
  await expect(
    page.getByRole('heading', { name: /Découvrez les meilleurs lieux/i }),
  ).toBeVisible()
})
