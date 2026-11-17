package com.ufund.api.ufundapi.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Component;

/**
 * Hashes passwords so they are never saved as plain text
 *
 * @author Team 1A
 */

@Component
public class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 16;

    private final SecureRandom random = new SecureRandom();

    /**
     * Makes a new random salt for an account
     *
     * @return the salt as Base64 text
     */
    public String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);

    }

    /**
     * Hashes a password with a salt
     *
     * @param password the plain text password
     * @param salt     the account's salt from {@link #newSalt()}
     * @return the hash as Base64 text
     */
    public String hash(String password, String salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt),
                ITERATIONS, KEY_LENGTH);
        try {
            byte[] hash = (SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded());
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("could not hash the password", e);
        } finally {
            spec.clearPassword();
        }
    }

    /**
     * Checks a typed password against a saved hash
     *
     * @param password     the password the user typed
     * @param salt         the account's salt
     * @param expectedHash the account's saved hash
     * @return true if the password is correct
     */
    public boolean matches(String password, String salt, String expectedHash) {
        byte[] actual = Base64.getDecoder().decode(hash(password, salt));
        byte[] expected = Base64.getDecoder().decode(expectedHash);
        return MessageDigest.isEqual(actual, expected);
    }
}
