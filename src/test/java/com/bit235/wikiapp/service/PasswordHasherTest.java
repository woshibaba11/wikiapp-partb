package com.bit235.wikiapp.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the password hashing logic (no Spring context needed).
 */
class PasswordHasherTest {

    private final PasswordHasher passwordHasher = new PasswordHasher();

    @Test
    @DisplayName("hash() returns a PBKDF2 hash, never the plain password")
    void hashReturnsHashNotPlainText() {
        String rawPassword = "admin123";
        String hash = passwordHasher.hash(rawPassword);

        assertNotEquals(rawPassword, hash);
        assertTrue(hash.startsWith("pbkdf2$120000$"), "hash should contain the algorithm, iterations, salt and key");
        assertFalse(hash.contains(rawPassword));
    }

    @Test
    @DisplayName("matches() accepts the correct password and rejects a wrong one")
    void matchesAcceptsOnlyTheCorrectPassword() {
        String hash = passwordHasher.hash("admin123");

        assertTrue(passwordHasher.matches("admin123", hash));
        assertFalse(passwordHasher.matches("admin124", hash));
        assertFalse(passwordHasher.matches("", hash));
        assertFalse(passwordHasher.matches(null, hash));
    }

    @Test
    @DisplayName("The same password produces a different hash every time (random salt)")
    void samePasswordGetsDifferentSaltEachTime() {
        String firstHash = passwordHasher.hash("1");
        String secondHash = passwordHasher.hash("1");

        assertNotEquals(firstHash, secondHash, "each hash must use its own random salt");
        assertTrue(passwordHasher.matches("1", firstHash));
        assertTrue(passwordHasher.matches("1", secondHash));
    }

    @Test
    @DisplayName("A malformed or plain-text stored value never matches")
    void malformedStoredHashIsRejectedSafely() {
        assertFalse(passwordHasher.matches("1", "1"));
        assertFalse(passwordHasher.matches("1", "not-a-valid-hash"));
        assertFalse(passwordHasher.matches("1", null));
    }
}