package com.ufund.api.ufundapi.entity;

/**
 * The body the UI sends to POST /login
 *
 * @param needId   integer ID to track the need being fulfilled by helpers
 * @param username the name the user typed in the login modal
 * @param amount   the amount that has been fulfilled by the helper
 *
 * @author Team 1A
 */

public record Donation(long needId, String username, double amount) {

}
