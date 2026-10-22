
package com.ufund.api.ufundapi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.service.AuthService;

/**
 * Handles REST API requests for logging users out.
 *
 * @author Team 1A
 */
@RestController
public class LogoutController {

    private final AuthService authService;

    /**
     * Creates the logout controller.
     *
     * @param authService service used to manage login tokens
     */
    public LogoutController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Logs a user out by removing their session token.
     *
     * @param authorization token from the Authorization header
     * @return 200 if logout succeeds, or 401 if the token is invalid
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        // Get the token from the request header
        String token = extractToken(authorization);

        // Make sure the user has an active session
        if (token == null || !authService.logout(token)) {
            return ResponseEntity.status(401)
                    .body("User is not logged in");
        }

        // Return success after the token is removed
        return ResponseEntity.ok("Logged out successfully");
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
