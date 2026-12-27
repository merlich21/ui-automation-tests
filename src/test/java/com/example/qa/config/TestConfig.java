package com.example.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private static final Properties DEFAULTS = load();

    private TestConfig() {}

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream stream = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (stream == null) throw new IllegalStateException("Missing config.properties on classpath");
            properties.load(stream);
            return properties;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load test configuration", e);
        }
    }

    public static String value(String key) {
        return System.getProperty(key, DEFAULTS.getProperty(key, "")).trim();
    }

    public static String required(String key) {
        String value = value(key);
        if (value.isEmpty()) throw new IllegalArgumentException("Missing configuration: " + key);
        return value;
    }

    public static boolean flag(String key) {
        String value = required(key);
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        throw new IllegalArgumentException(key + " must be true or false");
    }

    public static Duration seconds(String key) {
        long seconds = Long.parseLong(required(key));
        if (seconds <= 0) throw new IllegalArgumentException(key + " must be positive");
        return Duration.ofSeconds(seconds);
    }

    public static URI uri(String key) {
        URI uri = URI.create(required(key));
        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) || uri.getHost() == null)
            throw new IllegalArgumentException(key + " must be an HTTP(S) URL");
        return uri;
    }

    public static Path existingFile(String key) {
        Path path = Path.of(required(key)).toAbsolutePath().normalize();
        if (!Files.isRegularFile(path)) throw new IllegalArgumentException(key + " not found: " + path);
        return path;
    }
}
