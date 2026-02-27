package com.yesmadam.pages.offers;

import com.yesmadam.pages.BasePage;
import io.appium.java_client.AppiumDriver;

/**
 * OffersPage — Page Object for the YesMadam Offers screen.
 *
 * Locator Strategy:
 * AppiumBy.accessibilityId("value") — works on Android (@content-desc) and iOS
 * (accessibilityId)
 * Confirm exact values using Appium Inspector on each platform.
 */
public class OffersPage extends BasePage {

    // ── Locators (cross-platform) ─────────────────────────────────────────────
    // TODO: Confirm exact accessibility ID via Appium Inspector on both Android and
    // iOS, then add:
    // private static final By OFFERS_HEADER =
    // AppiumBy.accessibilityId("<exact-value>");

    // ── Constructor ───────────────────────────────────────────────────────────

    public OffersPage(AppiumDriver driver) {
        super(driver);
    }

    // ── Page Actions ──────────────────────────────────────────────────────────

    /**
     * Verifies the Offers screen has loaded.
     * Uncomment waitForVisibility once the locator is confirmed via Appium
     * Inspector.
     */
    public OffersPage verifyPageLoaded() {
        logStep("Verifying Offers page is loaded");
        // waitForVisibility(OFFERS_HEADER); // Enable once locator confirmed
        return this;
    }
}
