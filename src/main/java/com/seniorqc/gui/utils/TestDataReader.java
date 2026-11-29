package com.seniorqc.gui.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads JSON test data and resolves test resource files from the classpath.
 */
public final class TestDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private TestDataReader() {
    }

    /** Maps the JSON array stored under {@code section} in {@code resource} to a list of {@code type}. */
    public static <T> List<T> readList(String resource, String section, Class<T> type) {
        JsonNode node = readTree(resource).get(section);
        if (node == null || !node.isArray() || node.isEmpty()) {
            throw new IllegalStateException("Section '" + section + "' in " + resource + " must be a non-empty array.");
        }
        List<T> rows = new ArrayList<>();
        for (JsonNode row : node) {
            try {
                rows.add(MAPPER.treeToValue(row, type));
            } catch (IOException e) {
                throw new UncheckedIOException("Invalid row in '" + section + "' of " + resource + ": " + row, e);
            }
        }
        return rows;
    }

    /** Absolute filesystem path of a classpath resource (e.g. an upload file). */
    public static Path resourcePath(String resource) {
        URL url = TestDataReader.class.getClassLoader().getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Test resource not found on the classpath: " + resource);
        }
        try {
            return Path.of(url.toURI()).toAbsolutePath();
        } catch (URISyntaxException e) {
            throw new IllegalStateException("Invalid resource URI: " + url, e);
        }
    }

    private static JsonNode readTree(String resource) {
        try (InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found on the classpath: " + resource);
            }
            return MAPPER.readTree(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot parse " + resource, e);
        }
    }
}
