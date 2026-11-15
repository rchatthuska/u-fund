package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.ConflictException;
import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.NeedService;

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

    // private helper to log in as manager for any tests requiring manager role
    @Test 
    private void loginAsManager(){
        when(authService.getUsername("adminToken")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);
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

        assertThrows(RuntimeException.class, () -> cupboardController.list(null));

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

        assertThrows(RuntimeException.class, () -> cupboardController.search(null, null));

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

        NotFoundException exception = assertThrows(NotFoundException.class, () -> cupboardController.get(99L));
        assertEquals("Need not found", exception.getMessage());

        verify(needService).get(99L);
    }

    // By: Maksim Straus
    @Test
    void testGetReturnsInternalServerError() {
        when(needService.get(1L)).thenThrow(new RuntimeException());

        assertThrows(RuntimeException.class, () -> cupboardController.get(1L));

        verify(needService).get(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsOk() {
        loginAsManager();
        when(needService.delete(1L)).thenReturn(true);

        ResponseEntity<?> response = cupboardController.delete("Bearer adminToken", 1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());

        verify(needService).delete(1L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsNotFound() {
        loginAsManager();
        when(needService.delete(99L)).thenReturn(false);

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> cupboardController.delete("Bearer adminToken", 99L));
        assertEquals("Need not found", exception.getMessage());

        verify(needService).delete(99L);
    }

    // By: Maksim Straus
    @Test
    void testDeleteReturnsInternalServerError() {
        loginAsManager();
        when(needService.delete(1L)).thenThrow(new RuntimeException());

        assertThrows(RuntimeException.class, () -> cupboardController.delete("Bearer adminToken", 1L));

        verify(needService).delete(1L);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateReturnsOk() {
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
    void testUpdateReturnsNotFound() {
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("PLACEHOLDER");
        when(needService.update(99L, input)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> cupboardController.update(99L, input));
        assertEquals("Need not found", exception.getMessage());    

        verify(needService).update(99L, input);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateReturnsBadRequestOnIncorrectType() {
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class, () -> cupboardController.update(1L, input));

        verify(needService).update(1L, input);
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateReturnsBadRequestOnBlankName() {
        Need input = mock(Need.class);

        when(input.getName()).thenReturn(" ");

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> cupboardController.update(1L, input));
        assertEquals("Need name is required", exception.getMessage());        

        verify(needService, never()).update(anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    void testUpdateReturnsInternalServerError() {
        Need input = mock(Need.class);

        when(input.getName()).thenReturn("Iron Bucket");
        when(needService.update(1L, input)).thenThrow(new RuntimeException());

        assertThrows(RuntimeException.class, () -> cupboardController.update(1L, input));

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

        // Invoke & Analyze
        assertThrows(ConflictException.class, () -> cupboardController.create(need));
    }

    @Test
    public void create_missingName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, null, "Warm blankets", 10, 0, 12.5);

        // Invoke & Analyze
        BadRequestException exception = assertThrows(BadRequestException.class, () -> cupboardController.create(need));
        assertEquals("Need name is required", exception.getMessage());
        verify(needService, never()).create(need);
    }

    @Test
    public void create_emptyName_badRequest() {
        // Setup
        Need need = new PhysicalNeed(null, "", "Warm blankets", 10, 0, 12.5);

        // Invoke & Analyze
        BadRequestException exception = assertThrows(BadRequestException.class, () -> cupboardController.create(need));
        assertEquals("Need name is required", exception.getMessage());
        verify(needService, never()).create(need);
    }

    @Test
    public void create_internalError_internalServerError() {
        // Setup
        Need need = new PhysicalNeed(null, "Blankets", "Warm blankets", 10, 0, 12.5);
        when(needService.create(need)).thenThrow(new RuntimeException());

        // Invoke & Analyze
        assertThrows(RuntimeException.class, () -> cupboardController.create(need));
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

        ConflictException e = assertThrows(ConflictException.class,
                () -> cupboardController.create(need));
        assertEquals("A need named \"Blankets\" already exists", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void create_blankName_badRequestWithMessage() {
        Need need = new PhysicalNeed(null, " ", "Warm", 10, 0, 5.0);

        BadRequestException e = assertThrows(BadRequestException.class,
                () -> cupboardController.create(need));
        assertEquals("Need name is required", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void update_changeType_badRequestWithMessage() {
        Need need = new PhysicalNeed(1L, "Blankets", "Warm", 10, 0, 5.0);
        when(needService.update(1L, need))
                .thenThrow(new IllegalArgumentException("The type of a need cannot be changed"));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> cupboardController.update(1L, need));
        assertEquals("The type of a need cannot be changed", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void delete_missing_notFoundWithMessage() {
        loginAsManager();
        when(needService.delete(99L)).thenReturn(false);

        NotFoundException e = assertThrows(NotFoundException.class,
                () -> cupboardController.delete("Bearer adminToken", 99L));
        assertEquals("Need not found", e.getMessage());
    }
}
