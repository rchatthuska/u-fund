package com.ufund.api.ufundapi.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.entity.BasketRequest;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.FundingBasketService;

@RestController
@RequestMapping("/basket")
public class FundingBasketController {

    private final FundingBasketService fundingBasketService;
    private final AuthService authService;

    public FundingBasketController(FundingBasketService fundingBasketService,
                                   AuthService authService) {
        this.fundingBasketService = fundingBasketService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<Need>> get(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String username = requireHelper(authorization);
        return ResponseEntity.ok(fundingBasketService.getBasket(username));
    }

    /**
     * Gets how much the helper wants to give to each need in their basket.
     */
    @GetMapping("/amounts")
    public ResponseEntity<Map<Long, Double>> amounts(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        String username = requireHelper(authorization);
        return ResponseEntity.ok(fundingBasketService.getAmounts(username));
    }

    /**
     * Adds a need to the helper's basket, or adds more to it if it is already there.
     */
    @PostMapping("/{needId}")
    public ResponseEntity<Need> add(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable long needId,
            @RequestBody(required = false) BasketRequest request) {
        String username = requireHelper(authorization);

        Double amount = request == null ? null : request.amount();
        Need added = fundingBasketService.addNeed(username, needId, amount)
                .orElseThrow(() -> new NotFoundException("Need not found"));

        return ResponseEntity.ok(added);
    }

    @DeleteMapping("/{needId}")
    public ResponseEntity<Void> remove(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable long needId) {
        String username = requireHelper(authorization);

        if (needId <= 0) {
            throw new BadRequestException("Invalid need id");
        }

        if (!fundingBasketService.removeNeed(username, needId)) {
            throw new NotFoundException("Need is not in your basket");
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping(params = "name")
    public ResponseEntity<List<Need>> search(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("name") String need) {
        String username = requireHelper(authorization);

        if (need == null || need.trim().isEmpty()) {
            throw new BadRequestException("Search text is required");
        }

        return ResponseEntity.ok(fundingBasketService.searchBasket(username, need));
    }

    /**
     * Finds the helper who sent the request. Throws UnauthorizedException if the
     * caller is not logged in as a helper.
     */
    private String requireHelper(String authorization) {
        String token = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            token = authorization.substring(7).trim();
        }

        var username = authService.getUsername(token);
        if (username.isEmpty()
                || !AuthService.HELPER_ROLE.equals(authService.getRole(username.get()))) {
            throw new UnauthorizedException("Helper login required");
        }

        return username.get();
    }
}
