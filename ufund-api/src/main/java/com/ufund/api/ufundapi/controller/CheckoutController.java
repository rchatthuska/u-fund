
package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.CheckoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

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
     * @return 200 if checkout succeeds or the basket is empty,
     *         400 if a need cannot be funded,
     *         401 if the user is not authorized,
     *         500 if something else goes wrong
     */
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(
            @RequestHeader(value = "Authorization", required = false)
            String authorization) {

        // Get the username from the login token
        String token = extractToken(authorization);
        Optional<String> username = authService.getUsername(token);

        // Make sure the user is logged in
        if (username.isEmpty()) {
            return ResponseEntity.status(401).body(ApiMessage.of("Login required"));
        }

        // Make sure the user has the helper role
        if (!AuthService.HELPER_ROLE.equals(
                authService.getRole(username.get()))) {
            return ResponseEntity.status(401).body(ApiMessage.of("Helper login required"));
        }

        try {
            // Attempt to check out the logged in helper's basket
            CheckoutService.Result result =
                    checkoutService.checkout(username.get());


            // Return 200 if the basket was already empty
            if (result == CheckoutService.Result.EMPTY) {
                return ResponseEntity.ok(ApiMessage.of("Basket is empty"));
            }

            return ResponseEntity.ok(ApiMessage.of("Checkout completed"));

        } catch (CheckoutService.UnfundableException e) {
            // Return 400 if a need cannot be funded
            return ResponseEntity.badRequest().body(ApiMessage.of(e.getMessage()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiMessage.of(e.getMessage()));

        } catch (Exception e) {
            // Return 500 if checkout fails unexpectedly
            return ResponseEntity.internalServerError()
                    .body(ApiMessage.of("Checkout failed"));
        }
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

        // Remove the Bearer prefix if it is included
        if (authorization.startsWith("Bearer ")) {
            return authorization.substring(7).trim();
        }

        return authorization.trim();
    }
}
