package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.nio.file.Path;

final class SeleniumExtentReport implements TestWatcher {
    private static final Path REPORT_DIRECTORY = Path.of("target", "extent-reports");
    private final ExtentReports report = new ExtentReports();

    SeleniumExtentReport() {
        ExtentSparkReporter html = new ExtentSparkReporter(
                REPORT_DIRECTORY.resolve("selenium-report.html").toString());
        html.config().setReportName("Clinic Schedule Mini - Selenium");
        report.attachReporter(html);
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        record(context, Status.PASS, null);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable failure) {
        record(context, Status.FAIL, failure);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        record(context, Status.SKIP, cause);
    }

    private void record(ExtensionContext context, Status status, Throwable cause) {
        ExtentTest test = report.createTest(context.getDisplayName());
        if (cause == null) {
            test.log(status, "Test completed");
        } else {
            test.log(status, cause);
        }

        SeleniumTestSupport instance = (SeleniumTestSupport) context.getRequiredTestInstance();
        Path image = instance.screenshotFile();
        if (image != null) {
            String relativeImage = REPORT_DIRECTORY.relativize(image).toString().replace('\\', '/');
            test.addScreenCaptureFromPath(relativeImage);
        }
        report.flush();
    }
}
