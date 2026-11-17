package com.ufund.api.ufundapi.service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.LoginResponse;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;

/**
 * Handles creating accounts, logging users in with a password, and checking
 * the JWT they send back with each request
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

    /** What happened when someone tried to log in */
    public enum Outcome {
        /** A new account was made and logged in */
        CREATED,
        /** An existing account was logged in */
        LOGGED_IN,
        /** The account exists but the password was wrong */
        WRONG_PASSWORD,
        /** The username or password was blank */
        MISSING_FIELDS
    }

    /**
     * The result of a login attempt
     *
     * @param outcome  what happened
     * @param response the token and role, or null if the login failed
     */
    public record LoginResult(Outcome outcome, LoginResponse response) {
    }

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final JwtService jwtService;

    // token ID -> when that token expires, for tokens that were logged out
    private final Map<String, Long> loggedOut = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordHasher passwordHasher,
            JwtService jwtService, @Value("${ufund.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.jwtService = jwtService;
        createAdminIfMissing(adminPassword);
    }

    // Makes sure the manager account exists before anyone can claim it
    private void createAdminIfMissing(String adminPassword) {
        if (userRepository.get(MANAGER_USERNAME).isEmpty()) {
            String salt = passwordHasher.newSalt();
            userRepository.create(new User(MANAGER_USERNAME, passwordHasher.hash(adminPassword, salt), salt));
            logger.info("Created the admin account");
        }
    }

    /**
     * Logs a user in, creating their account the first time they log in
     *
     * @param username the name the user typed
     * @param password the password the user typed
     * @return what happened, with the token and role if the login worked
     */
    public LoginResult login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            logger.warn("Login rejected: blank username or password");
            return new LoginResult(Outcome.MISSING_FIELDS, null);
        }

        String name = username.trim();
        Optional<User> existing = userRepository.get(name);
        Outcome outcome;

        if (existing.isEmpty()) {
            String salt = passwordHasher.newSalt();
            userRepository.create(new User(name, passwordHasher.hash(password, salt), salt));
            outcome = Outcome.CREATED;
        } else if (passwordHasher.matches(password, existing.get().salt(), existing.get().passwordHash())) {
            outcome = Outcome.LOGGED_IN;
        } else {
            logger.warn("Login rejected: wrong password for {}", name);
            return new LoginResult(Outcome.WRONG_PASSWORD, null);
        }

        String role = getRole(name);
        LoginResponse response = new LoginResponse(jwtService.create(name, role), role, name);
        logger.info("User logged in:{} ({})", name, role);
        return new LoginResult(outcome, response);
    }

    /**
     * Finds the user that owns a token
     *
     * @param token the token from the Authorization header
     * @return the username, or empty if the token is missing, fake, expired,
     *         or logged out
     */
    public Optional<String> getUsername(String token) {
        return jwtService.verify(token)
                .filter(claims -> !loggedOut.containsKey(claims.id()))
                .map(JwtService.Claims::username);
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
     * @param token the token to block
     * @return true if the token was logged in, false otherwise
     */
    public boolean logout(String token) {
        Optional<JwtService.Claims> claims = jwtService.verify(token);
        if (claims.isEmpty() || loggedOut.containsKey(claims.get().id())) {
            return false;
        }

        // Forget blocked tokens that have expired anyway, so the map stays small
        long now = Instant.now().getEpochSecond();
        loggedOut.values().removeIf(expiresAt -> expiresAt <= now);

        loggedOut.put(claims.get().id(), claims.get().expiresAt());
        logger.info("User Logged out:{}", claims.get().username());
        return true;
    }

    /**
     * Changes the password for an existing helper account.
     *
     * @param username the account username
     * @param password the new password
     * @return true if the password was updated, false if the input
     *         is invalid or the account does not exist
     */
    public boolean changePassword(String username, String password) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return false;
        }

        String name = username.trim();

        // The forgot-password story applies to helper accounts
        if (MANAGER_USERNAME.equals(name)) {
            return false;
        }

        Optional<User> existing = userRepository.get(name);

        if (existing.isEmpty()) {
            return false;
        }

        // Generate a new salt and hash for the new password
        String salt = passwordHasher.newSalt();
        String hash = passwordHasher.hash(password, salt);

        User updated = new User(name, hash, salt);

        return userRepository.update(updated);
    }

}
