package com.seniorqc.gui.pages;

import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;

public class FileUploadPage extends BasePage {

    private static final String PATH = "/upload";
    private static final By FILE_INPUT = By.id("file-upload");
    private static final By SUBMIT_BUTTON = By.id("file-submit");

    public FileUploadPage(WebDriver driver) {
        super(driver);
        waitVisible(FILE_INPUT);
    }

    @Step("Verify the File Upload page is open")
    public FileUploadPage verifyPageOpened() {
        verifyUrlEndsWith(PATH);
        return this;
    }

    @Step("Choose file {file}")
    public FileUploadPage chooseFile(Path file) {
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("Upload file does not exist: " + file.toAbsolutePath());
        }
        log.info("Choosing file {}", file.toAbsolutePath());
        waitVisible(FILE_INPUT).sendKeys(file.toAbsolutePath().toString());
        return this;
    }

    @Step("Submit the upload")
    public UploadResultPage submit() {
        click(SUBMIT_BUTTON);
        return new UploadResultPage(driver);
    }

    @Step("Click Upload without choosing a file")
    public UploadErrorPage submitWithoutFile() {
        click(SUBMIT_BUTTON);
        return new UploadErrorPage(driver);
    }
}
