package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.service.NeedService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CupboardControllerTest {

    private NeedService needService;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        needService = mock(NeedService.class);
        cupboardController = new CupboardController(needService);
    }

    @Test
    void testListReturnsAllNeeds() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needService.list()).thenReturn(needs);

        ResponseEntity<List<Need>> response = cupboardController.list();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).list();
    }

    @Test
    void testListReturnsEmptyList() {
        when(needService.list()).thenReturn(List.of());

        ResponseEntity<List<Need>> response = cupboardController.list();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(needService).list();
    }

    @Test
    void testListReturnsInternalServerError() {
        when(needService.list()).thenThrow(new RuntimeException());

        ResponseEntity<List<Need>> response = cupboardController.list();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).list();
    }

    @Test
    void testEmptySearchReturnsAll() {
        when(needService.search(null)).thenReturn(List.of());
        when(needService.search("")).thenReturn(List.of());

        var response = cupboardController.search(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        var responseTwo = cupboardController.search("");

        assertEquals(HttpStatus.OK, responseTwo.getStatusCode());
        assertNotNull(responseTwo.getBody());
        assertTrue(responseTwo.getBody().isEmpty());

        verify(needService).search(null);
    }

    @Test
    void testSearch() {

    }

    @Test
    void testSearchReturnsEmptyList() {

    }

    @Test
    void testSearchReturnsInternalServerError() {

    }
}