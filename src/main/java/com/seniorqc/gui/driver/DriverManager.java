package com.seniorqc.gui.driver;

import com.seniorqc.gui.config.Config;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Owns the WebDriver lifecycle per thread, so tests can later run in parallel safely.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver start() {
        BrowserType browser = Config.browser();
        boolean headless = Config.headless();
        LOG.info("Starting {} (headless={}, ci={})", browser.id(), headless, Config.isCi());

        WebDriver driver = DriverFactory.create(browser, headless);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Config.pageLoadTimeout());
        if (!headless) {
            driver.manage().window().maximize();
        }
        DRIVER.set(driver);
        return driver;
    }

    /** The current thread's driver, or {@code null} when none is running. */
    public static WebDriver current() {
        return DRIVER.get();
    }

    public static void quit() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
                LOG.info("Browser closed");
            } finally {
                DRIVER.remove();
            }
        }
    }
}
