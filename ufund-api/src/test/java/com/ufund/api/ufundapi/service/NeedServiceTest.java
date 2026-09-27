package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

        List<Need> result = needService.list(null);

        assertEquals(needs, result);

        verify(needRepository).findAll();
    }

    @Test
    void testListReturnsEmptyList() {
        when(needRepository.findAll()).thenReturn(List.of());

        List<Need> result = needService.list(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(needRepository).findAll();
    }
}