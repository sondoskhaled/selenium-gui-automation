package com.seniorqc.gui.pages;

import com.seniorqc.gui.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

/**
 * Shared explicit-wait based interactions and verifications for all page objects.
 * Implicit waits are disabled (see DriverManager); every interaction waits explicitly.
 */
public abstract class BasePage {

    protected final Logger log = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Config.explicitWait());
    }

    protected WebElement waitVisible(By locator) {
        return wait.withMessage(() -> "Element " + locator + " was not visible on " + driver.getCurrentUrl())
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void waitInvisible(By locator) {
        wait.withMessage(() -> "Element " + locator + " did not disappear on " + driver.getCurrentUrl())
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.withMessage(() -> "Element " + locator + " was not clickable on " + driver.getCurrentUrl())
                .until(ExpectedConditions.elementToBeClickable(locator))
                .click();
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText();
    }

    /** Exact (case-sensitive) text comparison with a descriptive failure message. */
    protected void verifyText(By locator, String expected, String description) {
        String actual = textOf(locator);
        log.info("Verify {}: expected='{}', actual='{}'", description, expected, actual);
        Assert.assertEquals(actual, expected,
                description + " mismatch (locator " + locator + ", page " + driver.getCurrentUrl() + ")");
    }

    protected void verifyUrlEndsWith(String path) {
        String actual = driver.getCurrentUrl();
        Assert.assertTrue(actual != null && actual.endsWith(path),
                "Expected URL ending with '" + path + "' but was '" + actual + "'");
    }
}
