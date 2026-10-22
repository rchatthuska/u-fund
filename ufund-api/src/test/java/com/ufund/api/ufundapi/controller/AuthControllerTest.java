package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
    public void login_validUsername_ok() {
        // Setup
        LoginResponse expected = new LoginResponse("abc-123", "helper", "rumesh");
        when(authService.login("rumesh")).thenReturn(Optional.of(expected));

        // Invoke
        ResponseEntity<?> response = authController.login(new LoginRequest("rumesh", "pw"));

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(authService).login("rumesh");
    }

    // By: Rumesh Gus
    @Test
    public void login_blankUsername_badRequest() {
        // Setup
        when(authService.login("")).thenReturn(Optional.empty());

        // Invoke
        ResponseEntity<?> response = authController.login(new LoginRequest("", "pw"));

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("message", "Username is required"), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void login_serviceThrows_internalServerError() {
        // Setup
        when(authService.login("rumesh")).thenThrow(new RuntimeException("boom"));

        // Invoke
        ResponseEntity<?> response = authController.login(new LoginRequest("rumesh", "pw"));

        // Analyze
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
