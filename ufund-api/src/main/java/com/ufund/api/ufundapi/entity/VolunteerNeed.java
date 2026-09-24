package com.ufund.api.ufundapi.entity;
 
import com.fasterxml.jackson.annotation.JsonProperty;
 
import java.util.Objects;
 
/**
 * Represents a need that is met with volunteer time, tracked as hours
 * required and hours already pledged
 *
 * @author TDylan Masters
 */
public class VolunteerNeed extends Need {
 
    // will be ignored in serialization / deserialization as static variables don't belong to instances
    private static final String STRING_FORMAT = "VolunteerNeed [id=%d, name=%s, pledged=%d/%d hours]";
 
    @JsonProperty("hoursRequired")
    private int hoursRequired;
 
    @JsonProperty("hoursPledged")
    private int hoursPledged;
 
    /**
     * Create a volunteer need with the given values
     *
     * @param id            The id of the need
     * @param name          The name of the need
     * @param description   The description of the work to be done
     * @param hoursRequired The total volunteer hours being requested
     * @param hoursPledged  The hours already pledged
     */
    public VolunteerNeed(Long id, String name, String description, int hoursRequired, int hoursPledged) {
        super(id, name, description);
        this.hoursRequired = hoursRequired;
        this.hoursPledged = hoursPledged;
    }
 
    /**
     * Retrieves the total volunteer hours being requested
     *
     * @return The hours required
     */
    public int getHoursRequired() {
        return hoursRequired;
    }
 
    /**
     * Sets the total volunteer hours being requested
     *
     * @param hoursRequired The hours required
     */
    public void setHoursRequired(int hoursRequired) {
        this.hoursRequired = hoursRequired;
    }
 
    /**
     * Retrieves the hours pledged so far
     *
     * @return The hours pledged
     */
    public int getHoursPledged() {
        return hoursPledged;
    }
 
    /**
     * Sets the hours pledged so far
     *
     * @param hoursPledged The hours pledged
     */
    public void setHoursPledged(int hoursPledged) {
        this.hoursPledged = hoursPledged;
    }
 
    /**
     * {@inheritDoc}
     * <p>
     * A volunteer need is fulfilled once pledged hours reach the requirement.
     */
    @Override
    public boolean isFulfilled() {
        return hoursPledged >= hoursRequired;
    }
 
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (!super.equals(o))
            return false;
        VolunteerNeed that = (VolunteerNeed) o;
        return hoursRequired == that.hoursRequired && hoursPledged == that.hoursPledged;
    }
 
    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), hoursRequired, hoursPledged);
    }
 
    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, getId(), getName(), hoursPledged, hoursRequired);
    }
 
}
 
