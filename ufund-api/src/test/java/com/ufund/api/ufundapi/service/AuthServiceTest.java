package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.service.AuthService.LoginResult;
import com.ufund.api.ufundapi.service.AuthService.Outcome;

import tools.jackson.databind.ObjectMapper;

/**
 * Test the Auth Service class
 *
 * @author Team 1A
 */
@Tag("Service-tier")
public class AuthServiceTest {

    private static final String SECRET = "test-secret-that-is-at-least-32-characters";
    private static final String ADMIN_PASSWORD = "adminpw";

    private UserRepository userRepository;
    private PasswordHasher passwordHasher;
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        userRepository = mock(UserRepository.class);
        // By default no accounts exist and saving always works
        when(userRepository.get(anyString())).thenReturn(Optional.empty());
        when(userRepository.create(any(User.class))).thenReturn(true);

        passwordHasher = new PasswordHasher();
        JwtService jwtService = new JwtService(SECRET, 60, new ObjectMapper());
        authService = new AuthService(userRepository, passwordHasher, jwtService, ADMIN_PASSWORD);
    }

    // Pretends an account is already saved with the given password
    private void givenAccount(String username, String password) {
        String salt = passwordHasher.newSalt();
        when(userRepository.get(username))
                .thenReturn(Optional.of(new User(username, passwordHasher.hash(password, salt), salt)));
    }

    // By: Rumesh Gus
    @Test
    public void constructor_noAdmin_createsAdminWithPassword() {
        // Analyze (setUp already built the service)
        verify(userRepository).create(argThat(user -> user.username().equals("admin")
                && passwordHasher.matches(ADMIN_PASSWORD, user.salt(), user.passwordHash())));
    }

    // By: Rumesh Gus
    @Test
    public void constructor_adminExists_notCreatedAgain() {
        // Setup
        UserRepository repo = mock(UserRepository.class);
        String salt = passwordHasher.newSalt();
        when(repo.get("admin")).thenReturn(
                Optional.of(new User("admin", passwordHasher.hash(ADMIN_PASSWORD, salt), salt)));

        // Invoke
        new AuthService(repo, passwordHasher, new JwtService(SECRET, 60, new ObjectMapper()), ADMIN_PASSWORD);

        // Analyze
        verify(repo, never()).create(any(User.class));
    }

    // By: Rumesh Gus
    @Test
    public void login_newUser_accountCreated() {
        // Invoke
        LoginResult result = authService.login("rumesh", "pw123");

        // Analyze
        assertEquals(Outcome.CREATED, result.outcome());
        assertNotNull(result.response().token());
        assertEquals("rumesh", result.response().username());
        assertEquals("helper", result.response().role());
        // The password is saved hashed, never as plain text
        verify(userRepository).create(argThat(user -> user.username().equals("rumesh")
                && !user.passwordHash().equals("pw123")
                && passwordHasher.matches("pw123", user.salt(), user.passwordHash())));
    }

    // By: Rumesh Gus
    @Test
    public void login_correctPassword_loggedIn() {
        // Setup
        givenAccount("rumesh", "pw123");

        // Invoke
        LoginResult result = authService.login("rumesh", "pw123");

        // Analyze
        assertEquals(Outcome.LOGGED_IN, result.outcome());
        assertEquals("helper", result.response().role());
        verify(userRepository, never()).create(argThat(user -> user.username().equals("rumesh")));
    }

    // By: Rumesh Gus
    @Test
    public void login_wrongPassword_rejected() {
        // Setup
        givenAccount("rumesh", "pw123");

        // Invoke
        LoginResult result = authService.login("rumesh", "wrong");

        // Analyze
        assertEquals(Outcome.WRONG_PASSWORD, result.outcome());
        assertNull(result.response());
    }

    // By: Rumesh Gus
    @Test
    public void login_adminCorrectPassword_isManager() {
        // Setup
        givenAccount("admin", ADMIN_PASSWORD);

        // Invoke
        LoginResult result = authService.login("admin", ADMIN_PASSWORD);

        // Analyze
        assertEquals(Outcome.LOGGED_IN, result.outcome());
        assertEquals("manager", result.response().role());
    }

    // By: Rumesh Gus
    @Test
    public void login_adminWrongPassword_rejected() {
        // Setup
        givenAccount("admin", ADMIN_PASSWORD);

        // Invoke & Analyze
        assertEquals(Outcome.WRONG_PASSWORD, authService.login("admin", "guess").outcome());
    }

    // By: Rumesh Gus
    @Test
    public void login_blankUsername_missingFields() {
        // Invoke & Analyze
        assertEquals(Outcome.MISSING_FIELDS, authService.login("", "pw123").outcome());
        assertEquals(Outcome.MISSING_FIELDS, authService.login("   ", "pw123").outcome());
        assertEquals(Outcome.MISSING_FIELDS, authService.login(null, "pw123").outcome());
    }

    // By: Rumesh Gus
    @Test
    public void login_blankPassword_missingFields() {
        // Invoke & Analyze
        assertEquals(Outcome.MISSING_FIELDS, authService.login("rumesh", "").outcome());
        assertEquals(Outcome.MISSING_FIELDS, authService.login("rumesh", null).outcome());
    }

    // By: Rumesh Gus
    @Test
    public void login_usernameWithSpaces_trimmed() {
        // Setup
        givenAccount("admin", ADMIN_PASSWORD);

        // Invoke
        LoginResult result = authService.login("  admin  ", ADMIN_PASSWORD);

        // Analyze
        assertEquals("admin", result.response().username());
        assertEquals("manager", result.response().role());
    }

    // By: Rumesh Gus
    @Test
    public void login_twice_differentTokens() {
        // Setup
        givenAccount("rumesh", "pw123");

        // Invoke
        String first = authService.login("rumesh", "pw123").response().token();
        String second = authService.login("rumesh", "pw123").response().token();

        // Analyze
        assertNotEquals(first, second);
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_validToken_returnsUsername() {
        // Setup
        String token = authService.login("rumesh", "pw123").response().token();

        // Invoke & Analyze
        assertEquals(Optional.of("rumesh"), authService.getUsername(token));
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_fakeToken_empty() {
        // Invoke & Analyze
        assertTrue(authService.getUsername("not-a-real-token").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void getUsername_nullToken_empty() {
        // Invoke & Analyze
        assertTrue(authService.getUsername(null).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void logout_validToken_tokenBlocked() {
        // Setup
        String token = authService.login("rumesh", "pw123").response().token();

        // Invoke
        boolean result = authService.logout(token);

        // Analyze
        assertTrue(result);
        assertTrue(authService.getUsername(token).isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void logout_sameTokenTwice_secondFalse() {
        // Setup
        String token = authService.login("rumesh", "pw123").response().token();
        authService.logout(token);

        // Invoke & Analyze
        assertFalse(authService.logout(token));
    }

    // By: Rumesh Gus
    @Test
    public void logout_oneToken_otherTokenStillWorks() {
        // Setup
        givenAccount("rumesh", "pw123");
        String laptop = authService.login("rumesh", "pw123").response().token();
        String phone = authService.login("rumesh", "pw123").response().token();

        // Invoke
        authService.logout(laptop);

        // Analyze
        assertTrue(authService.getUsername(laptop).isEmpty());
        assertEquals(Optional.of("rumesh"), authService.getUsername(phone));
    }

    // By: Rumesh Gus
    @Test
    public void logout_fakeToken_false() {
        // Invoke & Analyze
        assertFalse(authService.logout("not-a-real-token"));
    }

    // By: Rumesh Gus
    @Test
    public void logout_nullToken_false() {
        // Invoke & Analyze
        assertFalse(authService.logout(null));
    }
        // By: Ethan Wilson
    @Test
    public void changePassword_validUser_updated() {
        // Setup
        givenAccount("ethan", "oldpw123");
        when(userRepository.update(any(User.class))).thenReturn(true);

        // Invoke
        boolean result = authService.changePassword("ethan", "newpw123");

        // Analyze
        assertTrue(result);
        verify(userRepository).update(argThat(user ->
                user.username().equals("ethan")
                && !user.passwordHash().equals("newpw123")
                && passwordHasher.matches("newpw123",
                        user.salt(), user.passwordHash())));
    }

    // By: Ethan Wilson
    @Test
    public void changePassword_invalidUsername_false() {
        // Invoke
        boolean result = authService.changePassword("unknown", "newpw123");

        // Analyze
        assertFalse(result);
        verify(userRepository, never()).update(any(User.class));
    }

    // By: Ethan Wilson
    @Test
    public void changePassword_blankPassword_false() {
        // Invoke
        boolean result = authService.changePassword("ethan", "");

        // Analyze
        assertFalse(result);
        verify(userRepository, never()).update(any(User.class));
    }

    // By: Ethan Wilson
    @Test
    public void changePassword_admin_false() {
        // Invoke
        boolean result = authService.changePassword("admin", "newpw123");

        // Analyze
        assertFalse(result);
        verify(userRepository, never()).update(any(User.class));
    }

    // By: Ethan Wilson
    @Test
    public void changePassword_updateFails_false() {
        // Setup
        givenAccount("ethan", "oldpw123");
        when(userRepository.update(any(User.class))).thenReturn(false);

        // Invoke
        boolean result = authService.changePassword("ethan", "newpw123");

        // Analyze
        assertFalse(result);
    }
}
