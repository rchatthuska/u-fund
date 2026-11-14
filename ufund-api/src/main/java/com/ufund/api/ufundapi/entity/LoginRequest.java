package com.ufund.api.ufundapi.entity;

/**
 * The body the UI sends to POST /login
 *
 * @param username the name the user typed in the login modal
 * @param password the password the user typed (checked against the saved hash)
 *
 * @author Team 1A
 */
public record LoginRequest(String username, String password) {
}
