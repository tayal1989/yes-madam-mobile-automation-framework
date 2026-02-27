package com.yesmadam.pages.home;

import com.yesmadam.pages.BasePage;
import com.yesmadam.pages.offers.OffersPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/**
 * HomePage — Page Object for the YesMadam app home screen.
 *
 * Locator Strategy (cross-platform):
 * ─────────────────────────────────────────────────────────────
 * AppiumBy.accessibilityId("value")
 * → Android: matches @content-desc="value"
 * → iOS: matches accessibilityIdentifier="value"
 *
 * This single locator works on both platforms with no code change.
 * Only config.properties needs to be updated to switch platforms.
 * ─────────────────────────────────────────────────────────────
 */
public class HomePage extends BasePage {

    // ── Locators (cross-platform via AppiumBy.accessibilityId) ───────────────

    /**
     * Elite/Buy button — present on the YesMadam home screen.
     * Uses a partial-text XPath because content-desc contains dynamic text after
     * 'Buy'.
     * If the value ever becomes static (e.g. "Buy Elite"), switch to:
     * AppiumBy.accessibilityId("Buy Elite")
     */
    private static final By ELITE_BUY_BUTTON = By.xpath("//*[contains(@content-desc,'Buy') or contains(@name,'Buy')]");

    /**
     * Offers bottom navigation icon.
     * AppiumBy.accessibilityId("Offers"):
     * → Android → @content-desc="Offers"
     * → iOS → accessibilityIdentifier="Offers"
     */
    private static final By OFFERS_ICON = AppiumBy.accessibilityId("Offers");

    // ── Constructor ───────────────────────────────────────────────────────────

    public HomePage(AppiumDriver driver) {
        super(driver);
    }

    // ── Page Actions ──────────────────────────────────────────────────────────

    /**
     * Waits for the Elite/Buy button — confirms home screen has fully loaded.
     */
    public HomePage verifyPageLoaded() {
        logStep("Verifying Home page is loaded");
        waitForVisibility(ELITE_BUY_BUTTON);
        return this;
    }

    /**
     * Checks whether the Elite/Buy button is visible on screen.
     */
    public boolean isEliteButtonDisplayed() {
        boolean displayed = isDisplayed(ELITE_BUY_BUTTON);
        logStep("Elite/Buy button displayed: " + displayed);
        return displayed;
    }

    /**
     * Taps the Offers icon in the bottom navigation bar.
     * Works on Android (@content-desc) and iOS (accessibilityIdentifier).
     *
     * @return OffersPage — next screen
     */
    public OffersPage clickOffersIcon() {
        logStep("Clicking Offers icon (cross-platform accessibilityId)");
        click(OFFERS_ICON);
        return new OffersPage(driver);
    }
}
