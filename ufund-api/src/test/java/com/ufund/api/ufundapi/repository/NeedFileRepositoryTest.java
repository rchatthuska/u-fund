package com.ufund.api.ufundapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;

import tools.jackson.databind.ObjectMapper;

/**
 * Test the Need File Repository class against a real temporary file,
 * so we can check that the cupboard is persisted between restarts
 *
 * @author Team 1A
 */
@Tag("Persistence-tier")
public class NeedFileRepositoryTest {

    @TempDir
    Path tempDir;

    private Path needsFile;
    private ObjectMapper objectMapper;

    /**
     * Before each test, write a small needs.json into a temporary folder
     * that JUnit deletes after the test
     */
    @BeforeEach
    public void setupNeedsFile() throws Exception {
        needsFile = tempDir.resolve("needs.json");
        objectMapper = new ObjectMapper();
        Files.writeString(needsFile,
                """
                        [
                          {"type":"physical","id":0,"name":"Blankets","description":"Warm blankets","quantityRequired":20,"quantityProvided":0,"unitPrice":15.0},
                          {"type":"physical","id":1,"name":"Canned Food","description":"Non-perishable food","quantityRequired":50,"quantityProvided":10,"unitPrice":2.5}
                        ]
                        """);
    }

    /**
     * Creates a fresh repository that reads from the test file,
     * the same way the app does when it starts up. Calling it a second
     * time simulates restarting the app.
     */
    private NeedFileRepository newRepository() {
        return new NeedFileRepository(needsFile.toString(), objectMapper);
    }

    // By: Rumesh Gus
    @Test
    public void load_existingFile_needsLoaded() {
        // Invoke
        NeedFileRepository repository = newRepository();
        List<Need> needs = repository.findAll();

        // Analyze
        assertEquals(2, needs.size());
        assertEquals("Blankets", repository.findById(0).get().getName());
        assertEquals("Canned Food", repository.findById(1).get().getName());
    }

    // By: Rumesh Gus
    @Test
    public void load_emptyFile_emptyCupboard() throws Exception {
        // Setup
        Files.writeString(needsFile, "[]");

        // Invoke
        NeedFileRepository repository = newRepository();

        // Analyze
        assertTrue(repository.findAll().isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void load_emptyFile_firstIdIsZero() throws Exception {
        // Setup
        Files.writeString(needsFile, "[]");
        NeedFileRepository repository = newRepository();

        // Invoke
        Need created = repository.create(new PhysicalNeed(null, "Soap", "Bars of soap", 30, 0, 1.0));

        // Analyze
        assertEquals(0L, created.getId());
    }

    // By: Rumesh Gus
    @Test
    public void load_brokenFile_throwsException() throws Exception {
        // Setup
        Files.writeString(needsFile, "this is not json");

        // Invoke & Analyze
        assertThrows(RuntimeException.class, this::newRepository);
    }

    // By: Rumesh Gus
    @Test
    public void load_missingFile_throwsException() throws Exception {
        // Setup
        Files.delete(needsFile);

        // Invoke & Analyze
        assertThrows(RuntimeException.class, this::newRepository);
    }

    // By: Rumesh Gus
    @Test
    public void create_needSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        // Invoke
        Need created = repository.create(new PhysicalNeed(null, "Soap", "Bars of soap", 30, 0, 1.0));
        NeedFileRepository restarted = newRepository();

        // Analyze
        Optional<Need> found = restarted.findById(created.getId());
        assertTrue(found.isPresent());
        assertEquals("Soap", found.get().getName());
        assertEquals(3, restarted.findAll().size());
    }

    // By: Rumesh Gus
    @Test
    public void create_needTypeSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        // Invoke
        Need created = repository.create(new MonetaryNeed(null, "Heating Fund", "Winter heating bills", 500.0, 0.0));
        NeedFileRepository restarted = newRepository();

        // Analyze
        assertInstanceOf(MonetaryNeed.class, restarted.findById(created.getId()).get());
        assertInstanceOf(PhysicalNeed.class, restarted.findById(0).get());
    }

    // By: Rumesh Gus
    @Test
    public void create_idContinuesAfterRestart() {
        // Setup
        newRepository().create(new PhysicalNeed(null, "Soap", "Bars of soap", 30, 0, 1.0));
        NeedFileRepository restarted = newRepository();

        // Invoke
        Need next = restarted.create(new PhysicalNeed(null, "Towels", "Bath towels", 10, 0, 5.0));

        // Analyze
        assertEquals(3L, next.getId());
    }

    // By: Rumesh Gus
    @Test
    public void findById_missingId_empty() {
        // Invoke
        Optional<Need> need = newRepository().findById(99);

        // Analyze
        assertTrue(need.isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void findByName_ignoresCase() {
        // Invoke
        Optional<Need> need = newRepository().findByName("blankets");

        // Analyze
        assertTrue(need.isPresent());
        assertEquals(0L, need.get().getId());
    }

    // By: Rumesh Gus
    @Test
    public void findByName_missingName_empty() {
        // Invoke
        Optional<Need> need = newRepository().findByName("Toys");

        // Analyze
        assertTrue(need.isEmpty());
    }

    // By: Rumesh Gus
    @Test
    public void findByNameContaining_partialText_matches() {
        // Invoke
        List<Need> needs = newRepository().findByNameContaining("FOOD");

        // Analyze
        assertEquals(1, needs.size());
        assertEquals("Canned Food", needs.get(0).getName());
    }

    // By: Rumesh Gus
    @Test
    public void update_changeSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();
        PhysicalNeed changed = new PhysicalNeed(null, "Wool Blankets", "Thick wool blankets", 40, 5, 20.0);

        // Invoke
        Need updated = repository.update(0, changed);
        NeedFileRepository restarted = newRepository();

        // Analyze
        assertEquals(0L, updated.getId());
        assertEquals("Wool Blankets", restarted.findById(0).get().getName());
        assertEquals(2, restarted.findAll().size());
    }

    // By: Rumesh Gus
    @Test
    public void update_missingId_returnsNullAndFileUnchanged() {
        // Setup
        NeedFileRepository repository = newRepository();

        // Invoke
        Need updated = repository.update(99, new PhysicalNeed(null, "Ghost", "Does not exist", 1, 0, 1.0));

        // Analyze
        assertNull(updated);
        assertEquals(2, newRepository().findAll().size());
    }

    // By: Rumesh Gus
    @Test
    public void update_differentNeedType_throwsException() {
        // Setup
        NeedFileRepository repository = newRepository();
        MonetaryNeed wrongType = new MonetaryNeed(null, "Blankets", "Now money", 100.0, 0.0);

        // Invoke & Analyze
        assertThrows(IllegalArgumentException.class, () -> repository.update(0, wrongType));
        assertInstanceOf(PhysicalNeed.class, newRepository().findById(0).get());
    }

    // By: Rumesh Gus
    @Test
    public void delete_needStaysDeletedAfterRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        // Invoke
        repository.delete(0);
        NeedFileRepository restarted = newRepository();

        // Analyze
        assertTrue(restarted.findById(0).isEmpty());
        assertEquals(1, restarted.findAll().size());
    }

    // Tests that funding a physical need is saved correctly
    @Test
    public void checkout_physicalNeedFundingSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        PhysicalNeed funded = new PhysicalNeed(
                0L, "Blankets", "Warm blankets", 20, 20, 15.0);

        // Invoke
        repository.update(0L, funded);
        NeedFileRepository restarted = newRepository();

        // Analyze
        PhysicalNeed result = (PhysicalNeed) restarted.findById(0L).orElseThrow();

        assertEquals(20, result.getQuantityProvided());
        assertTrue(result.isFulfilled());
    }

    // Tests that partial funding is saved without marking the need fulfilled
    @Test
    public void checkout_partialFundingSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        PhysicalNeed funded = new PhysicalNeed(
                0L, "Blankets", "Warm blankets", 20, 10, 15.0);

        // Invoke
        repository.update(0L, funded);
        NeedFileRepository restarted = newRepository();

        // Analyze
        PhysicalNeed result = (PhysicalNeed) restarted.findById(0L).orElseThrow();

        assertEquals(10, result.getQuantityProvided());
        assertFalse(result.isFulfilled());
    }

    // Tests that monetary funding is saved correctly - Ethan Wilson
    @Test
    public void checkout_monetaryNeedFundingSurvivesRestart() {
        // Setup
        NeedFileRepository repository = newRepository();

        MonetaryNeed monetary = new MonetaryNeed(
                null, "Heating Fund", "Winter heating", 500.0, 0.0);

        Need created = repository.create(monetary);

        MonetaryNeed funded = new MonetaryNeed(
                created.getId(), "Heating Fund",
                "Winter heating", 500.0, 500.0);

        // Invoke
        repository.update(created.getId(), funded);
        NeedFileRepository restarted = newRepository();

        // Analyze
        MonetaryNeed result = (MonetaryNeed) restarted
                .findById(created.getId()).orElseThrow();

        assertEquals(500.0, result.getAmountFunded());
        assertTrue(result.isFulfilled());
    }

    // By: Rumesh Gus
    @Test
    public void updateAllAtomically_restart_needsStillLoad() {
        // Setup
        NeedFileRepository repository = newRepository();
        PhysicalNeed funded = new PhysicalNeed(0L, "Blankets", "Warm blankets", 20, 20, 15.0);

        // Invoke
        repository.updateAllAtomically(List.of(funded));
        NeedFileRepository restarted = newRepository();

        // Analyze
        Need loaded = restarted.findById(0).get();
        assertInstanceOf(PhysicalNeed.class, loaded);
        assertTrue(loaded.isFulfilled());
        assertEquals(2, restarted.findAll().size());
    }
}
