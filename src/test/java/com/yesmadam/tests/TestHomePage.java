package com.yesmadam.tests;

import com.yesmadam.base.BaseTest;
import com.yesmadam.driver.DriverManager;
import com.yesmadam.pages.home.HomePage;
import com.yesmadam.utils.ReportManager;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TestHomePage — Functional tests for the YesMadam Home screen.
 *
 * Design principles:
 * - No raw driver calls — all interactions go through Page Objects
 * - No hard-coded locators — all in their respective Page classes
 * - No Thread.sleep() — all waits handled by BasePage
 * - Each test is independent and self-explanatory
 */
public class TestHomePage extends BaseTest {

    @Test(description = "Verify Home screen loads and Elite/Buy button is visible")
    public void verifyHomeScreenLoads() {
        HomePage homePage = new HomePage(DriverManager.getDriver());

        homePage.verifyPageLoaded();
        boolean isEliteButtonVisible = homePage.isEliteButtonDisplayed();

        Assert.assertTrue(isEliteButtonVisible,
                "Elite/Buy button should be visible on the Home screen");
        ReportManager.logPass("Elite/Buy button is visible on Home screen ✔");
    }

    @Test(description = "Verify tapping Offers icon navigates to Offers screen")
    public void verifyOffersNavigation() {
        HomePage homePage = new HomePage(DriverManager.getDriver());

        homePage.verifyPageLoaded();
        ReportManager.logInfo("Home screen loaded successfully");

        homePage.clickOffersIcon()
                .verifyPageLoaded();
        ReportManager.logPass("Offers icon tapped — navigated to Offers screen ✔");
    }
}
