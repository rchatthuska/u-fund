package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.entity.VolunteerNeed;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;

/**
 * Test the Funding Basket Service class
 *
 * @author Team 1A
 */
@Tag("Service-tier")
public class FundingBasketServiceTest {

    private FundingBasketRepository fundingBasketRepository;
    private NeedRepository needRepository;
    private FundingBasketService fundingBasketService;

    @BeforeEach
    public void setUp() {
        fundingBasketRepository = mock(FundingBasketRepository.class);
        needRepository = mock(NeedRepository.class);
        fundingBasketService = new FundingBasketService(fundingBasketRepository, needRepository);
    }

    // By: Dylan Masters
    @Test
    public void searchBasket_matchingNeed_returnsList() {
        // Setup
        when(fundingBasketRepository.getBasket("alice"))
                .thenReturn(List.of(19L));

        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Shoreline Cleanup Crew");
        when(needRepository.findById(19L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket("alice", "crew");

        // Analyze
        assertEquals(1, results.size());
        assertEquals(need, results.get(0));
        verify(fundingBasketRepository).getBasket("alice");
        verify(needRepository).findById(19L);
    }

    // By: Dylan Masters
    @Test
    public void searchBasket_noMatches_returnsEmptyList() {
        // Setup
        when(fundingBasketRepository.getBasket("alice"))
                .thenReturn(List.of(19L));

        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Shoreline Cleanup Crew");
        when(needRepository.findById(19L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket("alice", "zzz");

        // Analyze
        assertTrue(results.isEmpty());
        verify(fundingBasketRepository).getBasket("alice");
        verify(needRepository).findById(19L);
    }

    // By: Dylan Masters
    @Test
    public void searchBasket_nullNeedInRepository_skipsNulls() {
        // Setup
        when(fundingBasketRepository.getBasket("alice"))
                .thenReturn(List.of(15L, 16L));

        when(needRepository.findById(15L)).thenReturn(Optional.empty());
        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Crew");
        when(needRepository.findById(16L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket("alice", "crew");

        // Analyze
        assertEquals(1, results.size());
        assertEquals(need, results.get(0));
    }

    // By: Dylan Masters
    @Test
    public void removeNeed_existingNeed_returnsTrue() {
        // Setup
        when(fundingBasketRepository.remove("alice", 19L))
                .thenReturn(true);

        // Invoke
        boolean result = fundingBasketService.removeNeed("alice", 19L);

        // Analyze
        assertTrue(result);
        verify(fundingBasketRepository).remove("alice", 19L);
    }

    // By: Dylan Masters
    @Test
    public void removeNeed_missingNeed_returnsFalse() {
        // Setup
        when(fundingBasketRepository.remove("alice", 999L))
                .thenReturn(false);

        // Invoke
        boolean result = fundingBasketService.removeNeed("alice", 999L);

        // Analyze
        assertFalse(result);
        verify(fundingBasketRepository).remove("alice", 999L);
    }

    // By: Adnan Heganovic
    @Test
    public void addNeed_ValidNeed_success() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        Optional<Need> result = fundingBasketService.addNeed("alice", 1L, null);

        // No amount means everything still needed
        assertTrue(result.isPresent());
        assertEquals(need, result.get());
        verify(fundingBasketRepository).add("alice", 1L, 10.0);
    }

    // By: Adnan Heganovic
    @Test
    public void addNeed_NeedNotFound_empty() {
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = fundingBasketService.addNeed("alice", 99L, null);

        assertTrue(result.isEmpty());
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Adnan Heganovic
    @Test
    public void addNeed_AlreadyInBasket_throwsException() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.getAmounts("alice")).thenReturn(Map.of(1L, 10.0));

        // The basket already covers all 10 still needed
        assertThrows(IllegalStateException.class, () -> fundingBasketService.addNeed("alice", 1L, null));
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Adnan Heganovic
    @Test
    public void addNeed_FulfilledNeed_throwsException() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 10, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed("alice", 1L, null));
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Adnan Heganovic
    @Test
    public void addNeed_RepositoryFails_throwsException() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        doThrow(new RuntimeException()).when(fundingBasketRepository).add("alice", 1L, 10.0);

        assertThrows(RuntimeException.class, () -> fundingBasketService.addNeed("alice", 1L, null));
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_partialAmount_addsOnlyThatAmount() {
        // Setup: 30 needed, 10 already provided, so 20 left
        Need need = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 10, 11.99);
        when(needRepository.findById(15L)).thenReturn(Optional.of(need));

        // Invoke
        fundingBasketService.addNeed("alice", 15L, 5.0);

        // Analyze
        verify(fundingBasketRepository).add("alice", 15L, 5.0);
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_againAddsToBasketAmount() {
        // Setup: 20 left, 5 already in the basket
        Need need = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 10, 11.99);
        when(needRepository.findById(15L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.getAmounts("alice")).thenReturn(Map.of(15L, 5.0));

        // Invoke
        fundingBasketService.addNeed("alice", 15L, 7.0);

        // Analyze
        verify(fundingBasketRepository).add("alice", 15L, 12.0);
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_noAmount_addsWhatIsLeftAfterBasket() {
        // Setup: 20 left, 5 already in the basket
        Need need = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 10, 11.99);
        when(needRepository.findById(15L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.getAmounts("alice")).thenReturn(Map.of(15L, 5.0));

        // Invoke
        fundingBasketService.addNeed("alice", 15L, null);

        // Analyze
        verify(fundingBasketRepository).add("alice", 15L, 20.0);
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_moreThanNeeded_throwsWithMessage() {
        // Setup: 20 left, 5 already in the basket, so only 15 more allowed
        Need need = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 10, 11.99);
        when(needRepository.findById(15L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.getAmounts("alice")).thenReturn(Map.of(15L, 5.0));

        // Invoke
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> fundingBasketService.addNeed("alice", 15L, 16.0));

        // Analyze
        assertEquals("Only 15 more can be added for Trash Grabbers", e.getMessage());
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_zeroOrNegativeAmount_throws() {
        Need need = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 0, 11.99);
        when(needRepository.findById(15L)).thenReturn(Optional.of(need));

        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed("alice", 15L, 0.0));
        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed("alice", 15L, -3.0));
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_fractionOfItemOrHour_throws() {
        Need items = new PhysicalNeed(15L, "Trash Grabbers", "Grabbers", 30, 0, 11.99);
        Need hours = new VolunteerNeed(19L, "Cleanup Crew", "Volunteers", 40, 0);
        when(needRepository.findById(15L)).thenReturn(Optional.of(items));
        when(needRepository.findById(19L)).thenReturn(Optional.of(hours));

        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed("alice", 15L, 2.5));
        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed("alice", 19L, 1.5));
        verify(fundingBasketRepository, never()).add(anyString(), anyLong(), anyDouble());
    }

    // By: Rumesh Gus
    @Test
    public void addNeed_moneyWithCents_allowed() {
        // Setup: $600 target, $100 funded
        Need need = new MonetaryNeed(17L, "Test Kits", "Kits", 600.0, 100.0);
        when(needRepository.findById(17L)).thenReturn(Optional.of(need));

        // Invoke
        fundingBasketService.addNeed("alice", 17L, 25.50);

        // Analyze
        verify(fundingBasketRepository).add("alice", 17L, 25.50);
    }

    // By: Rumesh Gus
    @Test
    public void getAmounts_returnsRepositoryAmounts() {
        when(fundingBasketRepository.getAmounts("alice")).thenReturn(Map.of(15L, 5.0));

        assertEquals(Map.of(15L, 5.0), fundingBasketService.getAmounts("alice"));
    }

    // By: Rumesh Gus
    @Test
    public void getBasket_returnsHelpersNeeds() {
        // Setup
        Need blankets = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);
        Need soap = new PhysicalNeed(2L, "Soap", "Bars of soap", 30, 0, 1.0);
        when(fundingBasketRepository.getBasket("alice")).thenReturn(List.of(1L, 2L));
        when(needRepository.findById(1L)).thenReturn(Optional.of(blankets));
        when(needRepository.findById(2L)).thenReturn(Optional.of(soap));

        // Invoke
        List<Need> results = fundingBasketService.getBasket("alice");

        // Analyze
        assertEquals(List.of(blankets, soap), results);
        verify(fundingBasketRepository).getBasket("alice");
    }

    // By: Rumesh Gus
    @Test
    public void getBasket_deletedNeed_skipped() {
        // Setup
        Need blankets = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);
        when(fundingBasketRepository.getBasket("alice")).thenReturn(List.of(1L, 99L));
        when(needRepository.findById(1L)).thenReturn(Optional.of(blankets));
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        // Invoke
        List<Need> results = fundingBasketService.getBasket("alice");

        // Analyze
        assertEquals(List.of(blankets), results);
    }

    // By: Rumesh Gus
    @Test
    public void getBasket_emptyBasket_emptyList() {
        // Setup
        when(fundingBasketRepository.getBasket("bob")).thenReturn(List.of());

        // Invoke
        List<Need> results = fundingBasketService.getBasket("bob");

        // Analyze
        assertTrue(results.isEmpty());
    }
}
