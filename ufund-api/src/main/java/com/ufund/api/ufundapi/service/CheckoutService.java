
package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.*;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles checking out a helper's funding basket
 * and updating the needs in the cupboard.
 *
 * @author Team 1A
 */
@Service
public class CheckoutService {

    // Possible results of checking out
    public enum Result {
        SUCCESS, EMPTY
    }

    /**
     * Error used when a need in the basket cannot be funded.
     */
    public static class UnfundableException extends RuntimeException {
        public UnfundableException(String message) {
            super(message);
        }
    }

    private final FundingBasketRepository baskets;
    private final NeedRepository needs;

    /**
     * Creates the checkout service with the basket and need repositories.
     *
     * @param baskets repository containing helper baskets
     * @param needs repository containing cupboard needs
     */
    public CheckoutService(FundingBasketRepository baskets,
                           NeedRepository needs) {
        this.baskets = baskets;
        this.needs = needs;
    }

    /**
     * Checks out all needs in a helper's basket.
     *
     * @param username ID of the helper checking out
     * @return SUCCESS if funded, or EMPTY if the basket has no needs
     */
    public synchronized Result checkout(String username) {
        // Get a copy of the helper's basket
        List<Long> basketIds = new ArrayList<>(baskets.getBasket(username));

        // Return if there is nothing to check out
        if (basketIds.isEmpty()) {
            return Result.EMPTY;
        }

        List<Need> updatedNeeds = new ArrayList<>();
        Set<Long> seen = new HashSet<>();

        // Check each need before making any changes
        for (long id : basketIds) {
            if (!seen.add(id)) {
                throw new UnfundableException("Duplicate need: " + id);
            }

            // Find the need in the cupboard
            Need need = needs.findById(id)
                    .orElseThrow(() ->
                            new UnfundableException("Need not found: " + id));

            // Do not allow needs that are already fulfilled
            if (need.isFulfilled()) {
                throw new UnfundableException("Need already fulfilled: " + id);
            }

            // Create the updated version of the need
            updatedNeeds.add(fullyFundedCopy(need));
        }

        // Save all updated needs together
        needs.updateAllAtomically(updatedNeeds);

        // Empty the basket after the needs are saved
        baskets.clear(username);

        return Result.SUCCESS;
    }

    /**
     * Creates a copy of a need with its funding completed.
     *
     * @param need the need being funded
     * @return a new version of the fully funded need
     */
    private Need fullyFundedCopy(Need need) {
        // Fully provide the required physical quantity
        if (need instanceof PhysicalNeed n) {
            return new PhysicalNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getQuantityRequired(),
                    n.getQuantityRequired(),
                    n.getUnitPrice());
        }

        // Fully fund the required monetary amount
        if (need instanceof MonetaryNeed n) {
            return new MonetaryNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getTargetAmount(),
                    n.getTargetAmount());
        }

        // Fully pledge the required volunteer hours
        if (need instanceof VolunteerNeed n) {
            return new VolunteerNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getHoursRequired(),
                    n.getHoursRequired());
        }

        // Reject need types that are not supported
        throw new UnfundableException(
                "Unsupported need type: " + need.getId());
    }
}
