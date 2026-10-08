package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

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

        List<Need> result = needService.list();

        assertEquals(needs, result);

        verify(needRepository).findAll();
    }

    @Test
    void testListReturnsEmptyList() {
        when(needRepository.findAll()).thenReturn(List.of());

        List<Need> result = needService.list();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(needRepository).findAll();
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNeed() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        Optional<Need> result = needService.get(1L);

        assertTrue(result.isPresent());
        assertEquals(need, result.get());

        verify(needRepository).findById(1L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsEmptyWhenNotFound() {
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = needService.get(99L);

        assertTrue(result.isEmpty());

        verify(needRepository).findById(99L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsTrue() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));

        boolean result = needService.delete(1L);

        assertTrue(result);

        verify(needRepository).findById(1L);
        verify(needRepository).delete(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsFalseWhenNotFound() {
        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        boolean result = needService.delete(99L);

        assertFalse(result);

        verify(needRepository).findById(99L);
        verify(needRepository, never()).delete(anyLong());
    }
}
