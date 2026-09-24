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
 * @author Dylan Masters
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
        this.needs = load();                    // load the needs from the file
        this.nextId = needs.keySet().stream()   // take a stream of need ids (Long)
                .max(Long::compareTo)           // find the maximum value among them
                .orElse(-1L)              // if the stream is empty, use -1
                + 1L;                           // add 1 and make the result the next id
    }

    /**
     * Loads {@linkplain Need needs} from the JSON file into the map.
     * <p>
     * Need is abstract, so the file must include a "type" field on each object
     * (e.g. "physical") for Jackson to know which subclass to build; see the
     * {@code @JsonSubTypes} annotation on {@link Need}.
     */
    private Map<Long, Need> load() {
        // Deserializes the JSON objects from the file into a list of needs
        // readValue will throw a RuntimeException if there's an issue with the file
        // or reading from the file
        List<Need> list = objectMapper.readerForListOf(Need.class).readValue(path);

        // Transform the list into a map where a need id is a key and a need is a value
        return list.stream()
                .collect(Collectors.toMap(n -> n.getId(), n -> n));
    }

    /**
     * Saves the {@linkplain Need needs} from the map into the file as an array of JSON objects
     */
    private void save() {
    // Serializes the Java Objects to JSON objects and write them into the file
    // writeValue will throw a RuntimeException if there is an issue
    // with the file or reading from the file
    //
    // Type erasure means writeValue(path, list) doesn't know the list holds
    // polymorphic Need elements, so the "type" discriminator can be dropped.
    // Building the declared type explicitly and using writerFor(...) fixes it.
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
     */
    @Override
    public List<Need> findAll() {
        return needs.values().stream().toList();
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
     * {@inheritDoc}
     */
    @Override
    public List<Need> findByNameContaining(String text) {
        return needs.values().stream()
                .filter(n -> n.getName().toLowerCase().contains(text.toLowerCase()))
                .toList();
    }

    /**
     * {@inheritDoc}
     * <p>
     * The incoming {@code need} fully replaces the stored one (matching PUT
     * semantics), so it must already carry the values that should not change.
     */
    @Override
    public Need update(long id, Need need) {
        need.setId(id);
        needs.put(id, need);
        save(); // may throw a RuntimeException
        return need;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(long id) {
        needs.remove(id);
        save(); // may throw a RuntimeException
    }

}