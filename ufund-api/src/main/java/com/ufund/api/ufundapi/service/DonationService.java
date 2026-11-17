package com.ufund.api.ufundapi.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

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
     * Get total donations each helper has contributed to need
     * 
     * @param needId ID of need
     * @return Map of username to total donations, empty if no donations exists
     */
    public Map<String, Double> getHelpers(long needId) {
        Map<String, Double> totals = donationRepository.findByNeedId(needId).stream()
                .collect(Collectors.toMap(Donation::username, Donation::amount, Double::sum, LinkedHashMap::new));

        logger.info("Donations totals for need {}: {}", needId, totals);

        return totals;
    }

}
