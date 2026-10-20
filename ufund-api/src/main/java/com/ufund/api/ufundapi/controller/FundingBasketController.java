package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.FundingBasketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/basket")
public class FundingBasketController {

    private final FundingBasketService fundingBasketService;

    public FundingBasketController(FundingBasketService fundingBasketService) {
        this.fundingBasketService = fundingBasketService;
    }

    @DeleteMapping("/{needId}")
    public ResponseEntity<?> remove(@PathVariable long needId) {
        if (needId <= 0) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        boolean removed = fundingBasketService.removeNeed(1, needId);

        return removed
                ? new ResponseEntity<>(HttpStatus.OK)
                : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping(params = "need")
    public ResponseEntity<List<Need>> search(@RequestParam String need) {
        if (need == null || need.trim().isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        List<Need> results = fundingBasketService.searchBasket(1, need);
        return new ResponseEntity<>(results, HttpStatus.OK);
    }
}
