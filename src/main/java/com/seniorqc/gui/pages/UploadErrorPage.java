package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UploadErrorPage extends BasePage {

    private static final String PATH = "/upload";
    private static final By HEADING = By.xpath("//div[@id='content']//h3");
    private static final By ERROR_MESSAGE = By.id("upload-error");
    private static final By UPLOADED_FILES = By.id("uploaded-files");

    public UploadErrorPage(WebDriver driver) {
        super(driver);
        waitVisible(ERROR_MESSAGE);
    }

    @Step("Verify the no-file error: '{expectedHeading}' - '{expectedMessage}'")
    public UploadErrorPage verifyNoFileChosenError(String expectedHeading, String expectedMessage) {
        verifyUrlEndsWith(PATH);
        verifyText(HEADING, expectedHeading, "Upload error heading");
        verifyText(ERROR_MESSAGE, expectedMessage, "Upload error message");
        verifyAbsent(UPLOADED_FILES, "Uploaded file list");
        return this;
    }
}
