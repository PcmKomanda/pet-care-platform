package app.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** Loads simple KEY=VALUE entries from a local .env file. */
final class Dotenv {

    private static final Map<String, String> VALUES = load();

    private Dotenv() {
    }

    static String get(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            value = VALUES.get(name);
        }
        return value;
    }

    static String getOrDefault(String name, String defaultValue) {
        String value = get(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private static Map<String, String> load() {
        Path path = Path.of(".env");
        if (!Files.isRegularFile(path)) {
            path = Path.of("desktop", ".env");
        }
        if (!Files.isRegularFile(path)) {
            return Map.of();
        }

        Map<String, String> values = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int separator = line.indexOf('=');
                if (separator <= 0) {
                    continue;
                }
                String key = line.substring(0, separator).trim();
                String value = stripQuotes(line.substring(separator + 1).trim());
                if (!key.isEmpty()) {
                    values.put(key, value);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + path, e);
        }
        return Map.copyOf(values);
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}
