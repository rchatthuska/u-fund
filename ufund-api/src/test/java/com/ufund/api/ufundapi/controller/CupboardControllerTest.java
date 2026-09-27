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
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needService.search("")).thenReturn(needs);
        when(needService.search(null)).thenReturn(needs);

        ResponseEntity<List<Need>> responseEmpty = cupboardController.search("");
        ResponseEntity<List<Need>> responseNull = cupboardController.search(null);

        assertEquals(HttpStatus.OK, responseEmpty.getStatusCode());
        assertEquals(needs, responseEmpty.getBody());
        assertEquals(HttpStatus.OK, responseNull.getStatusCode());
        assertEquals(needs, responseNull.getBody());

        verify(needService).search("");
        verify(needService).search(null);
    }

    @Test
    void testSearch() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needService.search("a")).thenReturn(needs);

        ResponseEntity<List<Need>> response = cupboardController.search("a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).search("a");
    }

    @Test
    void testSearchReturnsEmptyList() {
        when(needService.search("asdf")).thenReturn(List.of());

        ResponseEntity<List<Need>> response = cupboardController.search("asdf");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(needService).search("asdf");
    }

    @Test
    void testSearchReturnsInternalServerError() {
        when(needService.search(null)).thenThrow(new RuntimeException());

        ResponseEntity<List<Need>> response = cupboardController.search(null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).search(null);
    }
}