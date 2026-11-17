package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.service.DonationService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * Handles REST API requests for helpers who donate to needs.
 * 
 * @author Team 1A
 */
@RestController
@RequestMapping("/cupboard")
public class NeedHelpersController {

    private final NeedService needService;
    private final DonationService donationService;

    /**
     * Creates the need helpers controller.
     * 
     * @param needService     service used to check the need exists
     * @param donationService service used to get the donations
     */
    public NeedHelpersController(NeedService needService, DonationService donationService) {
        this.needService = needService;
        this.donationService = donationService;
    }

    /**
     * Gets total each helper has donated to a need.
     * 
     * @param needId ID of need
     * @return 200 with map of donations or empty if no donations, 404 if need does
     *         not exist
     */
    @GetMapping(value = "/{needId}/helpers", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Double>> getHelpers(@PathVariable long needId) {
        needService.get(needId).orElseThrow(() -> new NotFoundException("Need not found"));

        return ResponseEntity.ok(donationService.getHelpers(needId));
    }

}
