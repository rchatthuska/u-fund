package com.ufund.api.ufundapi.controller;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.DonationService;
import com.ufund.api.ufundapi.service.NeedService;

/**
 * Test NeedHelpersController class
 * 
 * @author Team 1A
 */
@Tag("Controller-tier")
class NeedHelpersControllerTest {
    private NeedService needService;
    private DonationService donationService;
    private NeedHelpersController needHelpersController;

    @BeforeEach 
    void setUp() {
        needService = mock(NeedService.class);
        donationService = mock(DonationService.class);
        needHelpersController = new NeedHelpersController(needService, donationService);
    }
    
    @Test 
    void testGetHelpersReturnsHelpers() {
        Need need = mock(Need.class);
        
        Map<String, Double> totals = Map.of("alice", 25.0, "bob", 10.0);

        when(needService.get(1L)).thenReturn(Optional.of(need));
        when(donationService.getHelpers(1L)).thenReturn(totals);

        ResponseEntity<Map<String, Double>> response = needHelpersController.getHelpers(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(totals, response.getBody());
    
        verify(donationService).getHelpers(1L);
    }

    @Test 
    void testGetHelpersReturnsEmptyMap() {
        Need need = mock(Need.class);

        when(needService.get(1L)).thenReturn(Optional.of(need));
        when(donationService.getHelpers(1L)).thenReturn(Map.of());

        ResponseEntity<Map<String, Double>> response = needHelpersController.getHelpers(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(donationService).getHelpers(1L);
    }

    @Test 
    void testGetHelpersReturnNotFound() {
        when(needService.get(99L)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, 
            () -> needHelpersController.getHelpers(99L));

        assertEquals("Need not found", exception.getMessage());

        verify(donationService, never()).getHelpers(anyLong());
    }

    @Test
    void testGetHelpersReturnsInternalServerError() {
        Need need = mock(Need.class);

        when(needService.get(1L)).thenReturn(Optional.of(need));
        when(donationService.getHelpers(1L)).thenThrow(new RuntimeException("Read Failed"));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> needHelpersController.getHelpers(1L));

        assertEquals("Read Failed", exception.getMessage());
    }

    @Test 
    void testGetHelpersNeedLookupReturnsInternalServerError() {
        when(needService.get(1L)).thenThrow(new RuntimeException("Lookup failed"));

        assertThrows(RuntimeException.class, () -> needHelpersController.getHelpers(1L));

        verify(donationService, never()).getHelpers(anyLong());
    }

}
