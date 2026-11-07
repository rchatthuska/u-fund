package com.ufund.api.ufundapi.entity;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Represents a Need entity in the organization's cupboard.
 * <p>
 * This is the abstract base for every kind of need. It holds the fields all
 * needs share and leaves type-specific data and the definition of "fulfilled"
 * to its subclasses.
 *
 * @author Team 1A
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = MonetaryNeed.class, name = "monetary"),
        @JsonSubTypes.Type(value = VolunteerNeed.class, name = "volunteer"),
        @JsonSubTypes.Type(value = PhysicalNeed.class, name = "physical")
})
public abstract class Need {

    // will be ignored in serialization / deserialization as static variables don't
    // belong to instances
    private static final String STRING_FORMAT = "Need [id=%d, name=%s]";

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("headerImageUrl")
    private String headerImageUrl;

    /**
     * Create a need with the given id, name and description
     *
     * @param id          The id of the need
     * @param name        The name of the need
     * @param description The description of the need
     */
    protected Need(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /**
     * Retrieves the id of the need
     *
     * @return The id of the need
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the id of the need. Package-and-repository use only: the repository
     * assigns the real id when a need is created, and reuses it on update.
     *
     * @param id The id of the need
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retrieves the name of the need
     *
     * @return The name of the need
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the need - necessary for JSON object to Java object
     * deserialization
     *
     * @param name The name of the need
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrieves the description of the need
     *
     * @return The description of the need
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the need
     *
     * @param description The description of the need
     */
    public void setDescription(String description) {
        this.description = description;
    }

    public String getHeaderImageUrl() {
        return headerImageUrl;
    }

    public void setHeaderImageUrl(String headerImageUrl) {
        this.headerImageUrl = headerImageUrl;
    }

    /**
     * Tells whether this need has been fully met
     *
     * @return true if nothing more is needed, false otherwise
     */
    @JsonIgnore
    public abstract boolean isFulfilled();

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Need need = (Need) o;
        return Objects.equals(id, need.id)
                && Objects.equals(name, need.name)
                && Objects.equals(description, need.description)
                && Objects.equals(headerImageUrl, need.headerImageUrl);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, headerImageUrl);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, id, name);
    }

}
