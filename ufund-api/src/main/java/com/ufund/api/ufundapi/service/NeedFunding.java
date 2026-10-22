package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.entity.VolunteerNeed;

/**
 * Works out how much of a need is still needed and applies funding to it,
 * for every kind of need. Amounts are items for physical needs, dollars
 * for monetary needs and hours for volunteer needs.
 *
 * @author Team 1A
 */
final class NeedFunding {

    // Allowed rounding error when comparing dollar amounts
    static final double EPSILON = 1e-9;

    private NeedFunding() {
    }

    /**
     * Gets how much is still needed before the need is fulfilled.
     *
     * @param need the need to check
     * @return the items, dollars or hours still needed (0 if fulfilled)
     */
    static double remaining(Need need) {
        if (need instanceof PhysicalNeed n) {
            return Math.max(0, n.getQuantityRequired() - n.getQuantityProvided());
        }
        if (need instanceof MonetaryNeed n) {
            return Math.max(0, n.getTargetAmount() - n.getAmountFunded());
        }
        if (need instanceof VolunteerNeed n) {
            return Math.max(0, n.getHoursRequired() - n.getHoursPledged());
        }
        throw new IllegalArgumentException("Unsupported need type: " + need.getName());
    }

    /**
     * Checks if an amount is allowed for this kind of need.
     * Items and hours must be whole numbers, dollars can have cents.
     *
     * @param need   the need being funded
     * @param amount the amount to check
     * @return true if the amount can be used for this need
     */
    static boolean isValidAmount(Need need, double amount) {
        if (need instanceof MonetaryNeed) {
            return true;
        }
        return amount == Math.rint(amount);
    }

    /**
     * Creates a copy of a need with the amount added to its funding.
     *
     * @param need   the need being funded
     * @param amount the items, dollars or hours being given
     * @return a new version of the need with the funding added
     */
    static Need fundedCopy(Need need, double amount) {
        if (need instanceof PhysicalNeed n) {
            return new PhysicalNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getQuantityRequired(),
                    n.getQuantityProvided() + (int) Math.round(amount),
                    n.getUnitPrice());
        }
        if (need instanceof MonetaryNeed n) {
            // Never go over the target because of rounding
            return new MonetaryNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getTargetAmount(),
                    Math.min(n.getTargetAmount(), n.getAmountFunded() + amount));
        }
        if (need instanceof VolunteerNeed n) {
            return new VolunteerNeed(
                    n.getId(), n.getName(), n.getDescription(),
                    n.getHoursRequired(),
                    n.getHoursPledged() + (int) Math.round(amount));
        }
        throw new IllegalArgumentException("Unsupported need type: " + need.getName());
    }

    /**
     * Writes an amount the way a user would read it, e.g. "10", "$12.50" or "5
     * hours".
     *
     * @param need   the need the amount is for
     * @param amount the amount to describe
     * @return the amount as text
     */
    static String describe(Need need, double amount) {
        if (need instanceof MonetaryNeed) {
            return String.format("$%.2f", amount);
        }
        if (need instanceof VolunteerNeed) {
            long hours = Math.round(amount);
            return hours == 1 ? "1 hour" : hours + " hours";
        }
        return String.valueOf(Math.round(amount));
    }
}
