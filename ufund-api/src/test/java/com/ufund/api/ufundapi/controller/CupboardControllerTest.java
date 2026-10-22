package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

class CupboardControllerTest {

    private NeedService needService;
    private AuthService authService;
    private CupboardController cupboardController;

    @BeforeEach
    void setUp() {
        needService = mock(NeedService.class);
        authService = mock(AuthService.class);
        cupboardController = new CupboardController(needService, authService);
    }

    @Test
    void testListReturnsAllNeeds() {
        Need need1 = mock(Need.class);
        Need need2 = mock(Need.class);

        List<Need> needs = List.of(need1, need2);

        when(needService.list()).thenReturn(needs);

        ResponseEntity<?> response = cupboardController.list(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).list();
    }

    @Test
    void testListReturnsEmptyList() {
        when(needService.list()).thenReturn(List.of());

        ResponseEntity<?> response = cupboardController.list(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(((List<?>) response.getBody()).isEmpty());

        verify(needService).list();
    }

    @Test
    void testListReturnsInternalServerError() {
        when(needService.list()).thenThrow(new RuntimeException());

        ResponseEntity<?> response = cupboardController.list(null);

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

        ResponseEntity<?> responseEmpty = cupboardController.search(null, "");
        ResponseEntity<?> responseNull = cupboardController.search(null, null);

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

        ResponseEntity<?> response = cupboardController.search(null, "a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(needs, response.getBody());

        verify(needService).search("a");
    }

    // By: Thomas Wilson

    @Test
    void testSearchReturnsEmptyList() {
        when(needService.search("asdf")).thenReturn(List.of());

        ResponseEntity<?> response = cupboardController.search(null, "asdf");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(((List<?>) response.getBody()).isEmpty());

        verify(needService).search("asdf");
    }

    // By: Thomas Wilson
    @Test
    void testSearchReturnsInternalServerError() {
        when(needService.search(null)).thenThrow(new RuntimeException());

        ResponseEntity<?> response = cupboardController.search(null, null);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).search(null);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNeed() {
        Need need = mock(Need.class);

        when(needService.get(1L)).thenReturn(Optional.of(need));

        ResponseEntity<?> response = cupboardController.get(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());

        verify(needService).get(1L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsNotFound() {
        when(needService.get(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = cupboardController.get(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).get(99L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsInternalServerError() {
        when(needService.get(1L)).thenThrow(new RuntimeException());

        ResponseEntity<?> response = cupboardController.get(1L);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        verify(needService).get(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsOk() {
        when(needService.delete(1L)).thenReturn(true);

        ResponseEntity<?> response = cupboardController.delete(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(needService).delete(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsNotFound() {
        when(needService.delete(99L)).thenReturn(false);

        ResponseEntity<?> response = cupboardController.delete(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).delete(99L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsInternalServerError() {
        when(needService.delete(1L)).thenThrow(new RuntimeException());

        ResponseEntity<?> response = cupboardController.delete(1L);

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

        ResponseEntity<?> response = cupboardController.update(1L, input);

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

        ResponseEntity<?> response = cupboardController.update(99L, input);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        verify(needService).update(99L, input);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsBadRequestOnIncorrectType(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new IllegalArgumentException());

        ResponseEntity<?> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(needService).update(1L, input);
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsBadRequestOnBlankName(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn(" ");

        ResponseEntity<?> response = cupboardController.update(1L, input);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(needService, never()).update(anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test 
    void testUpdateReturnsInternalServerError(){
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new RuntimeException());

        ResponseEntity<?> response = cupboardController.update(1L, input);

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
        ResponseEntity<?> response = cupboardController.create(need);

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
        ResponseEntity<?> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    public void create_missingName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, null, "Warm blankets", 10, 0, 12.5);

        // Invoke
        ResponseEntity<?> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(needService, never()).create(need);
    }

    @Test
    public void create_emptyName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, "", "Warm blankets", 10, 0, 12.5);

        // Invoke
        ResponseEntity<?> response = cupboardController.create(need);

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
        ResponseEntity<?> response = cupboardController.create(need);

        // Analyze
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testListHidesFulfilledNeedsFromHelpers() {
        Need open = mock(Need.class);
        Need fulfilled = mock(Need.class);
        when(fulfilled.isFulfilled()).thenReturn(true);
        when(needService.list()).thenReturn(List.of(open, fulfilled));
        when(authService.getUsername("helperToken")).thenReturn(Optional.of("bob"));
        when(authService.getRole("bob")).thenReturn(AuthService.HELPER_ROLE);

        ResponseEntity<?> response = cupboardController.list("Bearer helperToken");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(open), response.getBody());
    }

    @Test
    void testListHidesFulfilledNeedsWhenLoggedOut() {
        Need open = mock(Need.class);
        Need fulfilled = mock(Need.class);
        when(fulfilled.isFulfilled()).thenReturn(true);
        when(needService.list()).thenReturn(List.of(open, fulfilled));

        ResponseEntity<?> response = cupboardController.list(null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(open), response.getBody());
    }

    @Test
    void testListShowsFulfilledNeedsToManager() {
        Need open = mock(Need.class);
        Need fulfilled = mock(Need.class);
        when(fulfilled.isFulfilled()).thenReturn(true);
        when(needService.list()).thenReturn(List.of(open, fulfilled));
        when(authService.getUsername("adminToken")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        ResponseEntity<?> response = cupboardController.list("Bearer adminToken");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(open, fulfilled), response.getBody());
    }

    @Test
    void testSearchHidesFulfilledNeedsFromHelpers() {
        Need open = mock(Need.class);
        Need fulfilled = mock(Need.class);
        when(fulfilled.isFulfilled()).thenReturn(true);
        when(needService.search("a")).thenReturn(List.of(open, fulfilled));
        when(authService.getUsername("helperToken")).thenReturn(Optional.of("bob"));
        when(authService.getRole("bob")).thenReturn(AuthService.HELPER_ROLE);

        ResponseEntity<?> response = cupboardController.search("Bearer helperToken", "a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(open), response.getBody());
    }

    @Test
    void testSearchShowsFulfilledNeedsToManager() {
        Need open = mock(Need.class);
        Need fulfilled = mock(Need.class);
        when(fulfilled.isFulfilled()).thenReturn(true);
        when(needService.search("a")).thenReturn(List.of(open, fulfilled));
        when(authService.getUsername("adminToken")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        ResponseEntity<?> response = cupboardController.search("Bearer adminToken", "a");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(open, fulfilled), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void create_duplicateName_conflictWithMessage() {
        Need need = new PhysicalNeed(null, "Blankets", "Warm", 10, 0, 5.0);
        when(needService.create(need)).thenReturn(Optional.empty());

        ResponseEntity<?> response = cupboardController.create(need);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(Map.of("message", "A need named \"Blankets\" already exists"), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void create_blankName_badRequestWithMessage() {
        Need need = new PhysicalNeed(null, " ", "Warm", 10, 0, 5.0);

        ResponseEntity<?> response = cupboardController.create(need);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("message", "Need name is required"), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void update_changeType_badRequestWithMessage() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm", 10, 0, 5.0);
        when(needService.update(1L, need)).thenThrow(new IllegalArgumentException("Cannot mix different needs"));

        ResponseEntity<?> response = cupboardController.update(1L, need);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(Map.of("message", "The type of a need cannot be changed"), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void delete_missing_notFoundWithMessage() {
        when(needService.delete(99L)).thenReturn(false);

        ResponseEntity<?> response = cupboardController.delete(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals(Map.of("message", "Need not found"), response.getBody());
    }
}
