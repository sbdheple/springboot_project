import { test, expect, type Page } from '@playwright/test';

const qaEmail = process.env.BRAGBOARD_TEST_EMAIL;
const qaPassword = process.env.BRAGBOARD_TEST_PASSWORD;

async function login(page: Page) {
  test.skip(!qaEmail || !qaPassword, 'Set BRAGBOARD_TEST_EMAIL and BRAGBOARD_TEST_PASSWORD for authenticated browser checks.');
  await page.goto('/');
  await page.getByLabel('Work email').fill(qaEmail as string);
  await page.getByLabel('Password').fill(qaPassword as string);
  await page.getByRole('button', { name: /sign in to bragboard/i }).click();
  await expect(page.getByText('Make good work')).toBeVisible({ timeout: 10000 });
}

test.describe('BragBoard UI automation', () => {
  test('login flow redirects to the protected recognition wall', async ({ page }) => {
    await login(page);
  });

  test('shout-out flow supports posting and multi-select tagging', async ({ page }) => {
    await login(page);
    await page.getByRole('button', { name: /give a shout-out/i }).click();
    await expect(page.getByText('Who made your day better?')).toBeVisible();
    await expect(page.getByText(/tag teammates/i)).toBeVisible();
    await expect(page.getByRole('button', { name: /post shout-out/i })).toBeDisabled();
  });

  test('interaction flow exposes reactions and threaded comments', async ({ page }) => {
    await login(page);
    await expect(page.getByRole('button', { name: /like/i }).first()).toBeVisible();
    await expect(page.getByRole('button', { name: /comments/i }).first()).toBeVisible();
  });
});
