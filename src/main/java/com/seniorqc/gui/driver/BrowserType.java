package com.seniorqc.gui.driver;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Supported browsers (local and CI).
 */
public enum BrowserType {
    CHROME,
    FIREFOX;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static BrowserType from(String value) {
        return Arrays.stream(values())
                .filter(type -> type.id().equalsIgnoreCase(value.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported browser '" + value
                        + "'. Supported values: " + Arrays.stream(values())
                        .map(BrowserType::id)
                        .collect(Collectors.joining(", ")) + "."));
    }
}
