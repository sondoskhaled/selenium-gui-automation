package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Example 2: the result element is NOT in the DOM until loading completes,
 * so it is located by a fresh visibility wait rather than a cached element.
 */
public class DynamicLoadingExample2Page extends BasePage {

    private static final String PATH = "/dynamic_loading/2";
    private static final By START_BUTTON = By.cssSelector("#start button");
    private static final By LOADING_INDICATOR = By.id("loading");
    private static final By FINISH_TEXT = By.cssSelector("#finish h4");

    public DynamicLoadingExample2Page(WebDriver driver) {
        super(driver);
        waitVisible(START_BUTTON);
    }

    @Step("Verify Example 2 is open")
    public DynamicLoadingExample2Page verifyPageOpened() {
        verifyUrlEndsWith(PATH);
        return this;
    }

    @Step("Click Start")
    public DynamicLoadingExample2Page clickStart() {
        click(START_BUTTON);
        return this;
    }

    @Step("Wait for loading to finish")
    public DynamicLoadingExample2Page waitForLoadingToFinish() {
        waitInvisible(LOADING_INDICATOR);
        waitVisible(FINISH_TEXT);
        return this;
    }

    @Step("Verify the displayed text is exactly '{expectedText}'")
    public DynamicLoadingExample2Page verifyFinishText(String expectedText) {
        verifyText(FINISH_TEXT, expectedText, "Dynamic loading result text");
        return this;
    }
}
