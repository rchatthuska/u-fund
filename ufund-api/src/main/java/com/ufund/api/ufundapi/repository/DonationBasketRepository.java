package com.ufund.api.ufundapi.repository;

import java.util.List;

public interface DonationBasketRepository {
    /**
     * Gets all donation objects of specific need based on need id.
     *
     * @param needId ID of the need
     * @return list of Donation objects in the basket
     */
    List<Long> getDonation(int needId);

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
     * Removes all Donation objects from a helper's basket.
     *
     * @param needId ID of need
     */
    void clear(int needId);
}
