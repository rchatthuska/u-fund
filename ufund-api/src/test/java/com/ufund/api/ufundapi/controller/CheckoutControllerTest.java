package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.CheckoutService;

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

        ResponseEntity<?> response = controller.checkout("Bearer abc");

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

        ResponseEntity<?> response = controller.checkout("Bearer abc");

        // Check the response for an empty basket
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new Message("Basket is empty"), response.getBody());
    }

    /**
     * Tests that checkout without a login returns 401.
     */
    @Test
    void checkout_missingLoginReturns401() {
        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> controller.checkout(null));
        assertEquals("Login required", exception.getMessage());

        // Checkout should not run without a login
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

        UnauthorizedException exception = assertThrows(UnauthorizedException.class,
                () -> controller.checkout("Bearer abc"));
        assertEquals("Helper login required", exception.getMessage());

        // Manager should not be allowed to check out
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

        CheckoutService.UnfundableException exception = assertThrows(CheckoutService.UnfundableException.class,
                () -> controller.checkout("Bearer abc"));

        // Check that the response identifies the missing need
        assertTrue(exception.getMessage().contains("99"));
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

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> controller.checkout("Bearer abc"));
        assertEquals("Save error", exception.getMessage());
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

        ResponseEntity<?> response = controller.checkout("Bearer abc");

        assertEquals(new Message("Checkout completed"), response.getBody());
    }
}
