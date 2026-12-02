import { randomUUID } from 'node:crypto';
import { expect, test } from '@playwright/test';
import { AuthPage } from '../pages/auth.page';
import { RecognitionWallPage } from '../pages/recognition-wall.page';

const demoEmail = process.env.BRAGBOARD_TEST_EMAIL || 'maya.chen@bragboard.co';
const demoPassword = process.env.BRAGBOARD_TEST_PASSWORD || 'BragBoard123!';

test('registration_validDetails_opensRecognitionWall', async ({ page }) => {
  const auth = new AuthPage(page);
  await auth.open();
  await auth.openSignUp();
  await auth.signUp('Playwright Tester', `playwright-${randomUUID()}@example.com`, 'PlaywrightPass123');

  await new RecognitionWallPage(page).waitUntilLoaded();
});

test('login_incorrectPassword_displaysAuthenticationError', async ({ page }) => {
  const auth = new AuthPage(page);
  await auth.open();
  await auth.signIn(demoEmail, 'IncorrectPassword123');

  await expect(page.getByTestId('auth-error')).toContainText('Invalid email or password.');
});

test('shoutout_validMessageAndRecipient_appearsOnRecognitionWall', async ({ page }) => {
  const auth = new AuthPage(page);
  await auth.open();
  await auth.signIn(demoEmail, demoPassword);

  const wall = new RecognitionWallPage(page);
  await wall.waitUntilLoaded();
  const message = `Playwright recognition ${randomUUID()}`;
  await wall.createShoutout(message);
  await wall.expectShoutoutVisible(message);
});
