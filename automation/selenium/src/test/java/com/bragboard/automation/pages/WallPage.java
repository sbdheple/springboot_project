package com.bragboard.automation.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WallPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public WallPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='app-header']")));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='shoutout-feed']")));
    }

    public void createShoutout(String message) {
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='open-shoutout-composer']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-testid='shoutout-message']"))).sendKeys(message);
        WebElement recipient = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid^='recipient-select-']")));
        recipient.click();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-testid='submit-shoutout']"))).click();
    }

    public boolean containsShoutout(String message) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[@data-testid='shoutout-feed']//*[normalize-space()=\"" + message + "\"]"))).isDisplayed();
    }
}
