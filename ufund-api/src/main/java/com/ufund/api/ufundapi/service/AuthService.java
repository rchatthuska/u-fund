package com.ufund.api.ufundapi.service;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.LoginResponse;

/**
 * Handles logging users in and out, and remembers who owns each session token
 *
 * @author Team 1A
 */
@Service
public class AuthService {
    private final static Logger logger = LoggerFactory.getLogger(AuthService.class);

    /** The one username that logs in as the U-Fund manager */
    public static final String MANAGER_USERNAME = "admin";

    public static final String MANAGER_ROLE = "manager";
    public static final String HELPER_ROLE = "helper";

    // token -> username for everyone currently logged in
    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    /**
     * Logs a user in and creates a new session token for them
     *
     * @param username the name the user typed
     * @return the token and role, or empty if the username is blank
     */

    public Optional<LoginResponse> login(String username) {
        if (username == null || username.isBlank()) {
            logger.warn("Login rejected: blank username");
            return Optional.empty();
        }

        String name = username.trim();
        String token = UUID.randomUUID().toString();
        sessions.put(token, name);

        LoginResponse response = new LoginResponse(token, getRole(name), name);
        logger.info("User logged in:{} ({})", name, response.role());
        return Optional.of(response);

    }

    /**
     * Finds the user that owns a session token
     *
     * @param token the token from the Authorization header
     * @return the username, or empty if the token is unknown or missing
     */
    public Optional<String> getUsername(String token) {
        if (token == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(sessions.get(token));
    }

    /**
     * Works out the role for a username
     *
     * @param username the name of the user
     * @return "manager" for the admin, "helper" for everyone else
     */
    public String getRole(String username) {
        return MANAGER_USERNAME.equals(username) ? MANAGER_ROLE : HELPER_ROLE;
    }

    /**
     * Ends a session so its token can no longer be used
     *
     * @param token the token to remove
     * @return true if the token was logged in, false otherwise
     */
    public boolean logout(String token) {
        if (token == null) {
            return false;
        }
        String username = sessions.remove(token);
        if (username == null) {
            return false;
        }
        logger.info("User Logged out:{}", username);
        return true;
    }
}
