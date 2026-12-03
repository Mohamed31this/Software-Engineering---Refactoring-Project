package com.github.derickfelix.bankapplication.model;

import java.util.Arrays;

public enum AccountType {
    CURRENT("Current"),
    SAVINGS("Savings");

    private final String label;

    AccountType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static AccountType fromLabel(String label) {
        return Arrays.stream(values())
                .filter(type -> type.label.equalsIgnoreCase(label))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown account type: " + label));
    }

    @Override
    public String toString() {
        return label;
    }
}
