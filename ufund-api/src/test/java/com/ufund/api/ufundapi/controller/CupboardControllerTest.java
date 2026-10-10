package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.service.NeedService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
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

    // By: Thomas Wilson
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

    // By: Thomas Wilson
    @Test
    void testSearchGetsEntries() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needService.search("a")).thenReturn(needs);

        ResponseEntity<List<Need>> response = cupboardController.search("a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).search("a");
    }

    // By: Thomas Wilson

    @Test
    void testSearchReturnsEmptyList() {
        when(needService.search("asdf")).thenReturn(List.of());

        ResponseEntity<List<Need>> response = cupboardController.search("asdf");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(needService).search("asdf");
    }

    // By: Thomas Wilson
    @Test
    void testSearchReturnsInternalServerError() {
        when(needService.search(null)).thenThrow(new RuntimeException());

        ResponseEntity<List<Need>> response = cupboardController.search(null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).search(null);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNeed() {
        Need need = mock(Need.class);

        when(needService.get(1L)).thenReturn(Optional.of(need));

        ResponseEntity<Need> response = cupboardController.get(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());

        verify(needService).get(1L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNotFound() {
        when(needService.get(99L)).thenReturn(Optional.empty());

        ResponseEntity<Need> response = cupboardController.get(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).get(99L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsInternalServerError() {
        when(needService.get(1L)).thenThrow(new RuntimeException());

        ResponseEntity<Need> response = cupboardController.get(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).get(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsOk() {
        when(needService.delete(1L)).thenReturn(true);

        ResponseEntity<Void> response = cupboardController.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(needService).delete(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsNotFound() {
        when(needService.delete(99L)).thenReturn(false);

        ResponseEntity<Void> response = cupboardController.delete(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).delete(99L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsInternalServerError() {
        when(needService.delete(1L)).thenThrow(new RuntimeException());

        ResponseEntity<Void> response = cupboardController.delete(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).delete(1L);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsOk(){
        Need input = mock(Need.class);
        Need update = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenReturn(Optional.of(update));

        ResponseEntity<Need> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(update, response.getBody());

        verify(needService).update(1L, input);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsNotFound(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("PLACEHOLDER");
        when(needService.update(99L, input)).thenReturn(Optional.empty());

        ResponseEntity<Need> response = cupboardController.update(99L, input);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).update(99L, input);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsBadRequestOnIncorrectType(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new IllegalArgumentException());

        ResponseEntity<Need> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(needService).update(1L, input);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsBadRequestOnBlankName(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn(" ");

        ResponseEntity<Need> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(needService, never()).update(anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsInternalServerError(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new RuntimeException());

        ResponseEntity<Need> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).update(1L, input);
    }  

        // Unit Testing (individual) – Dylan
    // I wrote tests for CupboardController.create()

    @Test
    public void create_success() {
        // Setup
        Need need = new PhysicalNeed(99L, "Blankets", "Warm blankets", 10, 0, 12.5);

        when(needService.create(need)).thenReturn(Optional.of(need));

        // Invoke
        ResponseEntity<Need> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(need, response.getBody());
    }

    @Test
    public void create_duplicatedName_conflict() {
        // Setup
        Need need = new PhysicalNeed(99L, "Blankets", "Warm blankets", 10, 0, 12.5);

        when(needService.create(need)).thenReturn(Optional.empty());

        // Invoke
        ResponseEntity<Need> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    public void create_missingName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, null, "Warm blankets", 10, 0, 12.5);

        // Invoke
        ResponseEntity<Need> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(needService, never()).create(need);
    }

    @Test
    public void create_emptyName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, "", "Warm blankets", 10, 0, 12.5);

        // Invoke
        ResponseEntity<Need> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(needService, never()).create(need);
    }

    @Test
    public void create_internalError_internalServerError() {
        // Setup
        Need need = new PhysicalNeed(null, "Blankets", "Warm blankets", 10, 0, 12.5);
        when(needService.create(need)).thenThrow(new RuntimeException());

        // Invoke
        ResponseEntity<Need> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

}
