package com.ufund.api.ufundapi.entity;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a need that is met with money, tracked as a target amount and
 * the amount funded so far
 *
 * @author Team 1A
 */
public class MonetaryNeed extends Need {

    // will be ignored in serialization / deserialization as static variables don't
    // belong to instances
    private static final String STRING_FORMAT = "MonetaryNeed [id=%d, name=%s, funded=%.2f/%.2f]";

    @JsonProperty("targetAmount")
    private double targetAmount;

    @JsonProperty("amountFunded")
    private double amountFunded;

    /**
     * Create a monetary need with the given values
     *
     * @param id           The id of the need
     * @param name         The name of the need
     * @param description  The description of the need
     * @param targetAmount The total amount being requested
     * @param amountFunded The amount contributed so far
     */
    public MonetaryNeed(Long id, String name, String description, double targetAmount, double amountFunded) {
        super(id, name, description);
        this.targetAmount = targetAmount;
        this.amountFunded = amountFunded;
    }

    /**
     * Retrieves the total amount being requested
     *
     * @return The target amount
     */
    public double getTargetAmount() {
        return targetAmount;
    }

    /**
     * Sets the total amount being requested
     *
     * @param targetAmount The target amount
     */
    public void setTargetAmount(double targetAmount) {
        this.targetAmount = targetAmount;
    }

    /**
     * Retrieves the amount contributed so far
     *
     * @return The amount funded
     */
    public double getAmountFunded() {
        return amountFunded;
    }

    /**
     * Sets the amount contributed so far
     *
     * @param amountFunded The amount funded
     */
    public void setAmountFunded(double amountFunded) {
        this.amountFunded = amountFunded;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A monetary need is fulfilled once funding reaches the target.
     */
    @Override
    public boolean isFulfilled() {
        return amountFunded >= targetAmount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (!super.equals(o))
            return false;
        MonetaryNeed that = (MonetaryNeed) o;
        return Double.compare(targetAmount, that.targetAmount) == 0
                && Double.compare(amountFunded, that.amountFunded) == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), targetAmount, amountFunded);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, getId(), getName(), amountFunded, targetAmount);
    }

}
