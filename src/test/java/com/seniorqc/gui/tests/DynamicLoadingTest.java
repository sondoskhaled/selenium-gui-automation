package com.seniorqc.gui.tests;

import com.seniorqc.gui.base.BaseTest;
import com.seniorqc.gui.data.TestDataProviders;
import com.seniorqc.gui.data.TestDataProviders.DynamicLoadingData;
import com.seniorqc.gui.pages.HomePage;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

@Feature("Dynamic Loading")
public class DynamicLoadingTest extends BaseTest {

    @Test(groups = "dynamic-loading",
            dataProvider = "dynamicLoading", dataProviderClass = TestDataProviders.class,
            description = "Example 2: wait for the rendered element and verify its exact text")
    @Story("Scenario B - element rendered after the fact")
    @Severity(SeverityLevel.CRITICAL)
    public void elementRenderedAfterTheFact(DynamicLoadingData data) {
        new HomePage(driver())
                .open()
                .openDynamicLoading()
                .verifyPageOpened()
                .openExample2()
                .verifyPageOpened()
                .clickStart()
                .waitForLoadingToFinish()
                .verifyFinishText(data.expectedText());
    }
}
