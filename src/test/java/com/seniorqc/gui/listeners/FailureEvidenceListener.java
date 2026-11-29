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
import java.util.Arrays;
import java.util.stream.Collectors;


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
        String name = screenshotName(result);
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Failure screenshot - " + name, "image/png", new ByteArrayInputStream(png), "png");
            Path file = Path.of("target", "screenshots", Config.browser().id(), name + ".png");
            Files.createDirectories(file.getParent());
            Files.write(file, png);
            LOG.error("Test '{}' failed: {}. Screenshot saved to {}", result.getName(),
                    result.getThrowable(), file.toAbsolutePath());
        } catch (Exception e) {
            LOG.warn("Could not capture failure screenshot for {}", result.getName(), e);
        }
        try {
            Allure.addAttachment("Page source", "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)), "html");
        } catch (Exception e) {
            LOG.warn("Could not capture page source for {}", result.getName(), e);
        }
    }

    private static String screenshotName(ITestResult result) {
        String data = Arrays.stream(result.getParameters()).map(String::valueOf).collect(Collectors.joining("_"));
        String name = result.getTestClass().getRealClass().getSimpleName() + "_" + result.getName()
                + (data.isEmpty() ? "" : "_" + data);
        name = name.replaceAll("[^A-Za-z0-9._-]+", "-");
        if (name.length() > 120) {
            name = name.substring(0, 120);
        }
        return name + "_" + LocalDateTime.now().format(STAMP);
    }
}
