package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Map;

/**
 * Defines the operations used to manage a helper's funding basket.
 * Each need in a basket has an amount: how many items, dollars or
 * hours the helper wants to give to that need.
 *
 * @author Team 1A
 */
public interface FundingBasketRepository {

    /**
     * Gets all need IDs in a helper's basket.
     *
     * @param username ID of the helper
     * @return list of need IDs in the basket
     */
    List<Long> getBasket(String username);

    /**
     * Gets the amount the helper wants to give to each need in their basket.
     *
     * @param username ID of the helper
     * @return map of need ID to amount, in the order the needs were added
     */
    Map<Long, Double> getAmounts(String username);

    /**
     * Checks if a need is already in the basket.
     *
     * @param username ID of the helper
     * @param needId   ID of the need
     * @return true if the need is in the basket
     */
    boolean contains(String username, long needId);

    /**
     * Puts a need in the helper's basket with the given amount.
     * If the need is already in the basket, its amount is replaced.
     *
     * @param username ID of the helper
     * @param needId   ID of the need being added
     * @param amount   how much the helper wants to give to the need
     */
    void add(String username, long needId, double amount);

    /**
     * Removes a need from the helper's basket.
     *
     * @param username ID of the helper
     * @param needId   ID of the need being removed
     * @return true if the need was removed, false otherwise
     */
    boolean remove(String username, long needId);

    /**
     * Removes all needs from a helper's basket.
     *
     * @param username ID of the helper
     */
    void clear(String username);
}
