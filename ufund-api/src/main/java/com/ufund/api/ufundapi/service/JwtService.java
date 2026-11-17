package com.ufund.api.ufundapi.service;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Creates and checks the JSON Web Tokens (JWT) handed out at login
 *
 * @author Team 1A
 */

@Component
public class JwtService {
    private static final String HMAC = "HmacSHA256";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    // the header is the same for every token
    private static final String HEADER = ENCODER.encodeToString(
            "{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));

    /**
     * What a valid token says about its owner
     *
     * @param username  who the token belongs to
     * @param role      "manager" or "helper"
     * @param id        unique ID of this token, used to block it at logout
     * @param expiresAt when the token stops working, in epoch seconds
     */
    public record Claims(String username, String role, String id, long expiresAt) {
    }

    private final byte[] secret;
    private final long lifetimeSeconds;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${ufund.jwt.secret}") String secret,
            @Value("${ufund.jwt.minutes:60}") long minutes,
            ObjectMapper objectMapper) {
        // HS256 needs a key of at least 256 bits (32 bytes)
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("ufund.jwt.secret must be at least 32 characters");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.lifetimeSeconds = minutes * 60;
        this.objectMapper = objectMapper;
    }

    /**
     * Makes a signed token for a user who just logged in
     *
     * @param username the logged in user
     * @param role     "manager" or "helper"
     * @return the token as header.payload.signature
     */
    public String create(String username, String role) {
        long now = Instant.now().getEpochSecond();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("sub", username);
        payload.put("role", role);
        payload.put("jti", UUID.randomUUID().toString());
        payload.put("iat", now);
        payload.put("exp", now + lifetimeSeconds);

        String unsigned = HEADER + "." + ENCODER.encodeToString(objectMapper.writeValueAsBytes(payload));
        return unsigned + "." + sign(unsigned);
    }

    /**
     * Checks a token's signature and expiry
     *
     * @param token the token from the Authorization header
     * @return what the token says, or empty if it is fake, edited, or expired
     */
    public Optional<Claims> verify(String token) {
        if (token == null) {
            return Optional.empty();
        }

        String[] parts = token.split("\\.");
        if (parts.length != 3 || !HEADER.equals(parts[0])) {
            return Optional.empty();
        }

        // Re-sign the header and payload; a changed payload gives a different signature
        byte[] expected = sign(parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
        byte[] actual = parts[2].getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, actual)) {
            return Optional.empty();
        }

        try {
            JsonNode payload = objectMapper.readTree(DECODER.decode(parts[1]));
            long expiresAt = payload.get("exp").asLong();
            if (Instant.now().getEpochSecond() >= expiresAt) {
                return Optional.empty();
            }
            return Optional.of(new Claims(payload.get("sub").asString(),
                    payload.get("role").asString(), payload.get("jti").asString(), expiresAt));
        } catch (RuntimeException e) {
            // Bad Base64, bad JSON, or a missing field all mean the token is not valid
            return Optional.empty();
        }
    }

    // Signs data with HMAC-SHA256 using the server's secret
    private String sign(String data) {
        try {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(secret, HMAC));
            return ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Could not sign token", e);
        }
    }
}
