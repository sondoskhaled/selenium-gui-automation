package com.seniorqc.gui.base;

import com.seniorqc.gui.config.Config;
import com.seniorqc.gui.driver.BrowserType;
import com.seniorqc.gui.driver.DriverManager;
import com.seniorqc.gui.listeners.FailureEvidenceListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Browser lifecycle for every test: a fresh browser per test method, always closed afterwards.
 * The failure-evidence listener is registered here (not in suite XML) so it also applies to -Dtest runs.
 */
@Listeners(FailureEvidenceListener.class)
public abstract class BaseTest {

    /** Fails fast on an unsupported browser value before any test starts. */
    @BeforeSuite(alwaysRun = true)
    public void validateEnvironment() {
        writeAllureEnvironment(Config.browser());
    }

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverManager.start();
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        DriverManager.quit();
    }

    protected WebDriver driver() {
        return DriverManager.current();
    }

    private static void writeAllureEnvironment(BrowserType browser) {
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        String content = String.join(System.lineSeparator(),
                "Browser=" + browser.id(),
                "Headless=" + Config.headless(),
                "Base.URL=" + Config.baseUrl(),
                "CI=" + Config.isCi(),
                "OS=" + System.getProperty("os.name") + " " + System.getProperty("os.arch"),
                "Java=" + System.getProperty("java.version"));
        try {
            Files.createDirectories(results);
            Files.writeString(results.resolve("environment.properties"), content);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write Allure environment file", e);
        }
    }
}
