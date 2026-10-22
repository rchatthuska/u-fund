package com.ufund.api.ufundapi.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FundingBasketFileRepository implements FundingBasketRepository {

    // username -> (need ID -> amount), in the order needs were added
    private final Map<String, Map<Long, Double>> baskets;
    private final ObjectMapper objectMapper;
    private final Path path;

    public FundingBasketFileRepository(@Value("${ufund.basket.file}") String filename,
                                       ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.baskets = load();
    }

    // Load JSON file into memory
    private Map<String, Map<Long, Double>> load() {
        // No file yet means no helper has a basket yet
        if (!Files.exists(path)) {
            return new HashMap<>();
        }

        // A broken file throws instead of being treated as empty,
        // so the next save can never wipe out everyone's baskets
        tools.jackson.databind.JsonNode tree = objectMapper.readTree(path.toFile());
        for (tools.jackson.databind.JsonNode basket : tree.values()) {
            // Old files stored a list of need IDs with no amounts
            if (basket.isArray()) {
                throw new IllegalStateException(path + " uses the old basket format"
                        + " (a list of need IDs). Replace its contents with {} and restart.");
            }
        }

        Map<String, LinkedHashMap<Long, Double>> loaded = objectMapper.readValue(
                path.toFile(),
                new tools.jackson.core.type.TypeReference<Map<String, LinkedHashMap<Long, Double>>>() {}
        );
        return new HashMap<>(loaded);
    }

    // Save memory map back to JSON file
    private void save() {
        try {
            objectMapper.writerFor(Map.class).writeValue(path, baskets);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save basket file", e);
        }
    }

    /**
     * Gets a copy of the needs in a helper's basket.
     *
     * @param username the logged in helper
     * @return list of need IDs in the basket
     */
    @Override
    public synchronized List<Long> getBasket(String username) {
        // Return a copy so the original basket is not changed
        return new ArrayList<>(
                baskets.getOrDefault(username, Map.of()).keySet());
    }

    /**
     * Gets a copy of the amount for each need in a helper's basket.
     *
     * @param username the logged in helper
     * @return map of need ID to amount
     */
    @Override
    public synchronized Map<Long, Double> getAmounts(String username) {
        return new LinkedHashMap<>(
                baskets.getOrDefault(username, Map.of()));
    }


    // Check if basket contains need
    @Override
    public synchronized boolean contains(String username, long needId) {
        return baskets.getOrDefault(username, Map.of()).containsKey(needId);
    }

    // Add need to basket, or replace its amount if it is already there
    @Override
    public synchronized void add(String username, long needId, double amount) {
        Map<Long, Double> basket = baskets.computeIfAbsent(username, k -> new LinkedHashMap<>());

        // A need can only be in a basket once, so this keeps one entry per need
        basket.put(needId, amount);
        save();
    }

    // Remove need from basket
    @Override
    public synchronized boolean remove(String username, long needId) {
        Map<Long, Double> basket = baskets.get(username);

        if (basket == null) {
            return false;
        }

        boolean removed = basket.remove(needId) != null;

        if (removed) {
            save();
        }

        return removed;
    }
    /**
     * Clears a helper's basket after checkout.
     *
     * @param username the logged in helper
     */
    @Override
    public synchronized void clear(String username) {
        // Get the helper's current basket
        Map<Long, Double> previous = baskets.get(username);

        // Nothing needs to be cleared if the basket is empty
        if (previous == null || previous.isEmpty()) {
            return;
        }

        // Remove the basket and save the change
        baskets.remove(username);

        try {
            save();
        } catch (RuntimeException e) {
            // Restore the basket if saving fails
            baskets.put(username, previous);
            throw e;
        }
    }

}
