package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.exceptions.BadRequestException;
import com.ufund.api.ufundapi.controller.exceptions.NotFoundException;
import com.ufund.api.ufundapi.controller.exceptions.UnauthorizedException;
import com.ufund.api.ufundapi.entity.BasketRequest;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.service.AuthService;
import com.ufund.api.ufundapi.service.FundingBasketService;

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
        ResponseEntity<?> response = fundingBasketController.search(AUTH_TOKEN, "crew");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, ((List<?>) response.getBody()).size());
        verify(fundingBasketService).searchBasket("alice", "crew");
    }

    // By: Dylan Masters
    @Test
    public void search_emptyQuery_badRequest() {
        // Invoke & Analyze
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> fundingBasketController.search(AUTH_TOKEN, "   "));
        assertEquals("Search text is required", e.getMessage());
        verify(fundingBasketService, never()).searchBasket(anyString(), anyString());
    }

    // By: Dylan Masters
    @Test
    public void search_noMatches_okEmptyList() {
        // Setup
        when(fundingBasketService.searchBasket("alice", "zzz"))
                .thenReturn(List.of());

        // Invoke
        ResponseEntity<?> response = fundingBasketController.search(AUTH_TOKEN, "zzz");

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(((List<?>) response.getBody()).isEmpty());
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
        // Invoke & Analyze
        BadRequestException e = assertThrows(BadRequestException.class,
                () -> fundingBasketController.remove(AUTH_TOKEN, 0));
        assertEquals("Invalid need id", e.getMessage());
        verify(fundingBasketService, never()).removeNeed(anyString(), anyLong());
    }

    // By: Dylan Masters
    @Test
    public void remove_missingNeed_notFound() {
        // Setup
        when(fundingBasketService.removeNeed("alice", 999))
                .thenReturn(false);

        // Invoke & Analyze
        NotFoundException e = assertThrows(NotFoundException.class,
                () -> fundingBasketController.remove(AUTH_TOKEN, 999));
        assertEquals("Need is not in your basket", e.getMessage());
        verify(fundingBasketService).removeNeed("alice", 999);
    }

    // By: Adnan Heganovic
    @Test
    public void add_success() {
        Need need = new PhysicalNeed(1L, "Blankets",
                "Warm Blankets", 10, 0, 12.5);

        when(fundingBasketService.addNeed("alice", 1L, null)).thenReturn(Optional.of(need));

        ResponseEntity<?> response = fundingBasketController.add(AUTH_TOKEN, 1L, null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(need, response.getBody());
        verify(fundingBasketService).addNeed("alice", 1L, null);
    }

    // By: Adnan Heganovic
    @Test
    public void addNoAuthorization_Unauthorized() {
        when(authService.getUsername(null)).thenReturn(Optional.empty());

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.add(null, 1L, null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    public void addUnknownToken_Unauthorized() {
        when(authService.getUsername("stupid-token")).thenReturn(Optional.empty());

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.add("Bearer stupid-token", 1L, null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    public void addNotBearer_Unauthorized() {
        when(authService.getUsername(null)).thenReturn(Optional.empty());

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.add("helper-token", 1L, null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    public void addManagerLoggedIn_Unauthorized() {
        when(authService.getUsername("admin-token")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.add("Bearer admin-token", 1L, null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).addNeed(anyString(), anyLong(), any());
    }

    // By: Adnan Heganovic
    @Test
    public void addNeedNotFound_notFound() {
        when(fundingBasketService.addNeed("alice", 99L, null)).thenReturn(Optional.empty());

        NotFoundException e = assertThrows(NotFoundException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 99L, null));
        assertEquals("Need not found", e.getMessage());
        verify(fundingBasketService).addNeed("alice", 99L, null);
    }

    // By: Adnan Heganovic
    @Test
    public void addAlreadyInBasket_conflict() {
        when(fundingBasketService.addNeed("alice", 1L, null)).thenThrow(new IllegalStateException());

        assertThrows(IllegalStateException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 1L, null));
        verify(fundingBasketService).addNeed("alice", 1L, null);
    }

    // By: Adnan Heganovic
    @Test
    public void addNeedNotAvailable_badRequest() {
        when(fundingBasketService.addNeed("alice", 1l, null)).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 1L, null));
        verify(fundingBasketService).addNeed("alice", 1L, null);
    }

    // By: Adnan Heganovic
    @Test
    public void addInternalError_internalServerError() {
        when(fundingBasketService.addNeed("alice", 1L, null)).thenThrow(new IllegalArgumentException());

        assertThrows(IllegalArgumentException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 1L, null));
        verify(fundingBasketService).addNeed("alice", 1L, null);
    }

    // By: Rumesh Gus
    @Test
    public void get_helperLoggedIn_ok() {
        // Setup
        Need need = mock(Need.class);
        when(fundingBasketService.getBasket("alice")).thenReturn(List.of(need));

        // Invoke
        ResponseEntity<?> response = fundingBasketController.get(AUTH_TOKEN);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(need), response.getBody());
        verify(fundingBasketService).getBasket("alice");
    }

    // By: Rumesh Gus
    @Test
    public void get_noToken_unauthorized() {
        // Invoke & Analyze
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.get(null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).getBasket(anyString());
    }

    // By: Rumesh Gus
    @Test
    public void get_managerLoggedIn_unauthorized() {
        // Setup
        when(authService.getUsername("admin-token")).thenReturn(Optional.of("admin"));
        when(authService.getRole("admin")).thenReturn(AuthService.MANAGER_ROLE);

        // Invoke & Analyze
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.get("Bearer admin-token"));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).getBasket(anyString());
    }

    // By: Rumesh Gus
    @Test
    public void get_serviceThrows_internalServerError() {
        // Setup
        when(fundingBasketService.getBasket("alice")).thenThrow(new RuntimeException("boom"));

        // Invoke & Analyze
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> fundingBasketController.get(AUTH_TOKEN));
        assertEquals("boom", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void remove_noToken_unauthorized() {
        // Invoke & Analyze
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.remove(null, 19));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).removeNeed(anyString(), anyLong());
    }

    // By: Rumesh Gus
    @Test
    public void search_noToken_unauthorized() {
        // Invoke & Analyze
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.search(null, "crew"));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).searchBasket(anyString(), anyString());
    }

    // By: Rumesh Gus
    @Test
    public void add_usesLoggedInHelpersBasket() {
        // Setup
        when(authService.getUsername("bob-token")).thenReturn(Optional.of("bob"));
        when(authService.getRole("bob")).thenReturn(AuthService.HELPER_ROLE);
        Need need = mock(Need.class);
        when(fundingBasketService.addNeed("bob", 5L, null)).thenReturn(Optional.of(need));

        // Invoke
        ResponseEntity<?> response = fundingBasketController.add("Bearer bob-token", 5L, null);

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fundingBasketService).addNeed("bob", 5L, null);
        verify(fundingBasketService, never()).addNeed(eq("alice"), anyLong(), any());
    }

    // By: Rumesh Gus
    @Test
    public void add_withAmount_passesAmountToService() {
        // Setup
        Need need = mock(Need.class);
        when(fundingBasketService.addNeed("alice", 15L, 5.0)).thenReturn(Optional.of(need));

        // Invoke
        ResponseEntity<?> response = fundingBasketController.add(AUTH_TOKEN, 15L, new BasketRequest(5.0));

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(fundingBasketService).addNeed("alice", 15L, 5.0);
    }

    // By: Rumesh Gus
    @Test
    public void add_tooMuch_badRequestWithMessage() {
        // Setup
        when(fundingBasketService.addNeed("alice", 15L, 50.0))
                .thenThrow(new IllegalArgumentException("Only 20 more can be added for Trash Grabbers"));

        // Invoke & Analyze
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 15L, new BasketRequest(50.0)));
        assertEquals("Only 20 more can be added for Trash Grabbers", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void add_internalError_messageInBody() {
        when(fundingBasketService.addNeed("alice", 1L, null)).thenThrow(new RuntimeException("boom"));

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> fundingBasketController.add(AUTH_TOKEN, 1L, null));
        assertEquals("boom", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void amounts_helperLoggedIn_ok() {
        when(fundingBasketService.getAmounts("alice")).thenReturn(Map.of(15L, 5.0));

        ResponseEntity<?> response = fundingBasketController.amounts(AUTH_TOKEN);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of(15L, 5.0), response.getBody());
    }

    // By: Rumesh Gus
    @Test
    public void amounts_noToken_unauthorized() {
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.amounts(null));
        assertEquals("Helper login required", e.getMessage());
        verify(fundingBasketService, never()).getAmounts(anyString());
    }

    // By: Rumesh Gus
    @Test
    public void amounts_serviceFails_internalServerError() {
        when(fundingBasketService.getAmounts("alice")).thenThrow(new RuntimeException("boom"));

        RuntimeException e = assertThrows(RuntimeException.class,
                () -> fundingBasketController.amounts(AUTH_TOKEN));
        assertEquals("boom", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void remove_notInBasket_notFoundWithMessage() {
        when(fundingBasketService.removeNeed("alice", 999L)).thenReturn(false);

        NotFoundException e = assertThrows(NotFoundException.class,
                () -> fundingBasketController.remove(AUTH_TOKEN, 999));
        assertEquals("Need is not in your basket", e.getMessage());
    }

    // By: Rumesh Gus
    @Test
    public void get_noToken_unauthorizedWithMessage() {
        UnauthorizedException e = assertThrows(UnauthorizedException.class,
                () -> fundingBasketController.get(null));
        assertEquals("Helper login required", e.getMessage());
    }
}
