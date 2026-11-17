package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.AuthService.LoginResult;

import com.ufund.api.ufundapi.entity.ForgotPasswordRequest;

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
     * Logs a user in, creating their account the first time
     *
     * @param request the username and password from the login modal
     * @return 201 with a token for a new account, 200 with a token for an
     *         existing account, 400 if a field is blank, 401 if the password
     *         is wrong
     */
    @PostMapping(value = "/login", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResult result = authService.login(request.username(), request.password());

        return switch (result.outcome()) {
            case CREATED -> ResponseEntity.status(HttpStatus.CREATED).body(result.response());
            case LOGGED_IN -> ResponseEntity.ok(result.response());
            case WRONG_PASSWORD -> throw new UnauthorizedException("Wrong username or password");
            case MISSING_FIELDS -> throw new BadRequestException("Username and password are required");
        };
    }

    /**
     * Changes the password for an existing helper account.
     *
     * @param request the username and new password
     * @return 200 if updated, 400 if the request is invalid
     */
    @PostMapping(value = "/forgot", consumes = APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {

        boolean updated = authService.changePassword(
                request.username(), request.password());

        if (!updated) {
            throw new BadRequestException("Invalid username or password");
        }

        return ResponseEntity.ok().build();
    }

}
