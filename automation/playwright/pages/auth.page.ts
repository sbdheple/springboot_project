import { expect, type Page } from '@playwright/test';

export class AuthPage {
  constructor(private readonly page: Page) {}

  async open() {
    await this.page.goto('/');
    await expect(this.page.getByTestId('auth-form')).toBeVisible();
  }

  async signIn(email: string, password: string) {
    await this.page.getByTestId('auth-email').fill(email);
    await this.page.getByTestId('auth-password').fill(password);
    await this.page.getByTestId('auth-submit').click();
  }

  async openSignUp() {
    await this.page.getByTestId('auth-mode-toggle').click();
    await expect(this.page.getByTestId('signup-name')).toBeVisible();
  }

  async signUp(name: string, email: string, password: string) {
    await this.page.getByTestId('signup-name').fill(name);
    await this.page.getByTestId('auth-email').fill(email);
    await this.page.getByTestId('auth-password').fill(password);
    await this.page.getByTestId('auth-submit').click();
  }
}
