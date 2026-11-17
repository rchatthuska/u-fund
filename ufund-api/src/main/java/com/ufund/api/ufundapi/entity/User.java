package com.ufund.api.ufundapi.entity;

/**
 *
 * 
 * @param username     the name the user logs in with
 * @param passwordHash the hashpassord
 * @param salt         random value mixed into the hash so equal passwords
 *                     do not produce equal hashes
 *
 * @author Team 1A
 */

public record User(String username, String passwordHash, String salt) {
}
