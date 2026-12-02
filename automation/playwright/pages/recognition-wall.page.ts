import { expect, type Page } from '@playwright/test';

export class RecognitionWallPage {
  constructor(private readonly page: Page) {}

  async waitUntilLoaded() {
    await expect(this.page.getByTestId('app-header')).toBeVisible();
    await expect(this.page.getByTestId('shoutout-feed')).toBeVisible();
  }

  async createShoutout(message: string) {
    await this.page.getByTestId('open-shoutout-composer').click();
    await this.page.getByTestId('shoutout-message').fill(message);
    await this.page.locator('[data-testid^="recipient-select-"]').first().click();
    await this.page.getByTestId('submit-shoutout').click();
    await expect(this.page.getByTestId('shoutout-composer')).toBeHidden();
  }

  async expectShoutoutVisible(message: string) {
    await expect(this.page.getByTestId('shoutout-feed').getByText(message, { exact: true })).toBeVisible();
  }
}
