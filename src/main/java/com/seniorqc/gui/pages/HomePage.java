package com.seniorqc.gui.pages;

import com.seniorqc.gui.config.Config;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final By FILE_UPLOAD_LINK = By.cssSelector("a[href='/upload']");
    private static final By DYNAMIC_LOADING_LINK = By.cssSelector("a[href='/dynamic_loading']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Open the home page")
    public HomePage open() {
        driver.get(Config.baseUrl());
        waitVisible(FILE_UPLOAD_LINK);
        return this;
    }

    @Step("Open 'File Upload'")
    public FileUploadPage openFileUpload() {
        click(FILE_UPLOAD_LINK);
        return new FileUploadPage(driver);
    }

    @Step("Open 'Dynamic Loading'")
    public DynamicLoadingPage openDynamicLoading() {
        click(DYNAMIC_LOADING_LINK);
        return new DynamicLoadingPage(driver);
    }
}
