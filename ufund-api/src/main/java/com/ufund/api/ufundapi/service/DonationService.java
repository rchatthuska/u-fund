package com.ufund.api.ufundapi.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ufund.api.ufundapi.entity.Donation;
import com.ufund.api.ufundapi.repository.DonationRepository;

/**
 * Contains business logic behind who has donated to need.
 *
 * @author Team 1A
 */

@Service
public class DonationService {
    
    private final static Logger logger = LoggerFactory.getLogger(DonationService.class);

    private final DonationRepository donationRepository;

    /**
     * Creates a service to handle business logic for donations
     *
     * @param donationRepository repository containing donations
     */
    public DonationService(DonationRepository donationRepository) {
        this.donationRepository = donationRepository;
    }

    /**
     * Get donations contributed to need
     * @param needId ID of need
     * @return list of donations, empty list if no donations exists
     */
    public List<Donation> getHelpers(long needId){
        List<Donation> donations = donationRepository.findByNeedId(needId);
        
        logger.info("Donations found for need {}: {}", needId, donations);

        return donations;
    }
    
}
