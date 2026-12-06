package ru.anarchy.artifacts.config;

import java.util.Locale;

public enum Trigger {
    INVENTORY,
    HAND,
    OFFHAND,
    DISABLED;

    public static Trigger parse(String value, Trigger fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
