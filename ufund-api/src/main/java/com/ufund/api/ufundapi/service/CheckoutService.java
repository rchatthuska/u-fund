
package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
     * Checks out all needs in a helper's basket, giving each need the
     * amount the helper chose. If any need cannot take its amount
     * (for example someone else funded it first), nothing is changed.
     *
     * @param username ID of the helper checking out
     * @return SUCCESS if funded, or EMPTY if the basket has no needs
     */
    public synchronized Result checkout(String username) {
        // Get a copy of the helper's basket
        List<Long> basketIds = new ArrayList<>(baskets.getBasket(username));
        Map<Long, Double> amounts = baskets.getAmounts(username);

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
                throw new UnfundableException(need.getName()
                        + " is already fully funded. Remove it from your basket and try again.");
            }

            // Do not give more than the need still requires
            double amount = amounts.getOrDefault(id, 0.0);
            double remaining = NeedFunding.remaining(need);
            if (amount <= 0) {
                throw new UnfundableException("No amount chosen for " + need.getName());
            }
            if (amount > remaining + NeedFunding.EPSILON) {
                throw new UnfundableException("Only " + NeedFunding.describe(need, remaining)
                        + " more needed for " + need.getName() + ", but your basket has "
                        + NeedFunding.describe(need, amount) + ". Update your basket and try again.");
            }

            // Create the updated version of the need
            updatedNeeds.add(NeedFunding.fundedCopy(need, amount));
        }

        // Save all updated needs together
        needs.updateAllAtomically(updatedNeeds);

        // Empty the basket after the needs are saved
        baskets.clear(username);

        return Result.SUCCESS;
    }
}
