package com.yesmadam.utils;

import com.yesmadam.config.ConfigManager;
import com.yesmadam.driver.DriverManager;
import io.appium.java_client.AppiumDriver;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtils — Captures screenshots for reporting and debugging.
 * Supports both Base64 (for embedding in Extent report) and file-system PNG.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtils() {
    }

    /**
     * Returns a Base64-encoded screenshot string — used to embed screenshots
     * directly into the ExtentReports HTML without external file references.
     */
    public static String takeBase64Screenshot() {
        try {
            AppiumDriver driver = DriverManager.getDriver();
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
        } catch (Exception e) {
            log.error("Failed to capture base64 screenshot: {}", e.getMessage());
            return "";
        }
    }

    /**
     * Saves a PNG screenshot to the configured screenshot directory.
     *
     * @param testName used as part of the filename
     * @return absolute path of the saved file, or empty string on failure
     */
    public static String saveScreenshot(String testName) {
        try {
            AppiumDriver driver = DriverManager.getDriver();
            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

            String screenshotDir = ConfigManager.getInstance().getScreenshotPath();
            String timestamp = LocalDateTime.now().format(TIMESTAMP);
            String fileName = String.format("%s_%s.png",
                    testName.replaceAll("\\s+", "_"), timestamp);

            File destFile = new File(screenshotDir + fileName);
            destFile.getParentFile().mkdirs();
            FileUtils.copyFile(srcFile, destFile);

            log.info("Screenshot saved → {}", destFile.getAbsolutePath());
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            log.error("Failed to save screenshot: {}", e.getMessage());
            return "";
        }
    }
}
