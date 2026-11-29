package com.seniorqc.gui.data;

import com.seniorqc.gui.utils.TestDataReader;
import org.testng.annotations.DataProvider;

import java.util.List;

public final class TestDataProviders {

    private static final String FILE_UPLOAD_DATA = "testdata/file-upload.json";
    private static final String DYNAMIC_LOADING_DATA = "testdata/dynamic-loading.json";

    public enum ImageCategory { SMALL, LARGE }

    public record UploadImage(String fileName, ImageCategory category, String expectedExtension, String description) {
        @Override
        public String toString() {
            return fileName;
        }
    }

    public record EmptyUploadExpectation(String expectedHeading, String expectedMessage) {
        @Override
        public String toString() {
            return expectedMessage;
        }
    }

    public record WelcomeMessage(String expectedText) {
        @Override
        public String toString() {
            return expectedText;
        }
    }

    @DataProvider(name = "smallImages")
    public static Object[][] smallImages() {
        return imagesOf(ImageCategory.SMALL);
    }

    @DataProvider(name = "largeImages")
    public static Object[][] largeImages() {
        return imagesOf(ImageCategory.LARGE);
    }

    @DataProvider(name = "emptyUpload")
    public static Object[][] emptyUpload() {
        return asRows(TestDataReader.readList(FILE_UPLOAD_DATA, "emptyUpload", EmptyUploadExpectation.class));
    }

    @DataProvider(name = "welcomeMessages")
    public static Object[][] welcomeMessages() {
        return asRows(TestDataReader.readList(DYNAMIC_LOADING_DATA, "welcomeMessages", WelcomeMessage.class));
    }

    private static Object[][] imagesOf(ImageCategory category) {
        List<UploadImage> images = TestDataReader.readList(FILE_UPLOAD_DATA, "images", UploadImage.class).stream()
                .filter(image -> image.category() == category)
                .toList();
        if (images.isEmpty()) {
            throw new IllegalStateException("No '" + category + "' images defined in " + FILE_UPLOAD_DATA);
        }
        return asRows(images);
    }

    private static Object[][] asRows(List<?> rows) {
        return rows.stream().map(row -> new Object[]{row}).toArray(Object[][]::new);
    }
}
