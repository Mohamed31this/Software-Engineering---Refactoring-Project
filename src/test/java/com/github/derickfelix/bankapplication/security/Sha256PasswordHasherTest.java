package com.github.derickfelix.bankapplication.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Sha256PasswordHasherTest {

    private final PasswordHasher hasher = new Sha256PasswordHasher();

    @Test
    void hash_matchesKnownSha256Vector() {
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", hasher.hash("admin"));
    }

    @Test
    void matches_acceptsRightPasswordOnly() {
        String stored = hasher.hash("secret");

        assertTrue(hasher.matches("secret", stored));
        assertFalse(hasher.matches("Secret", stored));
        assertFalse(hasher.matches(null, stored));
        assertFalse(hasher.matches("secret", null));
    }
}
