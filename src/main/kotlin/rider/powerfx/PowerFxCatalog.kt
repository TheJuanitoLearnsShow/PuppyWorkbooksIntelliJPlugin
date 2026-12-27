package com.puppyworkbooks.rider.powerfx;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public final class PowerFxCatalog {
    private static final List<PowerFxFunction> FUNCTIONS = loadFunctions();

    private PowerFxCatalog() {
    }

    public static List<PowerFxFunction> all() {
        return FUNCTIONS;
    }

    public static PowerFxFunction find(String name) {
        if (name == null) {
            return null;
        }
        String normalized = name.toLowerCase(Locale.ROOT);
        return FUNCTIONS.stream()
                .filter(function -> function.name().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst()
                .orElse(null);
    }

    private static List<PowerFxFunction> loadFunctions() {
        InputStream resource = PowerFxCatalog.class.getResourceAsStream("/powerfx/functions.tsv");
        if (resource == null) {
            throw new IllegalStateException("Power Fx function catalog is missing");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            return reader.lines()
                    .filter(line -> !line.isBlank() && !line.startsWith("#"))
                    .map(PowerFxCatalog::parseFunction)
                    .toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the Power Fx function catalog", exception);
        }
    }

    private static PowerFxFunction parseFunction(String line) {
        String[] parts = line.split("\\|", 3);
        if (parts.length != 3 || parts[0].isBlank()) {
            throw new IllegalStateException("Invalid Power Fx function catalog row: " + line);
        }
        return new PowerFxFunction(parts[0], parts[1], parts[2]);
    }
}
