package com.github.derickfelix.bankapplication.model;

import java.util.Arrays;

public enum Role {
    ADMINISTRATOR("Administrator"),
    STANDARD("Standard");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Role fromLabel(String label) {
        return Arrays.stream(values())
                .filter(role -> role.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown role: " + label));
    }

    @Override
    public String toString() {
        return label;
    }
}
