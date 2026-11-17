package com.ufund.api.ufundapi.entity;

/**
 * Holds the information needed to change a user's password.
 *
 * @param username the account username
 * @param password the new password
 */
public record ForgotPasswordRequest(String username, String password) {
}
