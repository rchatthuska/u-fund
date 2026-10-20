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
              "1": [15, 16, 17]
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
        List<Long> basket = repo.getBasket(1);

        // Analyze
        assertEquals(3, basket.size());
        assertEquals(List.of(15L, 16L, 17L), basket);
    }

    // By: Dylan Masters
    @Test
    public void contains_existingNeed_true() {
        FundingBasketFileRepository repo = newRepository();

        assertTrue(repo.contains(1, 16));
    }

    // By: Dylan Masters
    @Test
    public void contains_missingNeed_false() {
        FundingBasketFileRepository repo = newRepository();

        assertFalse(repo.contains(1, 999));
    }

    // By: Dylan Masters
    @Test
    public void add_newNeed_persistsToFile() {
        FundingBasketFileRepository repo = newRepository();

        repo.add(1, 20);

        assertTrue(repo.contains(1, 20));

        // Reload repository to confirm persistence
        FundingBasketFileRepository repo2 = newRepository();
        assertTrue(repo2.contains(1, 20));
    }

    // By: Dylan Masters
    @Test
    public void remove_existingNeed_updatesBasket() {
        FundingBasketFileRepository repo = newRepository();

        boolean removed = repo.remove(1, 16);

        assertTrue(removed);
        assertEquals(List.of(15L, 17L), repo.getBasket(1));

        // Reload to confirm persistence
        FundingBasketFileRepository repo2 = newRepository();
        assertEquals(List.of(15L, 17L), repo2.getBasket(1));
    }

    @Test
    public void remove_missingNeed_returnsFalse() {
        FundingBasketFileRepository repo = newRepository();

        boolean removed = repo.remove(1, 999);

        assertFalse(removed);
    }
}
