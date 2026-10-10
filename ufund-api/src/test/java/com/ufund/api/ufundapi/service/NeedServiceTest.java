package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.entity.VolunteerNeed;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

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


    // By: Thomas Wilson
    @Test
    void testSearchGetsEntries() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findByNameContaining("a")).thenReturn(needs);

        List<Need> response = needService.search("a");

        assertEquals(needs, response);

        verify(needRepository).findByNameContaining("a");
    }

    // By: Thomas Wilson
    @Test
    void testSearchReturnsEmptyList() {
        when(needRepository.findByNameContaining("asdf")).thenReturn(List.of());

        List<Need> response = needService.search("asdf");

        assertTrue(response.isEmpty());

        verify(needRepository).findByNameContaining("asdf");
    }

    // By: Thomas Wilson
    @Test
    void testSearchThorwsError() {
        when(needRepository.findByNameContaining(null)).thenThrow(new RuntimeException());

        assertThrows(RuntimeException.class, () -> needService.search(null));

        verify(needRepository).findByNameContaining(null);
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

    // By: Maksim Straus
    @Test
    void testDeleteReturnsFalseWhenRepositoryThrowsException() {
        Need need = mock(Need.class);

        when(needRepository.findById(1L)).thenReturn(Optional.of(need));
        doThrow(new RuntimeException("Database error")).when(needRepository).delete(1L);

        boolean result = needService.delete(1L);

        assertFalse(result);

        verify(needRepository).findById(1L);
        verify(needRepository).delete(1L);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdatePhysicalNeedReturnsUpdated(){
        PhysicalNeed existing = new PhysicalNeed(1L, "Blankets", 
        "Warm", 20, 0, 15.0);

        PhysicalNeed changed = new PhysicalNeed(null, "Wool Blankets", 
        "Thick", 40, 5, 20.0);
    
        when(needRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(needRepository.update(1L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(1L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(1L);
        verify(needRepository).update(1L, changed);
    }

    // By: Adnan Heganovic
    void testUpdateMonetaryNeedReturnsUpdated(){
        MonetaryNeed existing = new MonetaryNeed(2L, "Cleaning Up Fund", 
        "Payment", 500, 0);

        MonetaryNeed changed = new MonetaryNeed(2L, "Cleaning Up Fund", 
        "Payment", 600, 150);
    
        when(needRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(needRepository.update(2L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(2L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(2L);
        verify(needRepository).update(2L, changed);
    }

    // By: Adnan Heganovic
    void testUpdateVolunteerNeedReturnsUpdated(){
        VolunteerNeed existing = new VolunteerNeed(3L, "Cleaning Lake", 
        "Coast", 20, 0);

        VolunteerNeed changed = new VolunteerNeed(3L, "Cleaning Lake", 
        "Coast", 50, 10);
    
        when(needRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(needRepository.update(3L, changed)).thenReturn(changed);

        Optional<Need> result = needService.update(3L, changed);

        assertTrue(result.isPresent());
        assertEquals(changed, result.get());

        verify(needRepository).findById(3L);
        verify(needRepository).update(3L, changed);
    }

    // By: Adnan Heganovic
    void testUpdateReturnsEmptyWhenNotFound(){
        Need changed = mock(Need.class);

        when(needRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Need> result = needService.update(99L, changed);

        assertTrue(result.isEmpty());

        verify(needRepository).findById(99L);
        verify(needRepository, never()).update(anyLong(), any());
    }

    // By: Adnan Heganovic
    void testUpdateIncorrectType(){
        PhysicalNeed physical = new PhysicalNeed(1L, "Bucket", 
        "Large", 20, 0, 15.0);

        MonetaryNeed monetary = new MonetaryNeed(null, "Cleaning Up Fund", 
        "Payment", 500, 0);

        when(needRepository.findById(1L)).thenReturn(Optional.of(physical));
        when(needRepository.update(1L, monetary)).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class, () -> needService.update(1L, monetary));

        verify(needRepository).update(1L, monetary);
    }

    // By: Rumesh Gus
    @Test
    void testSearchReturnsMatchingNeeds() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findByNameContaining("bl")).thenReturn(needs);

        List<Need> result = needService.search("bl");

        assertEquals(needs, result);

        verify(needRepository).findByNameContaining("bl");
    }

    // By: Rumesh Gus
    @Test
    void testSearchReturnsEmptyList() {
        when(needRepository.findByNameContaining("asdf")).thenReturn(List.of());

        List<Need> result = needService.search("asdf");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(needRepository).findByNameContaining("asdf");
    }

    // By: Rumesh Gus
    @Test
    void testSearchEmptyTextReturnsAllNeeds() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needRepository.findByNameContaining("")).thenReturn(needs);

        List<Need> result = needService.search("");

        assertEquals(needs, result);

        verify(needRepository).findByNameContaining("");
    }

}
