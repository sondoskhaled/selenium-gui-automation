package com.seniorqc.gui.listeners;

import com.seniorqc.gui.config.Config;
import com.seniorqc.gui.driver.DriverManager;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Captures a screenshot and page source when a test method fails.
 * <p>
 * Uses IInvokedMethodListener#afterInvocation because it runs right after the test method and
 * before @AfterMethod closes the browser (ITestListener#onTestFailure runs after @AfterMethod).
 */
public class FailureEvidenceListener implements IInvokedMethodListener {

    private static final Logger LOG = LoggerFactory.getLogger(FailureEvidenceListener.class);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        if (!method.isTestMethod() || result.getStatus() != ITestResult.FAILURE) {
            return;
        }
        WebDriver driver = DriverManager.current();
        if (driver == null) {
            LOG.warn("No browser available to capture failure evidence for {}", result.getName());
            return;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path file = Path.of("target", "screenshots", Config.browser().id(),
                    result.getTestClass().getRealClass().getSimpleName() + "_" + result.getName()
                            + "_" + LocalDateTime.now().format(STAMP) + ".png");
            Files.createDirectories(file.getParent());
            Files.write(file, png);
            LOG.error("Test '{}' failed; screenshot saved to {}", result.getName(), file.toAbsolutePath());

            Allure.addAttachment("Failure screenshot", "image/png", new ByteArrayInputStream(png), "png");
            Allure.addAttachment("Page source", "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)), "html");
        } catch (Exception e) {
            // Evidence capture must never hide the original test failure.
            LOG.warn("Could not capture failure evidence for {}: {}", result.getName(), e.toString());
        }
    }
}
