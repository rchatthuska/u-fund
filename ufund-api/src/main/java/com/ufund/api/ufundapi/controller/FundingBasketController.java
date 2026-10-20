package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/basket")
public class FundingBasketController {

    private final FundingBasketRepository fundingBasketRepository;
    private final NeedRepository needRepository;

    public FundingBasketController(FundingBasketRepository fundingBasketRepository,
                                   NeedRepository needRepository) {
        this.fundingBasketRepository = fundingBasketRepository;
        this.needRepository = needRepository;
    }

    @DeleteMapping("/{needId}")
    public ResponseEntity<?> removeNeed(@PathVariable long needId) {
        try {
            // 400: invalid needId (negative or zero)
            if (needId <= 0) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            // Check if need exists
            var needOpt = needRepository.findById(needId);

            if (needOpt.isEmpty()) {
                // Edge case: invalid need but still in basket → remove it
                if (fundingBasketRepository.contains(1, needId)) { // helperId=1 placeholder
                    fundingBasketRepository.remove(1, needId);
                    return new ResponseEntity<>(HttpStatus.OK);
                }
                // Otherwise invalid need
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // Valid need but not in basket
            if (!fundingBasketRepository.contains(1, needId)) { // helperId=1 placeholder
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            // Remove need
            fundingBasketRepository.remove(1, needId);
            return new ResponseEntity<>(HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(params = "need")
    public ResponseEntity<List<Need>> searchBasket(@RequestParam String need) {
        try {
            // 400: invalid query
            if (need == null || need.trim().isEmpty()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }

            // Get basket IDs
            List<Long> basketIds = fundingBasketRepository.getBasket(1); // helperId=1 placeholder

            // Convert IDs → Need objects
            List<Need> basketNeeds = basketIds.stream()
                    .map(id -> needRepository.findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .toList();

            // Case-insensitive search
            String query = need.toLowerCase();

            List<Need> results = basketNeeds.stream()
                    .filter(n -> n.getName().toLowerCase().contains(query))
                    .toList();

            return new ResponseEntity<>(results, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
