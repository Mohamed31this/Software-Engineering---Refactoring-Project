package com.github.derickfelix.bankapplication.service;

final class Validation {

    private Validation() {
    }

    static String requireText(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldLabel + " is required.");
        }
        return value.trim();
    }

    static <T> T requireValue(T value, String fieldLabel) {
        if (value == null) {
            throw new ValidationException(fieldLabel + " is required.");
        }
        return value;
    }
}
