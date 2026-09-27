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

        when(needService.list(null)).thenReturn(needs);

        ResponseEntity<List<Need>> response =
                cupboardController.list(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).list(null);
    }

    @Test
    void testListReturnsEmptyList() {
        when(needService.list(null)).thenReturn(List.of());

        ResponseEntity<List<Need>> response =
                cupboardController.list(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(needService).list(null);
    }

    @Test
    void testListReturnsInternalServerError() {
        when(needService.list(null))
                .thenThrow(new RuntimeException());

        ResponseEntity<List<Need>> response =
                cupboardController.list(null);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                response.getStatusCode()
        );

        verify(needService).list(null);
    }
}