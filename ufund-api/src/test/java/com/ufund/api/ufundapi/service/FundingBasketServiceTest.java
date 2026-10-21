package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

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
        when(fundingBasketRepository.getBasket(1))
                .thenReturn(List.of(19L));

        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Shoreline Cleanup Crew");
        when(needRepository.findById(19L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket(1, "crew");

        // Analyze
        assertEquals(1, results.size());
        assertEquals(need, results.get(0));
        verify(fundingBasketRepository).getBasket(1);
        verify(needRepository).findById(19L);
    }

    // By: Dylan Masters
    @Test
    public void searchBasket_noMatches_returnsEmptyList() {
        // Setup
        when(fundingBasketRepository.getBasket(1))
                .thenReturn(List.of(19L));

        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Shoreline Cleanup Crew");
        when(needRepository.findById(19L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket(1, "zzz");

        // Analyze
        assertTrue(results.isEmpty());
        verify(fundingBasketRepository).getBasket(1);
        verify(needRepository).findById(19L);
    }

    // By: Dylan Masters
    @Test
    public void searchBasket_nullNeedInRepository_skipsNulls() {
        // Setup
        when(fundingBasketRepository.getBasket(1))
                .thenReturn(List.of(15L, 16L));

        when(needRepository.findById(15L)).thenReturn(Optional.empty());
        Need need = mock(Need.class);
        when(need.getName()).thenReturn("Crew");
        when(needRepository.findById(16L)).thenReturn(Optional.of(need));

        // Invoke
        List<Need> results = fundingBasketService.searchBasket(1, "crew");

        // Analyze
        assertEquals(1, results.size());
        assertEquals(need, results.get(0));
    }

    // By: Dylan Masters
    @Test
    public void removeNeed_existingNeed_returnsTrue() {
        // Setup
        when(fundingBasketRepository.remove(1, 19L))
                .thenReturn(true);

        // Invoke
        boolean result = fundingBasketService.removeNeed(1, 19L);

        // Analyze
        assertTrue(result);
        verify(fundingBasketRepository).remove(1, 19L);
    }

    // By: Dylan Masters
    @Test
    public void removeNeed_missingNeed_returnsFalse() {
        // Setup
        when(fundingBasketRepository.remove(1, 999L))
                .thenReturn(false);

        // Invoke
        boolean result = fundingBasketService.removeNeed(1, 999L);

        // Analyze
        assertFalse(result);
        verify(fundingBasketRepository).remove(1, 999L);
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeed_ValidNeed_success(){
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.contains(1L, 1L)).thenReturn(false);

        Optional<Need> result = fundingBasketService.addNeed(1L, 1L);

        assertTrue(result.isPresent());
        assertEquals(need, result.get());
        verify(fundingBasketRepository).add(1L, 1L);
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeed_NeedNotFound_empty(){
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = fundingBasketService.addNeed(1L, 99L);

        assertTrue(result.isEmpty());
        verify(fundingBasketRepository, never()).add(anyLong(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeed_AlreadyInBasket_throwsException(){
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.contains(1L, 1L)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> fundingBasketService.addNeed(1L, 1L));
        verify(fundingBasketRepository, never()).add(anyLong(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeed_FulfilledNeed_throwsException(){
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 10, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.contains(1L, 1L)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> fundingBasketService.addNeed(1L, 1L));
        verify(fundingBasketRepository, never()).add(anyLong(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeed_RepositoryFails_throwsException(){
        Need need = new PhysicalNeed(1L, "Blankets", "Warm Blankets", 10, 0, 12.5);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        when(fundingBasketRepository.contains(1L, 1L)).thenReturn(false);
        doThrow(new RuntimeException()).when(fundingBasketRepository).add(1L, 1L);

        assertThrows(RuntimeException.class, () -> fundingBasketService.addNeed(1L, 1L));
    }
}
