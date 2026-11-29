package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UploadResultPage extends BasePage {

    private static final String SUCCESS_HEADING = "File Uploaded!";
    private static final By HEADING = By.cssSelector(".example h3");
    private static final By UPLOADED_FILES = By.id("uploaded-files");

    /**
     * The upload form posts back to the same /upload URL, so the old page's heading stays visible for a moment.
     * Waiting for #uploaded-files (present only on the result page) prevents reading the stale page.
     */
    public UploadResultPage(WebDriver driver) {
        super(driver);
        waitVisible(UPLOADED_FILES);
    }

    /** Verifies the success heading and that the server lists exactly the uploaded file name. */
    @Step("Verify '{expectedFileName}' was uploaded successfully")
    public UploadResultPage verifyUploadSucceeded(String expectedFileName) {
        verifyText(HEADING, SUCCESS_HEADING, "Upload result heading");
        verifyText(UPLOADED_FILES, expectedFileName, "Uploaded file name");
        return this;
    }
}
