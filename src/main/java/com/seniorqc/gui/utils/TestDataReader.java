package com.seniorqc.gui.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.reflect.RecordComponent;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TestDataReader {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
            .build();

    private TestDataReader() {
    }

    public static <T> List<T> readList(String resource, String section, Class<T> type) {
        JsonNode node = readTree(resource).get(section);
        if (node == null || !node.isArray() || node.isEmpty()) {
            throw new IllegalStateException("Section '" + section + "' in " + resource + " must be a non-empty array.");
        }
        List<T> rows = new ArrayList<>();
        for (int i = 0; i < node.size(); i++) {
            String where = "row " + i + " of section '" + section + "' in " + resource;
            T row;
            try {
                row = MAPPER.treeToValue(node.get(i), type);
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Invalid " + where + ": " + e.getOriginalMessage(), e);
            }
            requireAllFields(row, where);
            rows.add(row);
        }
        return rows;
    }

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

    private static void requireAllFields(Object row, String where) {
        if (!(row instanceof Record)) {
            return;
        }
        for (RecordComponent component : row.getClass().getRecordComponents()) {
            Object value;
            try {
                value = component.getAccessor().invoke(row);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read field '" + component.getName() + "' of " + where, e);
            }
            if (value == null || (value instanceof String text && text.isBlank())) {
                throw new IllegalStateException("Required field '" + component.getName() + "' is missing or blank in " + where + ".");
            }
        }
    }

    private static JsonNode readTree(String resource) {
        try (InputStream in = TestDataReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found on the classpath: " + resource);
            }
            return MAPPER.readTree(in);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Malformed JSON in " + resource + ": " + e.getOriginalMessage(), e);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource, e);
        }
    }
}
