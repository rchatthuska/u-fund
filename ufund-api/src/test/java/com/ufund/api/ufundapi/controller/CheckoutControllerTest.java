
package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.CheckoutService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests the checkout controller and its HTTP responses.
 *
 * @author Team 1A
 */
class CheckoutControllerTest {

    private CheckoutService checkoutService;
    private AuthService authService;
    private CheckoutController controller;

    /**
     * Creates mock services and a controller before each test.
     */
    @BeforeEach
    void setUp() {
        checkoutService = mock(CheckoutService.class);
        authService = mock(AuthService.class);
        controller = new CheckoutController(checkoutService, authService);
    }

    /**
     * Tests that a successful checkout returns 200.
     */
    @Test
    void checkout_successReturns200() {
        // Set up a logged-in helper
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("helper"));
        when(authService.getRole("helper")).thenReturn("helper");
        when(checkoutService.checkout("helper"))
                .thenReturn(CheckoutService.Result.SUCCESS);

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        // Make sure checkout was called and returned 200
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(checkoutService).checkout("helper");
    }

    /**
     * Tests that checking out an empty basket still returns 200.
     */
    @Test
    void checkout_emptyBasketReturns200() {
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("helper"));
        when(authService.getRole("helper")).thenReturn("helper");
        when(checkoutService.checkout("helper"))
                .thenReturn(CheckoutService.Result.EMPTY);

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        // Check the response for an empty basket
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("message", "Basket is empty"), response.getBody());
    }

    /**
     * Tests that checkout without a login returns 401.
     */
    @Test
    void checkout_missingLoginReturns401() {
        ResponseEntity<?> response = controller.checkout(null);

        // Checkout should not run without a login
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(checkoutService);
    }

    /**
     * Tests that a manager cannot check out as a helper.
     */
    @Test
    void checkout_managerReturns401() {
        // Set up a logged-in manager
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn("manager");

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        // Manager should not be allowed to check out
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verifyNoInteractions(checkoutService);
    }

    /**
     * Tests that an unfundable need returns 400.
     */
    @Test
    void checkout_unfundableReturns400() {
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("helper"));
        when(authService.getRole("helper")).thenReturn("helper");

        // Simulate a missing need during checkout
        when(checkoutService.checkout("helper"))
                .thenThrow(new CheckoutService.UnfundableException(
                        "Need not found: 99"));

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        // Check that the response identifies the missing need
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().toString().contains("99"));
    }

    /**
     * Tests that an unexpected checkout error returns 500.
     */
    @Test
    void checkout_internalErrorReturns500() {
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("helper"));
        when(authService.getRole("helper")).thenReturn("helper");

        // Simulate a problem saving the checkout
        when(checkoutService.checkout("helper"))
                .thenThrow(new RuntimeException("Save error"));

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode());
    }

    /**
     * Tests that a successful checkout sends its message as JSON.
     */
    // By: Rumesh Gus
    @Test
    void checkout_successReturnsJsonMessage() {
        when(authService.getUsername("abc"))
                .thenReturn(Optional.of("helper"));
        when(authService.getRole("helper")).thenReturn("helper");
        when(checkoutService.checkout("helper"))
                .thenReturn(CheckoutService.Result.SUCCESS);

        ResponseEntity<?> response =
                controller.checkout("Bearer abc");

        assertEquals(Map.of("message", "Checkout completed"), response.getBody());
    }
}
