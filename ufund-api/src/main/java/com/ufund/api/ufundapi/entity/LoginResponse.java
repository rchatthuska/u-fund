package com.ufund.api.ufundapi.entity;

/**
 * The body the API send back after a successful login
 * 
 * @param token    the session token the UI sends back as "Authorization: Bearer
 *                 token"
 * @param role     "manager" for the admin, "helper" for everyone else
 * @param username the name of the logged in user
 * 
 * @author Team 1A
 * 
 */
public record LoginResponse(String token, String role, String username) {

}
