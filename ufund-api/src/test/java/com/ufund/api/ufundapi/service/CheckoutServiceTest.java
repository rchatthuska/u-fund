
package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.*;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Tests the checkout service and how it handles funding needs.
 *
 * @author Team 1A
 */
class CheckoutServiceTest {

    private FundingBasketRepository baskets;
    private NeedRepository needs;
    private CheckoutService checkout;

    /**
     * Creates mock repositories and a checkout service before each test.
     */
    @BeforeEach
    void setUp() {
        baskets = mock(FundingBasketRepository.class);
        needs = mock(NeedRepository.class);
        checkout = new CheckoutService(baskets, needs);
    }

    /**
     * Tests that checking out an empty basket returns EMPTY
     * without updating any needs.
     */
    @Test
    void checkout_emptyBasket() {
        // Start with an empty basket
        when(baskets.getBasket("alice")).thenReturn(List.of());

        CheckoutService.Result result = checkout.checkout("alice");

        // Make sure nothing was updated or cleared
        assertEquals(CheckoutService.Result.EMPTY, result);
        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that checkout fully provides a physical need.
     */
    @Test
    void checkout_physicalNeedSuccess() {
        // Create a need that is only partially provided
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 5, 15.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        CheckoutService.Result result = checkout.checkout("alice");

        // Make sure the need is fully provided
        assertEquals(CheckoutService.Result.SUCCESS, result);
        verify(needs).updateAllAtomically(argThat(changes -> {
            if (changes.size() != 1 ||
                    !(changes.get(0) instanceof PhysicalNeed)) {
                return false;
            }

            PhysicalNeed updated = (PhysicalNeed) changes.get(0);
            return updated.getQuantityProvided() == 20 &&
                    updated.isFulfilled();
        }));

        // Basket should be cleared after checkout
        verify(baskets).clear("alice");
    }

    /**
     * Tests that checkout fully funds a monetary need.
     */
    @Test
    void checkout_monetaryNeedSuccess() {
        MonetaryNeed need = new MonetaryNeed(
                2L, "Heating", "Bills", 500.0, 100.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(2L));
        when(needs.findById(2L)).thenReturn(Optional.of(need));

        checkout.checkout("alice");

        // Check that the funded amount reaches the target
        verify(needs).updateAllAtomically(argThat(changes -> {
            MonetaryNeed updated = (MonetaryNeed) changes.get(0);
            return updated.getAmountFunded() == 500.0 &&
                    updated.isFulfilled();
        }));

        verify(baskets).clear("alice");
    }

    /**
     * Tests that checkout completes the required volunteer hours.
     */
    @Test
    void checkout_volunteerNeedSuccess() {
        VolunteerNeed need = new VolunteerNeed(
                3L, "Cleanup", "Park", 10, 2);

        when(baskets.getBasket("alice")).thenReturn(List.of(3L));
        when(needs.findById(3L)).thenReturn(Optional.of(need));

        checkout.checkout("alice");

        // Check that all volunteer hours are pledged
        verify(needs).updateAllAtomically(argThat(changes -> {
            VolunteerNeed updated = (VolunteerNeed) changes.get(0);
            return updated.getHoursPledged() == 10 &&
                    updated.isFulfilled();
        }));

        verify(baskets).clear("alice");
    }

    /**
     * Tests that checkout fails when a need cannot be found.
     */
    @Test
    void checkout_missingNeedFails() {
        // Add a need ID that does not exist
        when(baskets.getBasket("alice")).thenReturn(List.of(99L));
        when(needs.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CheckoutService.UnfundableException.class,
                () -> checkout.checkout("alice"));

        // No changes should be saved
        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that checkout rejects needs that are already fulfilled.
     */
    @Test
    void checkout_alreadyFulfilledFails() {
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 20, 15.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        assertThrows(CheckoutService.UnfundableException.class,
                () -> checkout.checkout("alice"));

        // The fulfilled need should not be changed
        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that the same need cannot appear twice during checkout.
     */
    @Test
    void checkout_duplicateNeedFails() {
        when(baskets.getBasket("alice")).thenReturn(List.of(1L, 1L));

        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 0, 15.0);

        when(needs.findById(1L)).thenReturn(Optional.of(need));

        assertThrows(CheckoutService.UnfundableException.class,
                () -> checkout.checkout("alice"));

        // No updates should happen if there is a duplicate
        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that the basket is not cleared when saving needs fails.
     */
    @Test
    void checkout_saveErrorDoesNotClearBasket() {
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 0, 15.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        // Simulate an error when saving the updated needs
        doThrow(new RuntimeException("Save failed"))
                .when(needs).updateAllAtomically(anyList());

        assertThrows(RuntimeException.class,
                () -> checkout.checkout("alice"));

        // Basket should remain unchanged
        verify(baskets, never()).clear(anyString());
    }
}
