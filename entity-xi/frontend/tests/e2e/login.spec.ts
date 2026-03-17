import { expect, test } from '@playwright/test';

test.describe('Xi login flow', () => {
  test.beforeEach(async ({ context, page }) => {
    await context.clearCookies();
    await page.addInitScript(() => localStorage.clear());
  });

  test('redirects unauthenticated user to /login', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login$/);
    await expect(page.getByRole('heading', { name: 'Connexion Xi' })).toBeVisible();
  });

  test('shows error when credentials are invalid', async ({ page }) => {
    await page.route('**/api/auth/login', async (route) => {
      await route.fulfill({
        status: 401,
        contentType: 'application/json',
        body: JSON.stringify({ message: 'Invalid username or password' }),
      });
    });

    await page.goto('/login');
    await page.getByLabel("Nom d'utilisateur").fill('john');
    await page.getByLabel('Mot de passe').fill('wrong-password');
    await page.getByRole('button', { name: 'Se connecter' }).click();

    await expect(page.getByText('Invalid username or password')).toBeVisible();
    await expect(page).toHaveURL(/\/login$/);
  });

  test('logs user in and redirects to home when credentials are valid', async ({ page }) => {
    await page.route('**/api/auth/login', async (route) => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ token: 'valid-jwt-token' }),
      });
    });

    await page.goto('/login');
    await page.getByLabel("Nom d'utilisateur").fill('john');
    await page.getByLabel('Mot de passe').fill('secret123');
    await page.getByRole('button', { name: 'Se connecter' }).click();

    await expect(page).toHaveURL('http://127.0.0.1:4173/');

    const storedToken = await page.evaluate(() => localStorage.getItem('token'));
    expect(storedToken).toBe('valid-jwt-token');
  });
});
