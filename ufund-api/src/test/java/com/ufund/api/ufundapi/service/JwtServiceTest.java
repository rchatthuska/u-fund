package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;

/**
 * Test the JWT Service class
 *
 * @author Team 1A
 */
@Tag("Service-tier")
public class JwtServiceTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-characters";
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private JwtService jwtService;

    @BeforeEach
    public void setUp() {
        jwtService = new JwtService(SECRET, 60, new ObjectMapper());
    }

    // Base64-encodes text the way JWTs do
    private static String encode(String text) {
        return ENCODER.encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    // Signs header.payload with a secret, so tests can build tokens by hand
    private static String sign(String secret, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }

    // By: Rumesh Gus
    @Test
    public void create_thenVerify_returnsClaims() {
        // Setup
        long now = Instant.now().getEpochSecond();

        // Invoke
        JwtService.Claims claims = jwtService.verify(jwtService.create("rumesh", "helper")).get();

        // Analyze
        assertEquals("rumesh", claims.username());
        assertEquals("helper", claims.role());
        assertNotNull(claims.id());
        // 60 minutes, give or take a second for slow machines
        assertTrue(Math.abs(claims.expiresAt() - (now + 3600)) <= 1);
    }

    // By: Rumesh Gus
    @Test
    public void create_hasThreeParts() {
        // Invoke & Analyze
        assertEquals(3, jwtService.create("rumesh", "helper").split("\\.").length);
    }

    // By: Rumesh Gus
    @Test
    public void create_twice_differentIds() {
        // Invoke
        String first = jwtService.verify(jwtService.create("rumesh", "helper")).get().id();
        String second = jwtService.verify(jwtService.create("rumesh", "helper")).get().id();

        // Analyze
        assertNotEquals(first, second);
    }

    // By: Rumesh Gus
    @Test
    public void verify_editedPayload_empty() {
        // Setup: a helper tries to make themselves the manager
        String[] parts = jwtService.create("rumesh", "helper").split("\\.");
        String forged = parts[0] + "." + encode("{\"sub\":\"rumesh\",\"role\":\"manager\",\"jti\":\"x\",\"exp\":9999999999}")
                + "." + parts[2];

        // Invoke & Analyze
        assertTrue(jwtService.verify(forged).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_signedWithOtherSecret_empty() {
        // Setup
        JwtService other = new JwtService("a-completely-different-secret-of-32-plus", 60, new ObjectMapper());

        // Invoke & Analyze
        assertTrue(jwtService.verify(other.create("rumesh", "helper")).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_expired_empty() {
        // Setup: a lifetime of 0 minutes means the token is already expired
        JwtService shortLived = new JwtService(SECRET, 0, new ObjectMapper());

        // Invoke & Analyze
        assertTrue(shortLived.verify(shortLived.create("rumesh", "helper")).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_algNone_empty() {
        // Setup: an old attack where the token claims it needs no signature
        String token = encode("{\"alg\":\"none\",\"typ\":\"JWT\"}") + "."
                + encode("{\"sub\":\"admin\",\"role\":\"manager\",\"jti\":\"x\",\"exp\":9999999999}") + ".x";

        // Invoke & Analyze
        assertTrue(jwtService.verify(token).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_signedButNotJson_empty() throws Exception {
        // Setup
        String header = jwtService.create("rumesh", "helper").split("\\.")[0];
        String unsigned = header + "." + encode("not json");

        // Invoke & Analyze
        assertTrue(jwtService.verify(unsigned + "." + sign(SECRET, unsigned)).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_signedButMissingFields_empty() throws Exception {
        // Setup
        String header = jwtService.create("rumesh", "helper").split("\\.")[0];
        String unsigned = header + "." + encode("{\"sub\":\"rumesh\"}");

        // Invoke & Analyze
        assertTrue(jwtService.verify(unsigned + "." + sign(SECRET, unsigned)).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void verify_garbage_empty() {
        // Invoke & Analyze
        assertTrue(jwtService.verify(null).isEmpty());
        assertTrue(jwtService.verify("").isEmpty());
        assertTrue(jwtService.verify("not-a-real-token").isEmpty());
        assertTrue(jwtService.verify("a.b").isEmpty());
        assertTrue(jwtService.verify("a.b.c.d").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void create_payloadHasNoPassword() {
        // Setup
        String payload = jwtService.create("rumesh", "helper").split("\\.")[1];

        // Invoke
        String json = new String(Base64.getUrlDecoder().decode(payload), StandardCharsets.UTF_8);

        // Analyze: anyone can read the payload, so it must only hold safe data
        assertTrue(json.contains("\"sub\":\"rumesh\""));
        assertFalse(json.contains("password"));
    }

    // By: Rumesh Gus
    @Test
    public void constructor_shortSecret_throws() {
        // Invoke & Analyze
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService("too-short", 60, new ObjectMapper()));
        assertThrows(IllegalArgumentException.class,
                () -> new JwtService(null, 60, new ObjectMapper()));
    }
}

