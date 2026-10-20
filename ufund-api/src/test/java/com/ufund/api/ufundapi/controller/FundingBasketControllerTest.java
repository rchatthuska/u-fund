package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.FundingBasketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Test the Funding Basket Controller class
 *
 * @author Team 1A
 */
@Tag("Controller-tier")
public class FundingBasketControllerTest {

    private FundingBasketService fundingBasketService;
    private FundingBasketController fundingBasketController;

    @BeforeEach
    public void setUp() {
        fundingBasketService = mock(FundingBasketService.class);
        fundingBasketController = new FundingBasketController(fundingBasketService);
    }

    // By: Dylan Masters
    @Test
    public void search_validQuery_ok() {
        // Setup
        Need need = mock(Need.class);
        when(fundingBasketService.searchBasket(1, "crew"))
                .thenReturn(List.of(need));

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search("crew");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(fundingBasketService).searchBasket(1, "crew");
    }

    // By: Dylan Masters
    @Test
    public void search_emptyQuery_badRequest() {
        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search("   ");

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService, never()).searchBasket(anyLong(), anyString());
    }

    // By: Dylan Masters
    @Test
    public void search_noMatches_okEmptyList() {
        // Setup
        when(fundingBasketService.searchBasket(1, "zzz"))
                .thenReturn(List.of());

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search("zzz");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(fundingBasketService).searchBasket(1, "zzz");
    }

    // By: Dylan Masters
    @Test
    public void remove_validNeed_ok() {
        // Setup
        when(fundingBasketService.removeNeed(1, 19))
                .thenReturn(true);

        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(19);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fundingBasketService).removeNeed(1, 19);
    }

    // By: Dylan Masters
    @Test
    public void remove_invalidNeedId_badRequest() {
        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(0);

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService, never()).removeNeed(anyLong(), anyLong());
    }

    // By: Dylan Masters
    @Test
    public void remove_missingNeed_notFound() {
        // Setup
        when(fundingBasketService.removeNeed(1, 999))
                .thenReturn(false);

        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(999);

        // Analyze
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(fundingBasketService).removeNeed(1, 999);
    }
}
