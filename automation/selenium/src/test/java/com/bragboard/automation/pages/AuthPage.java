package com.bragboard.automation.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AuthPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public AuthPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public void open() {
        String baseUrl = System.getenv().getOrDefault("BRAGBOARD_FRONTEND_URL", "http://localhost:5173");
        driver.get(baseUrl);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='auth-form']")));
    }

    public void signIn(String email, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='auth-email']")))
                .sendKeys(email);
        driver.findElement(By.cssSelector("[data-testid='auth-password']")).sendKeys(password);
        driver.findElement(By.cssSelector("[data-testid='auth-submit']")).click();
    }

    public void openSignUp() {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='auth-mode-toggle']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='signup-name']")));
    }

    public void signUp(String name, String email, String password) {
        driver.findElement(By.cssSelector("[data-testid='signup-name']")).sendKeys(name);
        driver.findElement(By.cssSelector("[data-testid='auth-email']")).sendKeys(email);
        driver.findElement(By.cssSelector("[data-testid='auth-password']")).sendKeys(password);
        driver.findElement(By.cssSelector("[data-testid='auth-submit']")).click();
    }

    public String errorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='auth-error']"))).getText();
    }
}
