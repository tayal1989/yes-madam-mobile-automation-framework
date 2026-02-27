package com.yesmadam.pages;

import com.yesmadam.config.ConfigManager;
import com.yesmadam.utils.ReportManager;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * BasePage — Parent class for all Page Objects.
 *
 * Uses AppiumDriver (common parent of AndroidDriver and IOSDriver) so all
 * subclasses are platform-agnostic. Platform differences are handled only
 * in DriverManager via driver creation, not in page objects.
 */
public abstract class BasePage {

    private static final Logger log = LogManager.getLogger(BasePage.class);

    protected final AppiumDriver driver;
    protected final WebDriverWait wait;
    protected final FluentWait<AppiumDriver> fluentWait;

    protected BasePage(AppiumDriver driver) {
        this.driver = driver;
        int timeout = ConfigManager.getInstance().getExplicitWait();

        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));

        this.fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(timeout))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class);
    }

    // ── Element interactions ──────────────────────────────────────────────────

    protected WebElement waitForVisibility(By locator) {
        log.debug("Waiting for visibility: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitForClickability(By locator) {
        log.debug("Waiting for clickability: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        log.debug("Clicking: {}", locator);
        waitForClickability(locator).click();
    }

    protected void click(WebElement element) {
        log.debug("Clicking WebElement");
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
    }

    protected String getText(By locator) {
        return waitForVisibility(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitForVisibility(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected void sendKeys(By locator, String text) {
        WebElement el = waitForVisibility(locator);
        el.clear();
        el.sendKeys(text);
    }

    /** Pauses execution for unavoidable race conditions (use sparingly). */
    protected void sleepSeconds(int seconds) {
        try {
            Thread.sleep(Duration.ofSeconds(seconds).toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Logs an action both to Log4j2 and the Extent report. */
    protected void logStep(String message) {
        log.info(message);
        ReportManager.logInfo(message);
    }
}
