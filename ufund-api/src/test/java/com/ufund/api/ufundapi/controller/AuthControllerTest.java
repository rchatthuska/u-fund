package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.AuthService.LoginResult;
import com.ufund.api.ufundapi.service.AuthService.Outcome;

/**
 * Test the Auth Controller class
 *
 * @author Team 1A
 */
@Tag("Controller-tier")
public class AuthControllerTest {

    private AuthService authService;
    private AuthController authController;

    @BeforeEach
    public void setUp() {
        authService = mock(AuthService.class);
        authController = new AuthController(authService);
    }

    // By: Rumesh Gus
    @Test
    public void login_newAccount_created() {
        // Setup
        LoginResponse expected = new LoginResponse("jwt-token", "helper", "rumesh");
        when(authService.login("rumesh", "pw123"))
                .thenReturn(new LoginResult(Outcome.CREATED, expected));

        // Invoke
        ResponseEntity<LoginResponse> response = authController.login(new LoginRequest("rumesh", "pw123"));

        // Analyze
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(authService).login("rumesh", "pw123");
    }

    // By: Rumesh Gus
    @Test
    public void login_correctPassword_ok() {
        // Setup
        LoginResponse expected = new LoginResponse("jwt-token", "helper", "rumesh");
        when(authService.login("rumesh", "pw123"))
                .thenReturn(new LoginResult(Outcome.LOGGED_IN, expected));

        // Invoke
        ResponseEntity<LoginResponse> response = authController.login(new LoginRequest("rumesh", "pw123"));

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void login_admin_okAsManager() {
        // Setup
        LoginResponse expected = new LoginResponse("jwt-token", "manager", "admin");
        when(authService.login("admin", "adminpw"))
                .thenReturn(new LoginResult(Outcome.LOGGED_IN, expected));

        // Invoke
        ResponseEntity<LoginResponse> response = authController.login(new LoginRequest("admin", "adminpw"));

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("manager", response.getBody().role());
    }

    // By: Rumesh Gus
    @Test
    public void login_wrongPassword_unauthorized() {
        // Setup
        when(authService.login("rumesh", "wrong"))
                .thenReturn(new LoginResult(Outcome.WRONG_PASSWORD, null));

        // Invoke & Analyze
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> authController.login(new LoginRequest("rumesh", "wrong")));
        assertEquals("Wrong username or password", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void login_blankField_badRequest() {
        // Setup
        when(authService.login("", "pw123"))
                .thenReturn(new LoginResult(Outcome.MISSING_FIELDS, null));

        // Invoke & Analyze
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> authController.login(new LoginRequest("", "pw123")));
        assertEquals("Username and password are required", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void login_serviceThrows_internalServerError() {
        // Setup
        when(authService.login("rumesh", "pw123")).thenThrow(new RuntimeException("boom"));

        // Invoke & Analyze
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authController.login(new LoginRequest("rumesh", "pw123")));
        assertEquals("boom", exception.getMessage());
    }
}
