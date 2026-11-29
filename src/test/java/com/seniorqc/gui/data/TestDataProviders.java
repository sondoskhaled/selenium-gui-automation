package com.seniorqc.gui.data;

import com.seniorqc.gui.utils.TestDataReader;
import org.testng.annotations.DataProvider;

import java.util.Iterator;

/**
 * TestNG data providers backed by src/test/resources/testdata/test-data.json.
 */
public final class TestDataProviders {

    private static final String DATA_FILE = "testdata/test-data.json";

    public record UploadData(String fileName) {
        @Override
        public String toString() {
            return fileName;
        }
    }

    public record DynamicLoadingData(String expectedText) {
        @Override
        public String toString() {
            return expectedText;
        }
    }

    @DataProvider(name = "uploadFiles")
    public static Iterator<Object[]> uploadFiles() {
        return TestDataReader.readList(DATA_FILE, "fileUpload", UploadData.class).stream()
                .map(row -> new Object[]{row})
                .iterator();
    }

    @DataProvider(name = "dynamicLoading")
    public static Iterator<Object[]> dynamicLoading() {
        return TestDataReader.readList(DATA_FILE, "dynamicLoading", DynamicLoadingData.class).stream()
                .map(row -> new Object[]{row})
                .iterator();
    }
}
