package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

public class UploadResultPage extends BasePage {

    private static final String SUCCESS_HEADING = "File Uploaded!";
    private static final By HEADING = By.xpath("//div[@id='content']//h3");
    private static final By UPLOADED_FILES = By.id("uploaded-files");


    public UploadResultPage(WebDriver driver) {
        super(driver);
        waitVisible(UPLOADED_FILES);
    }

    @Step("Verify the upload succeeded")
    public UploadResultPage verifyUploadSucceeded() {
        verifyText(HEADING, SUCCESS_HEADING, "Upload result heading");
        return this;
    }

    @Step("Verify the uploaded file name is exactly '{expectedFileName}'")
    public UploadResultPage verifyUploadedFileName(String expectedFileName) {
        verifyText(UPLOADED_FILES, expectedFileName, "Uploaded file name");
        return this;
    }

    @Step("Verify the uploaded file extension is '{expectedExtension}'")
    public UploadResultPage verifyUploadedFileExtension(String expectedExtension) {
        String fileName = textOf(UPLOADED_FILES);
        String actualExtension = fileName.substring(fileName.lastIndexOf('.') + 1);
        log.info("Verify uploaded file extension: expected='{}', actual='{}'", expectedExtension, actualExtension);
        Assert.assertEquals(actualExtension, expectedExtension,
                "Uploaded file extension mismatch for '" + fileName + "' (page " + driver.getCurrentUrl() + ")");
        return this;
    }
}
