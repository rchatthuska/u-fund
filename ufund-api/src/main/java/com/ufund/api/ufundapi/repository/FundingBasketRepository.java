
package com.ufund.api.ufundapi.repository;

import java.util.List;

/**
 * Defines the operations used to manage a helper's funding basket.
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
     * Checks if a need is already in the basket.
     *
     * @param username ID of the helper
     * @param needId ID of the need
     * @return true if the need is in the basket
     */
    boolean contains(String username, long needId);

    /**
     * Adds a need to the helper's basket.
     *
     * @param username ID of the helper
     * @param needId ID of the need being added
     */
    void add(String username, long needId);

    /**
     * Removes a need from the helper's basket.
     *
     * @param username ID of the helper
     * @param needId ID of the need being removed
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
