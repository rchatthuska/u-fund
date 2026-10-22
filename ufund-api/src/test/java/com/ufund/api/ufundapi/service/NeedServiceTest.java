package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.entity.VolunteerNeed;
import com.ufund.api.ufundapi.repository.NeedFileRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;

import tools.jackson.databind.ObjectMapper;

class NeedServiceTest {

    private NeedRepository needRepository;
    private NeedService needService;

    @BeforeEach
    void setUp() {
        needRepository = mock(NeedRepository.class);
        needService = new NeedService(needRepository);
    }

    @Test
    void testListReturnsAllNeeds() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findAll()).thenReturn(needs);

        List<Need> result = needService.list();

        assertEquals(needs, result);

        verify(needRepository).findAll();
    }

    @Test
    void testListReturnsEmptyList() {
        when(needRepository.findAll()).thenReturn(List.of());

        List<Need> result = needService.list();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(needRepository).findAll();
    }

    // By: Thomas Wilson
    @Test
    void testSearchGetsEntries() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findByNameContaining("a")).thenReturn(needs);

        List<Need> response = needService.search("a");

        assertEquals(needs, response);

        verify(needRepository).findByNameContaining("a");
    }

    // By: Thomas Wilson
    @Test
    void testEmptySearchReturnsAll() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findByNameContaining("")).thenReturn(needs);
        when(needRepository.findByNameContaining(null)).thenReturn(needs);

        List<Need> responseEmpty = needService.search("");
        List<Need> responseNull = needService.search(null);

        assertEquals(needs, responseEmpty);
        assertEquals(needs, responseNull);

        verify(needRepository).findByNameContaining("");
        verify(needRepository).findByNameContaining(null);
    }

    // By: Thomas Wilson
    @Test
    void testSearchReturnsEmptyList() {
        when(needRepository.findByNameContaining("asdf")).thenReturn(List.of());

        List<Need> response = needService.search("asdf");

        assertTrue(response.isEmpty());

        verify(needRepository).findByNameContaining("asdf");
    }

    // By: Thomas Wilson
    @Test
    void testSearchThorwsError() {
        when(needRepository.findByNameContaining(null)).thenThrow(new RuntimeException());

        assertThrows(RuntimeException.class, () -> needService.search(null));

        verify(needRepository).findByNameContaining(null);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNeed() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        Optional<Need> result = needService.get(1L);

        assertTrue(result.isPresent());
        assertEquals(need, result.get());

        verify(needRepository).findById(1L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsEmptyWhenNotFound() {
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = needService.get(99L);

        assertTrue(result.isEmpty());

        verify(needRepository).findById(99L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsTrue() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        boolean result = needService.delete(1L);

        assertTrue(result);

        verify(needRepository).findById(1L);
        verify(needRepository).delete(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsFalseWhenNotFound() {
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        boolean result = needService.delete(99L);

        assertFalse(result);

        verify(needRepository).findById(99L);
        verify(needRepository, never()).delete(anyLong());
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsFalseWhenRepositoryThrowsException() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        doThrow(new RuntimeException("Database error")).when(needRepository).delete(1L);

        boolean result = needService.delete(1L);

        assertFalse(result);

        verify(needRepository).findById(1L);
        verify(needRepository).delete(1L);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdatePhysicalNeedReturnsUpdated() {
        PhysicalNeed existing = new PhysicalNeed(1L, "Blankets",
                "Warm", 20, 0, 15.0);

        PhysicalNeed changed = new PhysicalNeed(null, "Wool Blankets",
                "Thick", 40, 5, 20.0);

        when(needRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(needRepository.update(1L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(1L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(1L);
        verify(needRepository).update(1L, changed);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateMonetaryNeedReturnsUpdated() {
        MonetaryNeed existing = new MonetaryNeed(2L, "Cleaning Up Fund",
                "Payment", 500, 0);

        MonetaryNeed changed = new MonetaryNeed(2L, "Cleaning Up Fund",
                "Payment", 600, 150);

        when(needRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(needRepository.update(2L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(2L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(2L);
        verify(needRepository).update(2L, changed);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateVolunteerNeedReturnsUpdated() {
        VolunteerNeed existing = new VolunteerNeed(3L, "Cleaning Lake",
                "Coast", 20, 0);

        VolunteerNeed changed = new VolunteerNeed(3L, "Cleaning Lake",
                "Coast", 50, 10);

        when(needRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(needRepository.update(3L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(3L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(3L);
        verify(needRepository).update(3L, changed);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateReturnsEmptyWhenNotFound() {
        Need changed = mock(Need.class);

        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = needService.update(99L, changed);

        assertTrue(result.isEmpty());

        verify(needRepository).findById(99L);
        verify(needRepository, never()).update(anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateIncorrectType() {
        PhysicalNeed physical = new PhysicalNeed(1L, "Bucket",
                "Large", 20, 0, 15.0);

        MonetaryNeed monetary = new MonetaryNeed(null, "Cleaning Up Fund",
                "Payment", 500, 0);

        when(needRepository.findById(1L)).thenReturn(Optional.of(physical));
        when(needRepository.update(1L, monetary)).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class, () -> needService.update(1L, monetary));

        verify(needRepository).update(1L, monetary);
    }

    // Unit Testing (individual) – Dylan
    // I wrote tests for NeedService.create()

    @Test
    public void create_newName_success() {
        // Setup
        Need need = new PhysicalNeed(null, "Sleeping Bags", "d", 10, 0, 12.5);
        Need expected = new PhysicalNeed(102L, "Sleeping Bags", "d", 10, 0, 12.5);

        when(needRepository.findByName(need.getName())).thenReturn(Optional.empty());
        when(needRepository.create(need)).thenReturn(expected);

        // Invoke
        Optional<Need> result = needService.create(need);

        // Analyze
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
    }

    @Test
    public void create_existingName_duplicated() {
        // Setup
        Need need = new PhysicalNeed(null, "Blankets", "d", 10, 0, 12.5);
        Need existing = new PhysicalNeed(99L, "Blankets", "d", 10, 0, 12.5);

        when(needRepository.findByName(need.getName())).thenReturn(Optional.of(existing));

        // Invoke
        Optional<Need> result = needService.create(need);

        // Analyze
        assertTrue(result.isEmpty());
        verify(needRepository, never()).create(any());
    }

    @Test
    public void create_concurrency_success(@TempDir Path tempDir) throws Exception {
        Path path = tempDir.resolve("needs.json");
        Files.writeString(path, "[]");

        // Anonymous subclass to override findByName() instead of using Mockito.spy()
        NeedFileRepository repository = new NeedFileRepository(path.toString(), new ObjectMapper()) {
            @Override
            public Optional<Need> findByName(String name) {
                Optional<Need> result = super.findByName(name);
                try {
                    Thread.sleep(100); // force race condition
                } catch (InterruptedException ignored) {
                }
                return result;
            }
        };

        needService = new NeedService(repository);

        int threads = 100;

        try (ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor()) {
            CountDownLatch ready = new CountDownLatch(threads);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Optional<Need>>> results = new ArrayList<>();

            IntStream.range(0, threads).forEach(i -> {
                results.add(executorService.submit(() -> {
                    ready.countDown();
                    start.await();
                    return needService.create(
                            new PhysicalNeed(null, "Blankets", "d", 10, 0, 12.5));
                }));
            });

            ready.await();
            start.countDown();

            long created = 0L;
            for (Future<Optional<Need>> future : results)
                created += future.get().isPresent() ? 1 : 0;

            assertEquals(1, created);
        } catch (Exception e) {
            fail(e);
        }
    }

    // Tests that a fulfilled need can be identified - Ethan Wilson
    @Test
    void checkout_fulfilledNeedIsDetected() {
        // Setup
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm blankets", 20, 20, 15.0);

        when(needRepository.findById(1L))
                .thenReturn(Optional.of(need));

        // Invoke
        Optional<Need> result = needService.get(1L);

        // Analyze
        assertTrue(result.isPresent());
        assertTrue(result.get().isFulfilled());

        verify(needRepository).findById(1L);
    }

    // Tests that a need can still receive funding
    @Test
    void checkout_unfulfilledNeedIsDetected() {
        // Setup
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm blankets", 20, 5, 15.0);

        when(needRepository.findById(1L))
                .thenReturn(Optional.of(need));

        // Invoke
        Optional<Need> result = needService.get(1L);

        // Analyze
        assertTrue(result.isPresent());
        assertFalse(result.get().isFulfilled());

        verify(needRepository).findById(1L);
    }

    // Tests that a removed need cannot be found
    @Test
    void checkout_removedNeedReturnsEmpty() {
        // Setup
        when(needRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Invoke
        Optional<Need> result = needService.get(99L);

        // Analyze
        assertTrue(result.isEmpty());

        verify(needRepository).findById(99L);
    }

}
