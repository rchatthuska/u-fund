package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.service.AuthService;

/**
 * Tests the logout controller and its HTTP responses.
 *
 * @author Team 1A
 */
class LogoutControllerTest {

    private AuthService authService;
    private LogoutController controller;

    /**
     * Creates a mock authentication service before each test.
     */
    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        controller = new LogoutController(authService);
    }

    /**
     * Tests that logging out with a valid token returns 200.
     */
    @Test
    void logout_successReturns200() {
        // Simulate a successful logout
        when(authService.logout("abc")).thenReturn(true);

        ResponseEntity<String> response = controller.logout("Bearer abc");

        // Check that the token was logged out
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(authService).logout("abc");
    }

    /**
     * Tests that logging out without a token returns 401.
     */
    @Test
    void logout_missingTokenReturns401() {
        ResponseEntity<String> response = controller.logout(null);

        // User cannot log out without a token
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    /**
     * Tests that logging out with an invalid token returns 401.
     */
    @Test
    void logout_invalidTokenReturns401() {
        // Simulate a token that does not exist
        when(authService.logout("invalid")).thenReturn(false);

        ResponseEntity<String> response = controller.logout("Bearer invalid");

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }

    /**
     * Tests that the same token cannot be used to log out twice.
     */
    @Test
    void logout_tokenCannotBeUsedAgain() {
        // First logout succeeds, second logout fails
        when(authService.logout("abc"))
                .thenReturn(true)
                .thenReturn(false);

        ResponseEntity<String> first = controller.logout("Bearer abc");

        ResponseEntity<String> second = controller.logout("Bearer abc");

        // Check that the token is rejected after logout
        assertEquals(HttpStatus.OK, first.getStatusCode());
        assertEquals(HttpStatus.UNAUTHORIZED, second.getStatusCode());
    }
}
