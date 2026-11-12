package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Test the Password Hasher class
 *
 * @author Team 1A
 */
@Tag("Service-tier")
public class PasswordHasherTest {

    private PasswordHasher passwordHasher;

    @BeforeEach
    public void setUp() {
        passwordHasher = new PasswordHasher();
    }

    // By: Rumesh Gus
    @Test
    public void newSalt_isSixteenRandomBytes() {
        // Invoke
        String first = passwordHasher.newSalt();
        String second = passwordHasher.newSalt();

        // Analyze
        assertEquals(16, Base64.getDecoder().decode(first).length);
        assertNotEquals(first, second);
    }

    // By: Rumesh Gus
    @Test
    public void hash_samePasswordAndSalt_sameHash() {
        // Setup
        String salt = passwordHasher.newSalt();

        // Invoke & Analyze
        assertEquals(passwordHasher.hash("pw123", salt), passwordHasher.hash("pw123", salt));
    }

    // By: Rumesh Gus
    @Test
    public void hash_samePasswordDifferentSalt_differentHash() {
        // Invoke & Analyze
        assertNotEquals(passwordHasher.hash("pw123", passwordHasher.newSalt()),
                passwordHasher.hash("pw123", passwordHasher.newSalt()));
    }

    // By: Rumesh Gus
    @Test
    public void hash_isNotPlainText() {
        // Setup
        String salt = passwordHasher.newSalt();

        // Invoke
        String hash = passwordHasher.hash("pw123", salt);

        // Analyze
        assertNotEquals("pw123", hash);
        assertFalse(hash.contains("pw123"));
    }

    // By: Rumesh Gus
    @Test
    public void matches_correctPassword_true() {
        // Setup
        String salt = passwordHasher.newSalt();
        String hash = passwordHasher.hash("pw123", salt);

        // Invoke & Analyze
        assertTrue(passwordHasher.matches("pw123", salt, hash));
    }

    // By: Rumesh Gus
    @Test
    public void matches_wrongPassword_false() {
        // Setup
        String salt = passwordHasher.newSalt();
        String hash = passwordHasher.hash("pw123", salt);

        // Invoke & Analyze
        assertFalse(passwordHasher.matches("pw124", salt, hash));
        assertFalse(passwordHasher.matches("PW123", salt, hash));
    }

    // By: Rumesh Gus
    @Test
    public void matches_wrongSalt_false() {
        // Setup
        String hash = passwordHasher.hash("pw123", passwordHasher.newSalt());

        // Invoke & Analyze
        assertFalse(passwordHasher.matches("pw123", passwordHasher.newSalt(), hash));
    }
}

