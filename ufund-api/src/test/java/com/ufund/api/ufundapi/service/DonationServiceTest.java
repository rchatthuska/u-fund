package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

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
    void getHelpers_returnDonationsForNeed() {
        Donation donation1 = new Donation(1L, "alice", 25.0);
        Donation donation2 = new Donation(1L, "bob", 10.0);
    
        List<Donation> donations = List.of(donation1, donation2);

        when(donationRepository.findByNeedId(1L)).thenReturn(donations);

        List<Donation> result = donationService.getHelpers(1L);

        assertEquals(donations, result);
        
        verify(donationRepository).findByNeedId(1L);
    }

    @Test 
    void getHelpers_noDonations_emptyList(){
        when(donationRepository.findByNeedId(1L)).thenReturn(List.of());

        List<Donation> result = donationService.getHelpers(1L);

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
