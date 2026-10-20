package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.*;
import java.util.*;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {
    public enum Result { SUCCESS, EMPTY, UNFUNDABLE }
    public static class UnfundableException extends RuntimeException {
        public UnfundableException(String message) { super(message); }
    }

    private final CheckoutBasketGateway baskets;
    private final CheckoutCupboardGateway cupboard;
    private final NeedService needs;

    public CheckoutService(CheckoutBasketGateway baskets, CheckoutCupboardGateway cupboard, NeedService needs) {
        this.baskets = baskets;
        this.cupboard = cupboard;
        this.needs = needs;
    }

    public Result checkout(String helperId) {
        List<CheckoutBasketGateway.Entry> entries = baskets.entries(helperId);
        if (entries.isEmpty()) return Result.EMPTY;

        // Validate everything before changing any stored need.
        Set<Long> seen = new HashSet<>();
        List<CheckoutCupboardGateway.Change> changes = new ArrayList<>();
        for (CheckoutBasketGateway.Entry entry : entries) {
            if (!seen.add(entry.needId())) throw new UnfundableException("Duplicate need: " + entry.needId());
            Need existing = needs.get(entry.needId())
                    .orElseThrow(() -> new UnfundableException("Need not found: " + entry.needId()));
            changes.add(new CheckoutCupboardGateway.Change(entry.needId(), fundedCopy(existing, entry.amount())));
        }
        cupboard.applyAtomically(changes);
        baskets.clear(helperId);
        return Result.SUCCESS;
    }

    private Need fundedCopy(Need need, double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || need.isFulfilled())
            throw new UnfundableException("Need cannot be funded: " + need.getId());
        if (need instanceof PhysicalNeed n) {
            if (amount != Math.rint(amount) || amount > n.getQuantityRequired() - n.getQuantityProvided())
                throw new UnfundableException("Invalid quantity for need: " + n.getId());
            return new PhysicalNeed(n.getId(), n.getName(), n.getDescription(), n.getQuantityRequired(),
                    n.getQuantityProvided() + (int) amount, n.getUnitPrice());
        }
        if (need instanceof MonetaryNeed n) {
            if (amount > n.getTargetAmount() - n.getAmountFunded() + 1e-9)
                throw new UnfundableException("Invalid amount for need: " + n.getId());
            return new MonetaryNeed(n.getId(), n.getName(), n.getDescription(), n.getTargetAmount(),
                    n.getAmountFunded() + amount);
        }
        if (need instanceof VolunteerNeed n) {
            if (amount != Math.rint(amount) || amount > n.getHoursRequired() - n.getHoursPledged())
                throw new UnfundableException("Invalid hours for need: " + n.getId());
            return new VolunteerNeed(n.getId(), n.getName(), n.getDescription(), n.getHoursRequired(),
                    n.getHoursPledged() + (int) amount);
        }
        throw new UnfundableException("Unsupported need type: " + need.getId());
    }
}
