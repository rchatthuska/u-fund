package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.LoginResponse;

/**
 * Test the Auth Service class
 *
 * @author Team 1A
 */
@Tag("Service-tier")
public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    public void setUp() {
        authService = new AuthService();
    }

    // By: Rumesh Gus
    @Test
    public void login_validUsername_returnsToken() {
        // Invoke
        Optional<LoginResponse> response = authService.login("rumesh");

        // Analyze
        assertTrue(response.isPresent());
        assertNotNull(response.get().token());
        assertFalse(response.get().token().isBlank());
        assertEquals("rumesh", response.get().username());
    }

    // By: Rumesh Gus
    @Test
    public void login_admin_isManager() {
        // Invoke
        LoginResponse response = authService.login("admin").get();

        // Analyze
        assertEquals("manager", response.role());
    }

    // By: Rumesh Gus
    @Test
    public void login_otherUser_isHelper() {
        // Invoke
        LoginResponse response = authService.login("rumesh").get();

        // Analyze
        assertEquals("helper", response.role());
    }

    // By: Rumesh Gus
    @Test
    public void login_blankUsername_empty() {
        // Invoke & Analyze
        assertTrue(authService.login("").isEmpty());
        assertTrue(authService.login("   ").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void login_nullUsername_empty() {
        // Invoke & Analyze
        assertTrue(authService.login(null).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void login_usernameWithSpaces_trimmed() {
        // Invoke
        LoginResponse response = authService.login("  admin  ").get();

        // Analyze
        assertEquals("admin", response.username());
        assertEquals("manager", response.role());
    }

    // By: Rumesh Gus
    @Test
    public void login_twice_differentTokens() {
        // Invoke
        String first = authService.login("rumesh").get().token();
        String second = authService.login("rumesh").get().token();

        // Analyze
        assertNotEquals(first, second);
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_validToken_returnsUsername() {
        // Setup
        String token = authService.login("rumesh").get().token();

        // Invoke
        Optional<String> username = authService.getUsername(token);

        // Analyze
        assertEquals(Optional.of("rumesh"), username);
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_unknownToken_empty() {
        // Invoke & Analyze
        assertTrue(authService.getUsername("not-a-real-token").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_nullToken_empty() {
        // Invoke & Analyze
        assertTrue(authService.getUsername(null).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void logout_validToken_sessionRemoved() {
        // Setup
        String token = authService.login("rumesh").get().token();

        // Invoke
        boolean result = authService.logout(token);

        // Analyze
        assertTrue(result);
        assertTrue(authService.getUsername(token).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void logout_unknownToken_false() {
        // Invoke & Analyze
        assertFalse(authService.logout("not-a-real-token"));
    }

    // By: Rumesh Gus
    @Test
    public void logout_nullToken_false() {
        // Invoke & Analyze
        assertFalse(authService.logout(null));
    }
}
