package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class DynamicLoadingPage extends BasePage {

    private static final String PATH = "/dynamic_loading";
    private static final By EXAMPLE_2_LINK = By.xpath("//a[@href='/dynamic_loading/2']");

    public DynamicLoadingPage(WebDriver driver) {
        super(driver);
        waitVisible(EXAMPLE_2_LINK);
    }

    @Step("Verify the Dynamic Loading page is open")
    public DynamicLoadingPage verifyPageOpened() {
        verifyUrlEndsWith(PATH);
        return this;
    }

    @Step("Select 'Example 2: Element rendered after the fact'")
    public DynamicLoadingExample2Page openExample2() {
        click(EXAMPLE_2_LINK);
        return new DynamicLoadingExample2Page(driver);
    }
}
