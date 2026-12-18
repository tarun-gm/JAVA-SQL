package com.hexaware.statement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resolves configuration values at RUN time, never at build time.
 *
 * Order of precedence for a setting NAME:
 *   1. file whose path is in NAME_FILE   (Docker/Kubernetes secret mounted as a file)
 *   2. environment variable NAME         (injected by ECS/Container Apps from Secrets Manager / Key Vault)
 * Nothing is baked into the image and values are never logged.
 */
public final class SecretResolver {
    private SecretResolver() { }

    public static String get(String name, String defaultValue) {
        String filePath = System.getenv(name + "_FILE");
        if (filePath != null && !filePath.isBlank()) {
            try {
                return Files.readString(Path.of(filePath), StandardCharsets.UTF_8).strip();
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read secret file for " + name, e);   // path only, no value
            }
        }
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
