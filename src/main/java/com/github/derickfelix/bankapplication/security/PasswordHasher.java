package com.github.derickfelix.bankapplication.security;

public interface PasswordHasher {

    String hash(String rawPassword);

    default boolean matches(String rawPassword, String storedHash) {
        return rawPassword != null && storedHash != null && hash(rawPassword).equalsIgnoreCase(storedHash);
    }
}
