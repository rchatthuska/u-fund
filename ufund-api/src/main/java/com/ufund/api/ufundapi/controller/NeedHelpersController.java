package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.entity.Donation;
import com.ufund.api.ufundapi.service.DonationService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * Handles REST API requests for helpers who donate to needs.
 * 
 * @author Team 1A
 */
@RestController 
@RequestMapping("/needs")
public class NeedHelpersController {
    
    private final NeedService needService;
    private final DonationService donationService;

    /**
     * Creates the need helpers controller.
     * 
     * @param needService service used to check the need exists
     * @param donationService service used to get the donations
     */
    public NeedHelpersController(NeedService needService, DonationService donationService){
        this.needService = needService;
        this.donationService = donationService;
    }

    /**
     * Gets the helpers who donated to need.
     * 
     * @param needId
     * @return 200 with donations or empty if no donations, 404 if not exists
     */
    @GetMapping(value = "/{needId}/helpers", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<Donation>> getHelpers(@PathVariable long needId){
        needService.get(needId).orElseThrow(() -> new NotFoundException("Need not found"));

        return ResponseEntity.ok(donationService.getHelpers(needId));
    }

}
