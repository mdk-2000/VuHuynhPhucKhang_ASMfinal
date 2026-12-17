package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

abstract class SeleniumTestSupport {
    @RegisterExtension
    static final SeleniumExtentReport extentReport = new SeleniumExtentReport();

    protected final String baseUrl = System.getProperty("clinic.baseUrl", "http://localhost:8080")
            .replaceAll("/+$", "");
    protected ChromeDriver driver;
    private Path screenshotFile;

    @RegisterExtension
    final AfterTestExecutionCallback captureFailure = context -> {
        if (driver != null && context.getExecutionException().isPresent()) {
            try {
                screenshot(context.getRequiredTestMethod().getName() + "-failure");
            } catch (RuntimeException | IOException screenshotError) {
                context.getExecutionException().orElseThrow().addSuppressed(screenshotError);
            }
        }
    };

    @BeforeEach
    void openChrome() {
        ChromeOptions options = new ChromeOptions();
        String ci = System.getenv().getOrDefault("CI", "false");
        if (Boolean.parseBoolean(System.getProperty("headless", ci))) {
            options.addArguments("--headless=new");
        }
        if (Boolean.parseBoolean(ci)) {
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");
        }
        options.addArguments("--window-size=1440,1000");
        driver = new ChromeDriver(options);
    }

    @AfterEach
    void closeChrome() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected ServicesPage loginAsAdmin() {
        new LoginPage(driver, baseUrl).visit().login("admin", "Admin123");
        ServicesPage services = new ServicesPage(driver, baseUrl);
        services.welcome();
        return services;
    }

    protected String dataSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    protected void screenshot(String name) throws IOException {
        Path directory = Path.of("target", "screenshots");
        Files.createDirectories(directory);
        screenshotFile = Files.write(directory.resolve(name + ".png"), driver.getScreenshotAs(OutputType.BYTES));
    }

    Path screenshotFile() {
        return screenshotFile;
    }
}
