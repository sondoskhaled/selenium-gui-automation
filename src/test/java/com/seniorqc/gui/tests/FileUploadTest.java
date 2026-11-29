package com.seniorqc.gui.tests;

import com.seniorqc.gui.base.BaseTest;
import com.seniorqc.gui.data.TestDataProviders;
import com.seniorqc.gui.data.TestDataProviders.UploadData;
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
            dataProvider = "uploadFiles", dataProviderClass = TestDataProviders.class,
            description = "Upload a small image and verify the upload succeeds")
    @Story("Scenario A - upload a small image")
    @Severity(SeverityLevel.CRITICAL)
    public void uploadSmallImage(UploadData data) {
        new HomePage(driver())
                .open()
                .openFileUpload()
                .verifyPageOpened()
                .chooseFile(TestDataReader.resourcePath("testdata/files/" + data.fileName()))
                .submit()
                .verifyUploadSucceeded(data.fileName());
    }
}
