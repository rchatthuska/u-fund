package com.ufund.api.ufundapi.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.CheckoutService;

/**
 * Handles REST API requests for checking out a funding basket.
 *
 * @author Team 1A
 */
@RestController
@RequestMapping("/basket")
public class CheckoutController {

    private final CheckoutService checkoutService;
    private final AuthService authService;

    /**
     * Creates the checkout controller.
     *
     * @param checkoutService service used to check out needs
     * @param authService service used to check logged-in users
     */
    public CheckoutController(CheckoutService checkoutService,
                              AuthService authService) {
        this.checkoutService = checkoutService;
        this.authService = authService;
    }

    /**
     * Checks out the funding basket for a logged-in helper.
     *
     * @param authorization token from the Authorization header
     * @return 200 with a message describing the result
     */
    @PostMapping("/checkout")
    public ResponseEntity<Message> checkout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        String token = extractToken(authorization);
        Optional<String> username = authService.getUsername(token);

        if (username.isEmpty()) {
            throw new UnauthorizedException("Login required");
        }

        if (!AuthService.HELPER_ROLE.equals(authService.getRole(username.get()))) {
            throw new UnauthorizedException("Helper login required");
        }

        CheckoutService.Result result = checkoutService.checkout(username.get());

        if (result == CheckoutService.Result.EMPTY) {
            return ResponseEntity.ok(new Message("Basket is empty"));
        }

        return ResponseEntity.ok(new Message("Checkout completed"));
    }

    /**
     * Gets the session token from the Authorization header.
     *
     * @param authorization value of the Authorization header
     * @return the token, or null if the header is missing
     */
    private String extractToken(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            return null;
        }

        if (authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }

        return authorization.trim();
    }
}
