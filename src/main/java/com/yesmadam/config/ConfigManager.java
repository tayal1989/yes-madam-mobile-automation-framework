package com.yesmadam.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigManager — Singleton, thread-safe config loader.
 * Reads all properties from config.properties on the classpath.
 * Supports both Android and iOS platform configs.
 *
 * Usage: ConfigManager.getInstance().getPlatform()
 */
public class ConfigManager {

    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static final String CONFIG_FILE = "config.properties";

    private static volatile ConfigManager instance;
    private final Properties properties;

    private ConfigManager() {
        properties = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is == null) {
                throw new RuntimeException("config.properties not found on classpath!");
            }
            properties.load(is);
            log.info("Configuration loaded from '{}' [Platform: {}]", CONFIG_FILE, getPlatform());
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties", e);
        }
    }

    /** Double-checked locking singleton — safe for parallel tests. */
    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    /** Generic getter — throws clearly if a required key is missing. */
    public String get(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Missing required config key: '" + key + "'");
        }
        return value.trim();
    }

    public String getOrDefault(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue).trim();
    }

    public int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public boolean isAndroid() {
        return getPlatform().equalsIgnoreCase("Android");
    }

    public boolean isIOS() {
        return getPlatform().equalsIgnoreCase("iOS");
    }

    // ── Common getters ────────────────────────────────────────────────────────

    public String getPlatform() {
        return get("platform.name");
    }

    public String getAppiumServerUrl() {
        return get("appium.server.url");
    }

    public boolean getNoReset() {
        return Boolean.parseBoolean(get("no.reset"));
    }

    public int getExplicitWait() {
        return getInt("explicit.wait.timeout");
    }

    public int getImplicitWait() {
        return getInt("implicit.wait.timeout");
    }

    public String getReportPath() {
        return get("report.path");
    }

    public String getScreenshotPath() {
        return get("screenshot.path");
    }

    // ── Android-specific getters ──────────────────────────────────────────────

    public String getAndroidDeviceName() {
        return get("android.device.name");
    }

    public String getAndroidDeviceUdid() {
        return get("android.device.udid");
    }

    public String getAndroidVersion() {
        return get("android.platform.version");
    }

    public String getAndroidAutomation() {
        return get("android.automation.name");
    }

    public String getAndroidAppPackage() {
        return get("android.app.package");
    }

    public String getAndroidAppActivity() {
        return get("android.app.activity");
    }

    // ── iOS-specific getters ──────────────────────────────────────────────────

    public String getIosDeviceName() {
        return get("ios.device.name");
    }

    public String getIosDeviceUdid() {
        return get("ios.device.udid");
    }

    public String getIosPlatformVersion() {
        return get("ios.platform.version");
    }

    public String getIosAutomation() {
        return get("ios.automation.name");
    }

    public String getIosBundleId() {
        return get("ios.bundle.id");
    }
}
