package com.ufund.api.ufundapi.repository;

import java.util.List;
import com.ufund.api.ufundapi.entity.Donation;

public interface DonationRepository {
    
    /**
     * Gets all donation objects of specific need based on need id.
     *
     * @param needId ID of the need
     * @return list of Donation objects in the basket, empty list if no donations
     */
    List<Donation> findByNeedId(long needId);

    /**
     * Saves donations to needs.
     *
     * @param Donation donation to track on needs
     */
    void add(Donation donation);

}
