package com.yesmadam.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.yesmadam.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;

/**
 * ReportManager — Singleton ExtentReports manager.
 * Each thread gets its own ExtentTest via ThreadLocal, making it safe for
 * parallel runs.
 */
public class ReportManager {

    private static final Logger log = LogManager.getLogger(ReportManager.class);

    private static volatile ExtentReports extentReports;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ReportManager() {
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /** Call once at @BeforeSuite. */
    public static synchronized void initReport() {
        if (extentReports == null) {
            String reportPath = ConfigManager.getInstance().getReportPath();

            // Ensure parent directories exist
            new File(reportPath).getParentFile().mkdirs();

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle("YesMadam Automation Report");
            sparkReporter.config().setReportName("Mobile Functional Test Suite");
            sparkReporter.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            extentReports.setSystemInfo("App", "YesMadam");
            extentReports.setSystemInfo("Platform", "Android");
            extentReports.setSystemInfo("Framework", "Appium + TestNG + POM");

            log.info("ExtentReports initialised → {}", reportPath);
        }
    }

    /** Call once at @AfterSuite. */
    public static synchronized void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            log.info("ExtentReports flushed.");
        }
    }

    // ── Per-test ─────────────────────────────────────────────────────────────

    /** Creates a new ExtentTest for the current thread. Call at @BeforeMethod. */
    public static void createTest(String testName, String description) {
        ExtentTest test = extentReports.createTest(testName, description);
        extentTest.set(test);
    }

    /** Returns the ExtentTest for the current thread. */
    public static ExtentTest getTest() {
        return extentTest.get();
    }

    /** Removes the ExtentTest from ThreadLocal. Call at @AfterMethod. */
    public static void removeTest() {
        extentTest.remove();
    }

    // ── Logging helpers ───────────────────────────────────────────────────────

    public static void logPass(String message) {
        getTest().log(Status.PASS, message);
        log.info("[PASS] {}", message);
    }

    public static void logFail(String message) {
        getTest().log(Status.FAIL, message);
        log.error("[FAIL] {}", message);
    }

    public static void logFail(String message, String base64Screenshot) {
        getTest().fail(message,
                com.aventstack.extentreports.MediaEntityBuilder
                        .createScreenCaptureFromBase64String(base64Screenshot).build());
        log.error("[FAIL] {}", message);
    }

    public static void logInfo(String message) {
        getTest().log(Status.INFO, message);
        log.info("[INFO] {}", message);
    }

    public static void logSkip(String message) {
        getTest().log(Status.SKIP, message);
        log.warn("[SKIP] {}", message);
    }
}
