package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;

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

        // Invoke & Analyze
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> authController.login(new LoginRequest("", "pw")));
        assertEquals("Username is required", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void login_serviceThrows_internalServerError() {
        // Setup
        when(authService.login("rumesh")).thenThrow(new RuntimeException("boom"));

        // Invoke & Analyze
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authController.login(new LoginRequest("rumesh", "pw")));
        assertEquals("boom", exception.getMessage());
    }
}
