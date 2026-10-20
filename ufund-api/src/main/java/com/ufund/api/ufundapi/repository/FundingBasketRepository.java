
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
     * @param helperId ID of the helper
     * @return list of need IDs in the basket
     */
    List<Long> getBasket(long helperId);

    /**
     * Checks if a need is already in the basket.
     *
     * @param helperId ID of the helper
     * @param needId ID of the need
     * @return true if the need is in the basket
     */
    boolean contains(long helperId, long needId);

    /**
     * Adds a need to the helper's basket.
     *
     * @param helperId ID of the helper
     * @param needId ID of the need being added
     */
    void add(long helperId, long needId);

    /**
     * Removes a need from the helper's basket.
     *
     * @param helperId ID of the helper
     * @param needId ID of the need being removed
     * @return true if the need was removed, false otherwise
     */
    boolean remove(long helperId, long needId);

    /**
     * Removes all needs from a helper's basket.
     *
     * @param helperId ID of the helper
     */
    void clear(long helperId);
}
