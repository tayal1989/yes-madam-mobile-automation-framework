package com.yesmadam.listeners;

import com.yesmadam.utils.ReportManager;
import com.yesmadam.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestListener — ITestListener implementation registered in testng.xml.
 * Automatically captures screenshots on test failure and embeds them
 * into the Extent HTML report as Base64 images.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        log.info("▶ Test started: {}", result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✔ Test passed: {}", result.getName());
        ReportManager.logPass("Test completed successfully.");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getName();
        String errorMessage = result.getThrowable() != null
                ? result.getThrowable().getMessage()
                : "Unknown failure";

        log.error("✘ Test FAILED: {} — {}", testName, errorMessage);

        // Capture screenshot and embed into Extent report
        String base64Screenshot = ScreenshotUtils.takeBase64Screenshot();
        if (!base64Screenshot.isEmpty()) {
            ReportManager.logFail("Test FAILED: " + errorMessage, base64Screenshot);
        } else {
            ReportManager.logFail("Test FAILED: " + errorMessage);
        }

        // Also save to disk for CI archiving
        ScreenshotUtils.saveScreenshot(testName);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⚡ Test skipped: {}", result.getName());
        ReportManager.logSkip("Test was skipped.");
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        log.warn("⚠ Test failed within success percentage: {}", result.getName());
    }

    @Override
    public void onStart(ITestContext context) {
        log.info("====== Test Suite: [{}] started ======", context.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        log.info("====== Test Suite: [{}] finished — Passed: {}, Failed: {}, Skipped: {} ======",
                context.getName(),
                context.getPassedTests().size(),
                context.getFailedTests().size(),
                context.getSkippedTests().size());
    }
}
