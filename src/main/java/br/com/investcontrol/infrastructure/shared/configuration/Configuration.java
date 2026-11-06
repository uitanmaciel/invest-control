package br.com.investcontrol.infrastructure.shared.configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Configuration {

    private final Map<String, String> values = new HashMap<>();

    public Configuration() {
        loadEnvFile(Path.of(".env"));
        values.putAll(System.getenv());
    }

    public String jdbcUrl() {
        return "jdbc:postgresql://" + optional("DB_HOST", "localhost") + ":" + optional("DB_PORT", "5432")
                + "/" + required("POSTGRES_DB");
    }

    public String user() {
        return required("POSTGRES_USER");
    }

    public String password() {
        return required("POSTGRES_PASSWORD");
    }

    public String cpfHmacKey() {
        return required("CPF_HMAC_KEY");
    }

    private String required(String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing setting: " + key);
        }
        return value;
    }

    private String optional(String key, String defaultValue) {
        String value = values.get(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private void loadEnvFile(Path file) {
        if (!Files.isRegularFile(file)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                String l = line.strip();
                int separator = l.indexOf('=');
                if (l.isEmpty() || l.startsWith("#") || separator < 1) {
                    continue;
                }
                values.put(l.substring(0, separator).strip(), l.substring(separator + 1).strip());
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read the .env file", e);
        }
    }
}
