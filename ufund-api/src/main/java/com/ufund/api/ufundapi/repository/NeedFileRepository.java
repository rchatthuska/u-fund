package com.ufund.api.ufundapi.repository;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;

import com.ufund.api.ufundapi.entity.Need;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

/**
 * Implements the functionality for JSON file-based persistence for Needs
 * <p>
 * {@literal @}Repository Spring annotation instantiates a single instance of this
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
     * Provides conversion between Need objects and JSON text format written to the file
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
     * @param filename     Filename to read from and write to, injected from application.properties
     * @param objectMapper Instance of a class providing serialization and deserialization functionality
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
     *
     * NOTE: kept functional (not stubbed) because create() depends on it running
     * at startup. Part of "Persist Cupboard" (Rumesh) — hardening error handling
     * here (missing file, malformed JSON, etc.) is still open scope for that story.
     */
    private Map<Long, Need> load() {
        List<Need> list = objectMapper.readerForListOf(Need.class).readValue(path);
        return list.stream()
                .collect(Collectors.toMap(n -> n.getId(), n -> n));
    }

    /**
     * Saves the {@linkplain Need needs} from the map into the file as an array of JSON objects
     * <p>
     * NOTE: kept functional (not stubbed) because create() depends on it.
     * Part of "Persist Cupboard" (Rumesh) — see note on load().
     */
    private void save() {
        tools.jackson.databind.type.CollectionType listType =
                objectMapper.getTypeFactory().constructCollectionType(List.class, Need.class);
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
     *
     * TODO: implement (Get Entire Cupboard — C)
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
     * NOTE: kept functional — used internally by create()'s duplicate-name check
     * in NeedService, so it isn't purely "Search Cupboard" (D)'s to build from
     * scratch. Worth discussing with D whether they refine/test this method
     * further or take ownership of it as-is.
     */
    @Override
    public Optional<Need> findByName(String name) {
        return needs.values().stream()
                .filter(n -> n.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * {@inheritDoc}
     *
     * TODO: implement (Search Cupboard — D)
     */
    @Override
    public List<Need> findByNameContaining(String text) {
        throw new UnsupportedOperationException("TODO: implement findByNameContaining");
    }

    /**
     * {@inheritDoc}
     *
     * TODO: implement (Update Physical Need — E)
     */
    @Override
    public Need update(long id, Need need) {
        Optional<Need> found = findById(id);
        
        // need cannot be updated, doesnt exist, 404
        if (found.isEmpty()){ 
            return null;
        }

        // need mismatch, 400
        Need existingNeed = found.get();
        if (!existingNeed.getClass().equals(need.getClass())){ // 
            throw new IllegalArgumentException("Cannot mix different needs");
        }

        // need exists and correct type, update
        need.setId(id);
        needs.put(id, need);
        save();
        return need;

    }

    /**
     * {@inheritDoc}
     *
     * TODO: implement (Delete/Remove Need — F)
     */
    @Override
    public void delete(long id) {
        throw new UnsupportedOperationException("TODO: implement delete");
    }

}
