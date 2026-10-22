package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.LoginRequest;
import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Handles the REST API requests for logging in
 *
 * @author Team 1A
 */
@RestController
public class AuthController{
    private final AuthService authService;

    public AuthController (AuthService authService){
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
    public ResponseEntity<?> login (@RequestBody LoginRequest request){
        try{
            Optional <LoginResponse> response = authService.login(request.username());
            if (response.isEmpty()){
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiMessage.of("Username is required"));
            }
            return ResponseEntity.ok(response.get());
        }catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiMessage.of("Login failed"));
        }
    }
}

