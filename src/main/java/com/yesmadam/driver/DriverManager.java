package com.yesmadam.driver;

import com.yesmadam.config.ConfigManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * DriverManager — Cross-platform Appium driver factory using ThreadLocal.
 *
 * - Reads platform from config.properties (platform.name = Android | iOS)
 * - Creates the appropriate driver: AndroidDriver or IOSDriver
 * - Stores driver in ThreadLocal → one driver per thread (parallel-safe)
 * - Exposes as AppiumDriver (common parent) so all page objects stay
 * platform-agnostic
 */
public class DriverManager {

    private static final Logger log = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<AppiumDriver> driverThread = new ThreadLocal<>();

    private DriverManager() {
    }

    /** Returns the AppiumDriver for the current thread. */
    public static AppiumDriver getDriver() {
        AppiumDriver driver = driverThread.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Driver not initialised for thread: " + Thread.currentThread().getName());
        }
        return driver;
    }

    /**
     * Initialises the correct driver for the current platform.
     * Platform is read from config: platform.name = Android | iOS
     */
    public static void initDriver() {
        ConfigManager config = ConfigManager.getInstance();
        log.info("Initialising [{}] driver for thread: {}", config.getPlatform(), Thread.currentThread().getName());

        try {
            URL serverUrl = new URL(config.getAppiumServerUrl());
            AppiumDriver driver;

            if (config.isAndroid()) {
                driver = createAndroidDriver(serverUrl, config);
                log.info("AndroidDriver started — device: {} ({})",
                        config.getAndroidDeviceName(), config.getAndroidDeviceUdid());
            } else if (config.isIOS()) {
                driver = createIOSDriver(serverUrl, config);
                log.info("IOSDriver started — device: {} ({})",
                        config.getIosDeviceName(), config.getIosDeviceUdid());
            } else {
                throw new RuntimeException("Unsupported platform: '" + config.getPlatform()
                        + "'. Set platform.name to 'Android' or 'iOS' in config.properties");
            }

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
            driverThread.set(driver);

        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + config.getAppiumServerUrl(), e);
        }
    }

    /** Quits the driver and removes it from ThreadLocal. */
    public static void quitDriver() {
        AppiumDriver driver = driverThread.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("Driver quit for thread: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                log.warn("Exception while quitting driver: {}", e.getMessage());
            } finally {
                driverThread.remove();
            }
        }
    }

    // ── Private driver factories ──────────────────────────────────────────────

    private static AndroidDriver createAndroidDriver(URL serverUrl, ConfigManager config) {
        UiAutomator2Options options = new UiAutomator2Options()
                .setAutomationName(config.getAndroidAutomation())
                .setPlatformName(config.getPlatform())
                .setPlatformVersion(config.getAndroidVersion())
                .setDeviceName(config.getAndroidDeviceName())
                .setUdid(config.getAndroidDeviceUdid())
                .setAppPackage(config.getAndroidAppPackage())
                .setAppActivity(config.getAndroidAppActivity())
                .setNoReset(config.getNoReset());
        return new AndroidDriver(serverUrl, options);
    }

    private static IOSDriver createIOSDriver(URL serverUrl, ConfigManager config) {
        XCUITestOptions options = new XCUITestOptions()
                .setAutomationName(config.getIosAutomation())
                .setPlatformName(config.getPlatform())
                .setPlatformVersion(config.getIosPlatformVersion())
                .setDeviceName(config.getIosDeviceName())
                .setUdid(config.getIosDeviceUdid())
                .setBundleId(config.getIosBundleId())
                .setNoReset(config.getNoReset());
        return new IOSDriver(serverUrl, options);
    }
}
