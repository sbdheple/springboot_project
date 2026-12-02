package com.bragboard.automation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bragboard.automation.pages.AuthPage;
import com.bragboard.automation.pages.WallPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

class BragBoardUiTest {
    private WebDriver driver;

    @BeforeEach
    void startBrowser() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("selenium.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        String browserBinary = System.getProperty("selenium.browser.binary");
        if (browserBinary != null && !browserBinary.isBlank()) {
            options.setBinary(browserBinary);
        }
        options.addArguments("--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,1080");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }

    @AfterEach
    void saveScreenshotAndClose(TestInfo testInfo) throws Exception {
        if (driver == null) {
            return;
        }
        try {
            Path screenshotDirectory = Path.of("../screenshots/selenium");
            Files.createDirectories(screenshotDirectory);
            String testName = testInfo.getTestMethod().map(method -> method.getName()).orElse("unknown-test");
            Path screenshot = screenshotDirectory.resolve(testName + "-" + UUID.randomUUID() + ".png");
            Files.write(screenshot, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
        } finally {
            driver.quit();
        }
    }

    @Test
    void registration_validDetails_opensRecognitionWall() {
        AuthPage authPage = new AuthPage(driver);
        authPage.open();
        authPage.openSignUp();
        authPage.signUp("Selenium Tester", "selenium-" + UUID.randomUUID() + "@example.com", "SeleniumPass123");

        WallPage wallPage = new WallPage(driver);
        wallPage.waitUntilLoaded();
        assertTrue(driver.getCurrentUrl().startsWith(
                System.getenv().getOrDefault("BRAGBOARD_FRONTEND_URL", "http://localhost:5173")));
    }

    @Test
    void login_incorrectPassword_displaysAuthenticationError() {
        AuthPage authPage = new AuthPage(driver);
        authPage.open();
        authPage.signIn("maya.chen@bragboard.co", "IncorrectPassword123");

        assertTrue(authPage.errorMessage().contains("Invalid email or password."));
    }

    @Test
    void shoutout_validMessageAndRecipient_appearsOnRecognitionWall() {
        AuthPage authPage = new AuthPage(driver);
        authPage.open();
        authPage.signIn("maya.chen@bragboard.co", "BragBoard123!");
        WallPage wallPage = new WallPage(driver);
        wallPage.waitUntilLoaded();

        String message = "Selenium recognition " + UUID.randomUUID();
        wallPage.createShoutout(message);

        assertTrue(wallPage.containsShoutout(message));
    }
}
