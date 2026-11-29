package com.seniorqc.gui.config;

import com.seniorqc.gui.driver.BrowserType;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Typed access to execution configuration.
 * <p>
 * Resolution order (highest first): JVM system property ({@code -Dbrowser=firefox}),
 * environment variable in UPPER_SNAKE_CASE ({@code BROWSER=firefox}), then {@code config.properties}.
 */
public final class Config {

    private static final String FILE = "config.properties";
    private static final Properties FILE_PROPERTIES = load();

    private Config() {
    }

    public static BrowserType browser() {
        return BrowserType.from(get("browser"));
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static String baseUrl() {
        return get("baseUrl");
    }

    public static Duration explicitWait() {
        return Duration.ofSeconds(Long.parseLong(get("explicitWaitSeconds")));
    }

    public static Duration pageLoadTimeout() {
        return Duration.ofSeconds(Long.parseLong(get("pageLoadTimeoutSeconds")));
    }

    /** True on CI runners; GitHub Actions always sets {@code CI=true}. */
    public static boolean isCi() {
        return Boolean.parseBoolean(System.getenv("CI"));
    }

    static String get(String key) {
        String value = System.getProperty(key);
        if (isBlank(value)) {
            value = System.getenv(toEnvName(key));
        }
        if (isBlank(value)) {
            value = FILE_PROPERTIES.getProperty(key);
        }
        if (isBlank(value)) {
            throw new IllegalStateException("Missing configuration '" + key + "'. Set -D" + key
                    + ", environment variable " + toEnvName(key) + ", or add it to " + FILE + ".");
        }
        return value.trim();
    }

    /** explicitWaitSeconds -> EXPLICIT_WAIT_SECONDS */
    static String toEnvName(String key) {
        return key.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " not found on the classpath.");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + FILE, e);
        }
        return properties;
    }
}
