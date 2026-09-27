package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

/**
 * Represents a need for physical items that helpers buy, tracked as a
 * quantity required, the quantity already provided and the price of one item
 *
 * @author Dylan Masters
 */
public class PhysicalNeed extends Need {

    // will be ignored in serialization / deserialization as static variables don't belong to instances
    private static final String STRING_FORMAT = "PhysicalNeed [id=%d, name=%s, provided=%d/%d]";

    @JsonProperty("quantityRequired")
    private int quantityRequired;

    @JsonProperty("quantityProvided")
    private int quantityProvided;

    @JsonProperty("unitPrice")
    private double unitPrice;

    /**
     * Create a physical need with the given values
     *
     * @param id               The id of the need
     * @param name             The name of the need
     * @param description      The description of the items needed
     * @param quantityRequired The total number of items being requested
     * @param quantityProvided The number of items already provided
     * @param unitPrice        The price of a single item
     */
    public PhysicalNeed(Long id, String name, String description,
                        int quantityRequired, int quantityProvided, double unitPrice) {
        super(id, name, description);
        this.quantityRequired = quantityRequired;
        this.quantityProvided = quantityProvided;
        this.unitPrice = unitPrice;
    }

    /**
     * Retrieves the total number of items being requested
     *
     * @return The quantity required
     */
    public int getQuantityRequired() {
        return quantityRequired;
    }

    /**
     * Sets the total number of items being requested
     *
     * @param quantityRequired The quantity required
     */
    public void setQuantityRequired(int quantityRequired) {
        this.quantityRequired = quantityRequired;
    }

    /**
     * Retrieves the number of items already provided
     *
     * @return The quantity provided
     */
    public int getQuantityProvided() {
        return quantityProvided;
    }

    /**
     * Sets the number of items already provided
     *
     * @param quantityProvided The quantity provided
     */
    public void setQuantityProvided(int quantityProvided) {
        this.quantityProvided = quantityProvided;
    }

    /**
     * Retrieves the price of a single item
     *
     * @return The unit price
     */
    public double getUnitPrice() {
        return unitPrice;
    }

    /**
     * Sets the price of a single item
     *
     * @param unitPrice The unit price
     */
    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A physical need is fulfilled once the provided quantity reaches the requirement.
     */
    @Override
    public boolean isFulfilled() {
        return quantityProvided >= quantityRequired;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (!super.equals(o))
            return false;
        PhysicalNeed that = (PhysicalNeed) o;
        return quantityRequired == that.quantityRequired
                && quantityProvided == that.quantityProvided
                && Double.compare(unitPrice, that.unitPrice) == 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), quantityRequired, quantityProvided, unitPrice);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, getId(), getName(), quantityProvided, quantityRequired);
    }

}
