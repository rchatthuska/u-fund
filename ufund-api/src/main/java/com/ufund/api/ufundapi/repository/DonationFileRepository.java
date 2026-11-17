package com.ufund.api.ufundapi.repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.ufund.api.ufundapi.entity.Donation;

import tools.jackson.databind.ObjectMapper;

/**
 * Implements JSON file-based persistence for Donations
 * 
 * @author Team 1A
 */
@Repository
public class DonationFileRepository implements DonationRepository {
    private final List<Donation> donations;
    private final ObjectMapper objectMapper;
    private final Path path;

    /**
     * Creates a Donation File Repository used to access data storage
     * 
     * @param filename     file to read from and write to
     * @param objectMapper converts Donation objects to and from JSON
     */
    public DonationFileRepository(@Value("${ufund.donations.file}") String filename, ObjectMapper objectMapper) {
        this.path = Path.of(filename);
        this.objectMapper = objectMapper;
        this.donations = load();
    }

    // Load JSON file into memory
    private List<Donation> load() {
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        List<Donation> donationsLoaded = objectMapper.readerForListOf(Donation.class).readValue(path);
        return new ArrayList<>(donationsLoaded);
    }

    // Save memory list into JSON file for Donations
    private void save() {
        try {
            objectMapper.writer().writeValue(path, donations);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save donation file", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized void add(Donation donation) {
        donations.add(donation);

        try {
            save();
        } catch (RuntimeException e) {
            donations.remove(donations.size() - 1);
            throw e;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized List<Donation> findByNeedId(long needId) {
        return donations.stream().filter(d -> d.needId() == needId).toList();
    }

}
