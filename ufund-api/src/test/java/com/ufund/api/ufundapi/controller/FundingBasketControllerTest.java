package com.ufund.api.ufundapi.controller;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.FundingBasketService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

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

    private static final String AUTH_TOKEN = "Bearer helper-token";
    private FundingBasketService fundingBasketService;
    private AuthService authService;
    private FundingBasketController fundingBasketController;

    @BeforeEach
    public void setUp() {
        fundingBasketService = mock(FundingBasketService.class);
        authService = mock(AuthService.class);
        fundingBasketController = new FundingBasketController(fundingBasketService, 
            authService);

        when(authService.getUsername("helper-token")).thenReturn(Optional.of("alice"));
        when(authService.getRole("alice")).thenReturn(AuthService.HELPER_ROLE);
    }

    // By: Dylan Masters
    @Test
    public void search_validQuery_ok() {
        // Setup
        Need need = mock(Need.class);
        when(fundingBasketService.searchBasket("alice", "crew"))
                .thenReturn(List.of(need));

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search(AUTH_TOKEN, "crew");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        verify(fundingBasketService).searchBasket("alice", "crew");
    }

    // By: Dylan Masters
    @Test
    public void search_emptyQuery_badRequest() {
        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search(AUTH_TOKEN, "   ");

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService, never()).searchBasket(anyString(), anyString());
    }

    // By: Dylan Masters
    @Test
    public void search_noMatches_okEmptyList() {
        // Setup
        when(fundingBasketService.searchBasket("alice", "zzz"))
                .thenReturn(List.of());

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search(AUTH_TOKEN, "zzz");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(fundingBasketService).searchBasket("alice", "zzz");
    }

    // By: Dylan Masters
    @Test
    public void remove_validNeed_ok() {
        // Setup
        when(fundingBasketService.removeNeed("alice", 19))
                .thenReturn(true);

        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(AUTH_TOKEN, 19);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fundingBasketService).removeNeed("alice", 19);
    }

    // By: Dylan Masters
    @Test
    public void remove_invalidNeedId_badRequest() {
        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(AUTH_TOKEN, 0);

        // Analyze
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService, never()).removeNeed(anyString(), anyLong());
    }

    // By: Dylan Masters
    @Test
    public void remove_missingNeed_notFound() {
        // Setup
        when(fundingBasketService.removeNeed("alice", 999))
                .thenReturn(false);

        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(AUTH_TOKEN, 999);

        // Analyze
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(fundingBasketService).removeNeed("alice", 999);
    }

    // By: Adnan Heganovic
    @Test 
    public void add_success(){
        Need need = new PhysicalNeed(1L, "Blankets", 
        "Warm Blankets", 10, 0, 12.5);

        when(fundingBasketService.addNeed("alice", 1L)).thenReturn(Optional.of(need));

        ResponseEntity<Need> response = fundingBasketController.add(AUTH_TOKEN, 
            1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
        verify(fundingBasketService).addNeed("alice", 1L);
    }

    // By: Adnan Heganovic
    @Test 
    public void addNoAuthorization_Unauthorized(){
        when(authService.getUsername(null)).thenReturn(Optional.empty());

        ResponseEntity<Need> response = fundingBasketController.add(null, 1L);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addUnknownToken_Unauthorized(){
        when(authService.getUsername("stupid-token")).thenReturn(Optional.empty());

        ResponseEntity<Need> response = fundingBasketController.add("Bearer stupid-token", 1L);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addNotBearer_Unauthorized(){
        when(authService.getUsername(null)).thenReturn(Optional.empty());

        ResponseEntity<Need> response = fundingBasketController.add("helper-token", 1L);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addManagerLoggedIn_Unauthorized(){
        when(authService.getUsername("admin-token")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        ResponseEntity<Need> response = fundingBasketController.add("Bearer admin-token", 1L);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong());
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeedNotFound_notFound(){
        when(fundingBasketService.addNeed("alice", 99L)).thenReturn(Optional.empty());

        ResponseEntity<Need> response = fundingBasketController.add(AUTH_TOKEN, 99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(fundingBasketService).addNeed("alice", 99L);
    }

    // By: Adnan Heganovic
    @Test 
    public void addAlreadyInBasket_conflict(){
        when(fundingBasketService.addNeed("alice", 1L)).thenThrow(new IllegalStateException());

        ResponseEntity<Need> response = fundingBasketController.add(AUTH_TOKEN, 1L);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        verify(fundingBasketService).addNeed("alice", 1L);
    }

    // By: Adnan Heganovic
    @Test 
    public void addNeedNotAvailable_badRequest(){
        when(fundingBasketService.addNeed("alice", 1l)).thenThrow(new IllegalArgumentException());

        ResponseEntity<Need> response = fundingBasketController.add(AUTH_TOKEN, 1L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService).addNeed("alice", 1L);
    }

    // By: Adnan Heganovic
    @Test
    public void addInternalError_internalServerError(){
        when(fundingBasketService.addNeed("alice", 1L)).thenThrow(new IllegalArgumentException());

        ResponseEntity<Need> response = fundingBasketController.add(AUTH_TOKEN, 1L);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(fundingBasketService).addNeed("alice", 1L);
    }

    // By: Rumesh Gus
    @Test
    public void get_helperLoggedIn_ok() {
        // Setup
        Need need = mock(Need.class);
        when(fundingBasketService.getBasket("alice")).thenReturn(List.of(need));

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.get(AUTH_TOKEN);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(need), response.getBody());
        verify(fundingBasketService).getBasket("alice");
    }

    // By: Rumesh Gus
    @Test
    public void get_noToken_unauthorized() {
        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.get(null);

        // Analyze
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).getBasket(anyString());
    }

    // By: Rumesh Gus
    @Test
    public void get_managerLoggedIn_unauthorized() {
        // Setup
        when(authService.getUsername("admin-token")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.get("Bearer admin-token");

        // Analyze
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).getBasket(anyString());
    }

    // By: Rumesh Gus
    @Test
    public void get_serviceThrows_internalServerError() {
        // Setup
        when(fundingBasketService.getBasket("alice")).thenThrow(new RuntimeException("boom"));

        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.get(AUTH_TOKEN);

        // Analyze
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    // By: Rumesh Gus
    @Test
    public void remove_noToken_unauthorized() {
        // Invoke
        ResponseEntity<?> response = fundingBasketController.remove(null, 19);

        // Analyze
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).removeNeed(anyString(), anyLong());
    }

    // By: Rumesh Gus
    @Test
    public void search_noToken_unauthorized() {
        // Invoke
        ResponseEntity<List<Need>> response = fundingBasketController.search(null, "crew");

        // Analyze
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        verify(fundingBasketService, never()).searchBasket(anyString(), anyString());
    }

    // By: Rumesh Gus
    @Test
    public void add_usesLoggedInHelpersBasket() {
        // Setup
        when(authService.getUsername("bob-token")).thenReturn(Optional.of("bob"));
        when(authService.getRole("bob")).thenReturn(AuthService.HELPER_ROLE);
        Need need = mock(Need.class);
        when(fundingBasketService.addNeed("bob", 5L)).thenReturn(Optional.of(need));

        // Invoke
        ResponseEntity<Need> response = fundingBasketController.add("Bearer bob-token", 5L);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fundingBasketService).addNeed("bob", 5L);
        verify(fundingBasketService, never()).addNeed(eq("alice"), anyLong());
    }
}
