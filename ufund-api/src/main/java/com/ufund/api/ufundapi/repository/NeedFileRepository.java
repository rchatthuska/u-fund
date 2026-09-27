package com.ufund.api.ufundapi.repository;

import java.util.*;

import com.ufund.api.ufundapi.entity.Need;
import org.springframework.stereotype.Repository;

/**
 * Implements the functionality for JSON file-based persistence for Needs
 * <p>
 * {@literal @}Repository Spring annotation instantiates a single instance of
 * this
 * class and injects the instance into other classes as needed
 *
 * @author Dylan Masters, Maksim Straus
 */
@Repository
public class NeedFileRepository implements NeedRepository {

    /**
     * Provides a local cache of need objects so that we don't need to read from
     * the file for each GET request
     */
    private final Map<Long, Need> needs;

    /**
     * The next id to assign to a new need
     */
    private long nextId;

    /**
     * Creates a Need File Repository used to access a data storage
     *
     * @param filename     Filename to read from and write to, injected from
     *                     application.properties
     * @param objectMapper Instance of a class providing serialization and
     *                     deserialization functionality
     */
    public NeedFileRepository() {
        this.needs = new HashMap<>();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Need create(Need need) {
        need.setId(nextId());
        needs.put(need.getId(), need);
        return need;
    }

    /**
     * Generates the next id for a new {@linkplain Need need}
     *
     * @return The next id
     */
    private long nextId() {
        return nextId++;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Need> findByName(String name) {
        return needs.values().stream()
                .filter(n -> n.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * * {@inheritDoc}
     */
    @Override
    public Optional<Need> findById(long id) {
        return Optional.ofNullable(needs.get(id));
    }
}
