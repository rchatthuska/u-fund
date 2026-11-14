package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.Donation;

import tools.jackson.databind.ObjectMapper;

/**
 * Test DonationFileRepository against temp file to check if donations are 
 * persisting
 * 
 * @author Team 1A
 */
@Tag("Persistance-tier")
class DonationFileRepositoryTest {
    
    @TempDir
    Path tempDir;

    private Path donationFile;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setupBasketFile() throws Exception {
        donationFile = tempDir.resolve("donations.json");
        objectMapper = new ObjectMapper();

        // Write initial JSON donation data
        Files.writeString(donationFile, """
                    [
                        {"needId": 1, "username": "alice", "anmount": 10.0},
                        {"needId": 1, "username": "bob", "anmount": 5.5},
                        {"needId": 2, "username": "alice", "anmount": 3.0},
                    ] 
                """);
    }

    /**
     * Creates a fresh repository that reads from the test file,
     * simulating restarting the application.
     */
    private DonationFileRepository newRepository() {
        return new DonationFileRepository(donationFile.toString(), objectMapper);
    }

    // By: Adnan Heganovic
    @Test
    public void findByNeedId_onlyReturnThatNeed() {
        DonationFileRepository repo = newRepository();
        List<Donation> donations = repo.findByNeedId(1L);

        assertEquals(List.of(
            new Donation(1L, "alice", 10.00),
            new Donation(1L, "bob", 5.5)), donations);
    }

    // By: Adnan Heganovic
    @Test
    public void findByNeedId_unknownNeed_empty(){
        assertTrue(newRepository().findByNeedId(999L).isEmpty());
    }

    // By: Adnan Heganovic
    @Test
    public void load_missingFile_startsEmpty() throws Exception {
        Files.delete(donationFile);

        DonationFileRepository repo = newRepository();

        assertTrue(repo.findByNeedId(1L).isEmpty());
    }

    // By: Adnan Heganovic
    @Test
    public void load_missingFile_firstAddCreatesFile() throws Exception {
        Files.delete(donationFile);
        DonationFileRepository repo = newRepository();

        repo.add(new Donation(7L, "adnan", 12.5));

        assertTrue(Files.exists(donationFile));
        assertEquals(List.of(new Donation(7L, "adnan", 
        12.5)), newRepository().findByNeedId(7L));
    }

    // By: Adnan Heganovic
    @Test
    public void add_newDonation_persistsToFile() {
        DonationFileRepository repo = newRepository();
        Donation donation = new Donation(1L, "carol", 20.0);

        repo.add(donation);

        DonationFileRepository fresh = newRepository();
        assertTrue(fresh.findByNeedId(1L).contains(donation));
        assertEquals(3, fresh.findByNeedId(1L).size());
    }

    // By: Adnan Heganovic
    @Test
    public void load_brokenFile_throwsAndFileUnchanged() throws Exception {
        Files.writeString(donationFile, "not json file");

        assertThrows(RuntimeException.class, this::newRepository);
        assertEquals("not json file", Files.readString(donationFile));
    }

}
