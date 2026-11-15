package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.Donation;
import com.ufund.api.ufundapi.repository.DonationRepository;

/**
 * Test DonationService class
 * @author Team 1A
 */
@Tag("Service-tier")
class DonationServiceTest {
    private DonationRepository donationRepository;
    private DonationService donationService;

    @BeforeEach 
    void setUp() {
        donationRepository = mock(DonationRepository.class);
        donationService = new DonationService(donationRepository);
    }

    @Test 
    void getHelpers_returnTotalDonationsPerHelper() {
        when(donationRepository.findByNeedId(1L)).thenReturn(List.of(
            new Donation(1L, "alice", 25.0),
            new Donation(1L, "bob", 10.0)));
        
        Map<String, Double> result = donationService.getHelpers(1L);
        
        assertEquals(Map.of("alice", 25.0, "bob", 10.0), result);
        verify(donationRepository).findByNeedId(1L);
    }

    @Test 
    void getHelpers_repeatDonor_amountsSummed() {
        when(donationRepository.findByNeedId(1L)).thenReturn(List.of(
            new Donation(1L, "alice", 10.0),
            new Donation(1L, "bob", 5.5),
            new Donation(1L, "alice", 15.0))); 
            
            Map<String, Double> result = donationService.getHelpers(1L);

            assertEquals(2, result.size());
            assertEquals(25.0, result.get("alice"));
            assertEquals(5.5, result.get("bob"));
    }

    @Test 
    void getHelpers_keepsFirstDonationOrder() {
        when(donationRepository.findByNeedId(1L)).thenReturn(List.of(
            new Donation(1L, "bob", 1.0),
            new Donation(1L, "alice", 2.0),
            new Donation(1L, "bob", 3.0))); 

        Map<String, Double> result = donationService.getHelpers(1L);

        assertEquals(List.of("bob", "alice"), List.copyOf(result.keySet()));
    }

    @Test 
    void getHelpers_noDonations_emptyMap(){
        when(donationRepository.findByNeedId(1L)).thenReturn(List.of());

        Map<String, Double> result = donationService.getHelpers(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(donationRepository).findByNeedId(1L);
    }

    @Test 
    void getHelpers_repositoryThrows_exceptionPassedUp() {
        when(donationRepository.findByNeedId(1L)).thenThrow(new RuntimeException("Read Failed"));
        
        assertThrows(RuntimeException.class, () -> donationService.getHelpers(1L));

        verify(donationRepository).findByNeedId(1L);
    }

}
