package com.seniorqc.gui.tests;

import com.seniorqc.gui.base.BaseTest;
import com.seniorqc.gui.data.TestDataProviders;
import com.seniorqc.gui.data.TestDataProviders.EmptyUploadExpectation;
import com.seniorqc.gui.data.TestDataProviders.UploadImage;
import com.seniorqc.gui.pages.HomePage;
import com.seniorqc.gui.utils.TestDataReader;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Feature("File Upload")
public class FileUploadTest extends BaseTest {

    @Test(groups = "upload",
            dataProvider = "smallImages", dataProviderClass = TestDataProviders.class,
            description = "Upload a small image and verify the uploaded file name and extension")
    @Story("Upload a small QA reference image successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void uploadSmallImageSuccessfully(UploadImage image) {
        uploadAndVerify(image);
    }

    @Test(groups = "upload",
            dataProvider = "largeImages", dataProviderClass = TestDataProviders.class,
            description = "Upload a large image and verify the uploaded file name and extension")
    @Story("Upload a large QA reference image successfully")
    @Severity(SeverityLevel.CRITICAL)
    public void uploadLargeImageSuccessfully(UploadImage image) {
        uploadAndVerify(image);
    }

    @Test(groups = "upload",
            dataProvider = "emptyUpload", dataProviderClass = TestDataProviders.class,
            description = "Click Upload without choosing a file and verify the error page")
    @Story("Show an error when uploading without choosing a file")
    @Severity(SeverityLevel.NORMAL)
    public void uploadWithoutChoosingFileShowsError(EmptyUploadExpectation expected) {
        new HomePage(driver())
                .open()
                .openFileUpload()
                .verifyPageOpened()
                .submitWithoutFile()
                .verifyNoFileChosenError(expected.expectedHeading(), expected.expectedMessage());
    }

    private void uploadAndVerify(UploadImage image) {
        new HomePage(driver())
                .open()
                .openFileUpload()
                .verifyPageOpened()
                .chooseFile(TestDataReader.resourcePath("testdata/files/" + image.fileName()))
                .submit()
                .verifyUploadSucceeded()
                .verifyUploadedFileName(image.fileName())
                .verifyUploadedFileExtension(image.expectedExtension());
    }
}
