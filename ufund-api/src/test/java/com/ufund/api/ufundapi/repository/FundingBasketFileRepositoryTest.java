package com.ufund.api.ufundapi.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test the Funding Basket File Repository class against a real temporary file,
 * so we can check that the basket is persisted between restarts.
 *
 * @author Team 1A
 */
@Tag("Persistence-tier")
public class FundingBasketFileRepositoryTest {

    @TempDir
    Path tempDir;

    private Path basketFile;
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setupBasketFile() throws Exception {
        basketFile = tempDir.resolve("fundingbasket.json");
        objectMapper = new ObjectMapper();

        // Write initial JSON basket data
        Files.writeString(basketFile, """
            {
              "alice": [15, 16, 17]
            }
        """);
    }

    /**
     * Creates a fresh repository that reads from the test file,
     * simulating restarting the application.
     */
    private FundingBasketFileRepository newRepository() {
        return new FundingBasketFileRepository(basketFile.toString(), objectMapper);
    }

    // By: Dylan Masters
    @Test
    public void load_existingFile_basketLoaded() {
        // Invoke
        FundingBasketFileRepository repo = newRepository();
        List<Long> basket = repo.getBasket("alice");

        // Analyze
        assertEquals(3, basket.size());
        assertEquals(List.of(15L, 16L, 17L), basket);
    }

    // By: Dylan Masters
    @Test
    public void contains_existingNeed_true() {
        FundingBasketFileRepository repo = newRepository();

        assertTrue(repo.contains("alice", 16));
    }

    // By: Dylan Masters
    @Test
    public void contains_missingNeed_false() {
        FundingBasketFileRepository repo = newRepository();

        assertFalse(repo.contains("alice", 999));
    }

    // By: Dylan Masters
    @Test
    public void add_newNeed_persistsToFile() {
        FundingBasketFileRepository repo = newRepository();

        repo.add("alice", 20);

        assertTrue(repo.contains("alice", 20));

        // Reload repository to confirm persistence
        FundingBasketFileRepository repo2 = newRepository();
        assertTrue(repo2.contains("alice", 20));
    }

    // By: Dylan Masters
    @Test
    public void remove_existingNeed_updatesBasket() {
        FundingBasketFileRepository repo = newRepository();

        boolean removed = repo.remove("alice", 16);

        assertTrue(removed);
        assertEquals(List.of(15L, 17L), repo.getBasket("alice"));

        // Reload to confirm persistence
        FundingBasketFileRepository repo2 = newRepository();
        assertEquals(List.of(15L, 17L), repo2.getBasket("alice"));
    }

    @Test
    public void remove_missingNeed_returnsFalse() {
        FundingBasketFileRepository repo = newRepository();

        boolean removed = repo.remove("alice", 999);

        assertFalse(removed);
    }

    // By: Rumesh Gus
    @Test
    public void getBasket_unknownHelper_empty() {
        // Invoke
        List<Long> basket = newRepository().getBasket("bob");

        // Analyze
        assertTrue(basket.isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void add_eachHelperHasOwnBasket() {
        // Setup
        FundingBasketFileRepository repo = newRepository();

        // Invoke
        repo.add("bob", 20);
        FundingBasketFileRepository restarted = newRepository();

        // Analyze
        assertEquals(List.of(20L), restarted.getBasket("bob"));
        assertEquals(List.of(15L, 16L, 17L), restarted.getBasket("alice"));
    }

    // By: Rumesh Gus
    @Test
    public void add_duplicateNeed_storedOnce() {
        // Setup
        FundingBasketFileRepository repo = newRepository();

        // Invoke
        repo.add("alice", 16);
        FundingBasketFileRepository restarted = newRepository();

        // Analyze
        assertEquals(List.of(15L, 16L, 17L), restarted.getBasket("alice"));
    }

    // By: Rumesh Gus
    @Test
    public void clear_basketStaysEmptyAfterRestart() {
        // Setup
        FundingBasketFileRepository repo = newRepository();
        repo.add("bob", 20);

        // Invoke
        repo.clear("alice");
        FundingBasketFileRepository restarted = newRepository();

        // Analyze
        assertTrue(restarted.getBasket("alice").isEmpty());
        assertEquals(List.of(20L), restarted.getBasket("bob"));
    }

    // By: Rumesh Gus
    @Test
    public void getBasket_returnsCopy() {
        // Setup
        FundingBasketFileRepository repo = newRepository();

        // Invoke
        repo.getBasket("alice").clear();

        // Analyze
        assertEquals(3, repo.getBasket("alice").size());
    }

    // By: Rumesh Gus
    @Test
    public void load_missingFile_emptyBaskets() throws Exception {
        // Setup
        Files.delete(basketFile);

        // Invoke
        FundingBasketFileRepository repo = newRepository();

        // Analyze
        assertTrue(repo.getBasket("alice").isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void load_missingFile_firstAddCreatesFile() throws Exception {
        // Setup
        Files.delete(basketFile);
        FundingBasketFileRepository repo = newRepository();

        // Invoke
        repo.add("alice", 20);

        // Analyze
        assertTrue(Files.exists(basketFile));
        assertEquals(List.of(20L), newRepository().getBasket("alice"));
    }

    // By: Rumesh Gus
    @Test
    public void load_brokenFile_throwsAndFileUnchanged() throws Exception {
        // Setup
        Files.writeString(basketFile, "this is not json");

        // Invoke & Analyze
        assertThrows(RuntimeException.class, this::newRepository);
        assertEquals("this is not json", Files.readString(basketFile));
    }
}
