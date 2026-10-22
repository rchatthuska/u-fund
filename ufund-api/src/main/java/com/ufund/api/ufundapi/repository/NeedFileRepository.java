package com.ufund.api.ufundapi.repository;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.Need;

import tools.jackson.databind.ObjectMapper;

/**
 * Implements the functionality for JSON file-based persistence for Needs
 * <p>
 * {@literal @}Repository Spring annotation instantiates a single instance of
 * this
 * class and injects the instance into other classes as needed
 *
 * @author Team 1A
 */
@Repository
public class NeedFileRepository implements NeedRepository {

    /**
     * Provides a local cache of need objects so that we don't need to read from
     * the file for each GET request
     */
    private final Map<Long, Need> needs;

    /**
     * Provides conversion between Need objects and JSON text format written to the
     * file
     */
    private final ObjectMapper objectMapper;

    /**
     * Path to the file containing need data
     */
    private final Path path;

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
    public NeedFileRepository(@Value("${ufund.file}") String filename, ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.needs = load();
        this.nextId = needs.keySet().stream()
                .max(Long::compareTo)
                .orElse(-1L)
                + 1L;
    }

    /**
     * Loads {@linkplain Need needs} from the JSON file into the map.
     * <p>
     * Need is abstract, so the file must include a "type" field on each object
     * (e.g. "physical") for Jackson to know which subclass to build; see the
     * {@code @JsonSubTypes} annotation on {@link Need}.
     * <p>
     */
    private Map<Long, Need> load() {
        List<Need> list = objectMapper.readerForListOf(Need.class).readValue(path);
        return list.stream().collect(Collectors.toMap(n -> n.getId(), n -> n));
    }

    /**
     * Saves the {@linkplain Need needs} from the map into the file as an array of
     * JSON objects
     * <p>
     */
    private void save() {
        tools.jackson.databind.type.CollectionType listType = objectMapper.getTypeFactory()
                .constructCollectionType(List.class, Need.class);
        List<Need> list = new ArrayList<>(needs.values());
        objectMapper.writerFor(listType).writeValue(path, list);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Need create(Need need) {
        need.setId(nextId());
        needs.put(need.getId(), need);
        save();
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
    public Optional<Need> findById(long id) {
        return Optional.ofNullable(needs.get(id));
    }

    /**
     * {@inheritDoc}
     * <p>
     */
    @Override
    public List<Need> findAll() {
        // Creates a list to hold all needs in the cupboard
        List<Need> allNeeds = new ArrayList<>();

        // Adds each stored need to the list
        for (Need need : needs.values()) {
            allNeeds.add(need);
        }

        // Returns all needs, or an empty list if there are none
        return allNeeds;
    }

    /**
     * {@inheritDoc}
     * <p>
     */
    @Override
    public Optional<Need> findByName(String name) {
        return needs.values().stream().filter(n -> n.getName().equalsIgnoreCase(name)).findFirst();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Need> findByNameContaining(String text) {
        return needs.values().stream().filter(str -> str.getName().toLowerCase().contains(text.toLowerCase())).toList();
    }

    /**
     * {@inheritDoc}
     * <p>
     */
    @Override
    public Need update(long id, Need need) {
        Optional<Need> found = findById(id);

        // need cannot be updated, doesnt exist, 404
        if (found.isEmpty()) {
            return null;
        }

        // need mismatch, 400
        Need existingNeed = found.get();
        if (!existingNeed.getClass().equals(need.getClass())) { //
            throw new IllegalArgumentException("Cannot mix different needs");
        }

        // need exists and correct type, update
        need.setId(id);
        needs.put(id, need);
        save();
        return need;

    }

    /**
     * * {@inheritDoc}
     */
    @Override
    public void delete(long id) {
        needs.remove(id);
        save();
    }

    /**
     * Updates multiple needs and saves the changes to the cupboard.
     *
     * @param updatedNeeds list of needs being updated
     */
    @Override
    public synchronized void updateAllAtomically(List<Need> updatedNeeds) {
        // Keep a copy of the original needs in case saving fails
        Map<Long, Need> original = new HashMap<>(needs);
        Map<Long, Need> proposed = new HashMap<>(needs);
        Set<Long> seen = new HashSet<>();

        // Check all updated needs before saving anything
        for (Need updated : updatedNeeds) {
            if (updated == null) {
                throw new IllegalArgumentException("Invalid need");
            }

            long id = updated.getId();

            // Make sure the same need is not updated twice
            if (!seen.add(id)) {
                throw new IllegalArgumentException("Duplicate need: " + id);
            }

            Need existing = proposed.get(id);

            // Make sure the need exists
            if (existing == null) {
                throw new IllegalArgumentException("Need not found: " + id);
            }

            // Make sure the need type matches
            if (!existing.getClass().equals(updated.getClass())) {
                throw new IllegalArgumentException("Incorrect need type: " + id);
            }

            // Do not update needs that are already fulfilled
            if (existing.isFulfilled()) {
                throw new IllegalArgumentException("Already fulfilled: " + id);
            }

            proposed.put(id, updated);
        }

        Path temporary = null;

        try {
            // Create a temporary file for the updated needs
            Path parent = path.toAbsolutePath().getParent();
            temporary = Files.createTempFile(parent, "needs-", ".json");

            // Save the updated needs to the temporary file
            // Use List<Need> so the "type" of each need is saved too
            var listType = objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, Need.class);
            objectMapper.writerFor(listType)
                    .writeValue(temporary, new ArrayList<>(proposed.values()));

            // Replace the original file with the updated file
            try {
                Files.move(temporary, path,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path,
                        StandardCopyOption.REPLACE_EXISTING);
            }

            // Update the needs stored in memory
            needs.clear();
            needs.putAll(proposed);

        } catch (Exception e) {
            // Restore the original needs if saving fails
            needs.clear();
            needs.putAll(original);
            throw new RuntimeException("Failed to update checkout needs", e);

        } finally {
            // Delete the temporary file if it still exists
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (Exception ignored) {
                }
            }
        }
    }

}
