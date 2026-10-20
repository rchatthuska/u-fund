package com.ufund.api.ufundapi.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FundingBasketFileRepository implements FundingBasketRepository {

    private final Map<Long, List<Long>> baskets;
    private final ObjectMapper objectMapper;
    private final Path path;

    public FundingBasketFileRepository(@Value("${ufund.basket.file}") String filename,
                                       ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.baskets = load();
    }

    // Load JSON file into memory
    private Map<Long, List<Long>> load() {
        try {
            return objectMapper.readValue(
                path.toFile(),
                new tools.jackson.core.type.TypeReference<Map<Long, List<Long>>>() {}
            );
        } catch (Exception e) {
            System.out.println("Failed to load basket file: " + e.getMessage());
            return new HashMap<>();
        } 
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
     * @param helperId ID of the helper
     * @return list of need IDs in the basket
     */
    @Override
    public synchronized List<Long> getBasket(long helperId) {
        // Return a copy so the original basket is not changed
        return new ArrayList<>(
                baskets.getOrDefault(helperId, List.of()));
    }


    // Check if basket contains need
    @Override
    public boolean contains(long helperId, long needId) {
        return getBasket(helperId).contains(needId);
    }

    // Add need to basket
    @Override
    public void add(long helperId, long needId) {
        baskets.computeIfAbsent(helperId, k -> new ArrayList<>()).add(needId);
        save();
    }

    // Remove need from basket
    @Override
    public boolean remove(long helperId, long needId) {
        List<Long> basket = baskets.get(helperId);

        if (basket == null) {
            return false;
        }

        boolean removed = basket.remove(needId);

        if (removed) {
            save();
        }

        return removed;
    }
    /**
     * Clears a helper's basket after checkout.
     *
     * @param helperId ID of the helper
     */
    @Override
    public synchronized void clear(long helperId) {
        // Get the helper's current basket
        List<Long> previous = baskets.get(helperId);

        // Nothing needs to be cleared if the basket is empty
        if (previous == null || previous.isEmpty()) {
            return;
        }

        // Remove the basket and save the change
        baskets.remove(helperId);

        try {
            save();
        } catch (RuntimeException e) {
            // Restore the basket if saving fails
            baskets.put(helperId, previous);
            throw e;
        }
    }

}
