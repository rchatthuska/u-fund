package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;

/**
 * Handles the REST API requests for logging in
 *
 * @author Team 1A
 */
@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Logs a user in
     *
     * @param request the username and password from the login modal
     * @return 200 with the token and role, 400 if the username is blank,
     *         500 if something else goes wrong
     */
    @PostMapping(value = "/login", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request.username())
                .orElseThrow(() -> new BadRequestException("Username is required"));

        return ResponseEntity.ok(response);
    }
}
