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

    // Get basket for helper
    @Override
    public List<Long> getBasket(long helperId) {
        return baskets.getOrDefault(helperId, new ArrayList<>());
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
}
