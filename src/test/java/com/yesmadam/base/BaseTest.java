package com.yesmadam.base;

import com.yesmadam.driver.DriverManager;
import com.yesmadam.utils.ReportManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.lang.reflect.Method;

/**
 * BaseTest — Parent for all TestNG test classes.
 * Manages the test lifecycle: Extent report init, driver startup/teardown,
 * and report flushing. No raw driver code should ever appear in test classes.
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    @BeforeSuite(alwaysRun = true)
    public void suiteSetup() {
        log.info("=== Suite Starting ===");
        ReportManager.initReport();
    }

    @AfterSuite(alwaysRun = true)
    public void suiteTeardown() {
        ReportManager.flushReport();
        log.info("=== Suite Finished ===");
    }

    @BeforeMethod(alwaysRun = true)
    public void testSetup(Method method) {
        String testName = method.getName();
        String description = method.isAnnotationPresent(org.testng.annotations.Test.class)
                ? method.getAnnotation(org.testng.annotations.Test.class).description()
                : "";

        log.info("--- Starting test: {} ---", testName);
        ReportManager.createTest(testName, description);
        DriverManager.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void testTeardown(ITestResult result) {
        String testName = result.getName();
        switch (result.getStatus()) {
            case ITestResult.SUCCESS -> {
                ReportManager.logPass("Test passed: " + testName);
                log.info("--- Test PASSED: {} ---", testName);
            }
            case ITestResult.FAILURE -> {
                ReportManager.logFail("Test FAILED: " + testName);
                log.error("--- Test FAILED: {} ---", testName);
            }
            case ITestResult.SKIP -> {
                ReportManager.logSkip("Test skipped: " + testName);
                log.warn("--- Test SKIPPED: {} ---", testName);
            }
        }
        DriverManager.quitDriver();
        ReportManager.removeTest();
    }
}
