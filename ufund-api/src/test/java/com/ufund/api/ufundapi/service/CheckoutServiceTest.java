package com.ufund.api.ufundapi.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ufund.api.ufundapi.entity.MonetaryNeed;
import com.ufund.api.ufundapi.entity.PhysicalNeed;
import com.ufund.api.ufundapi.entity.VolunteerNeed;
import com.ufund.api.ufundapi.repository.DonationRepository;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;

/**
 * Tests the checkout service and how it handles funding needs.
 *
 * @author Team 1A
 */
class CheckoutServiceTest {

    private FundingBasketRepository baskets;
    private NeedRepository needs;
    private DonationRepository donations; 
    private CheckoutService checkout;

    /**
     * Creates mock repositories and a checkout service before each test.
     */
    @BeforeEach
    void setUp() {
        baskets = mock(FundingBasketRepository.class);
        needs = mock(NeedRepository.class);
        donations = mock(DonationRepository.class);
        checkout = new CheckoutService(baskets, needs, donations);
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
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 15.0));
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
        when(baskets.getAmounts("alice")).thenReturn(Map.of(2L, 400.0));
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
        when(baskets.getAmounts("alice")).thenReturn(Map.of(3L, 8.0));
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
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 5.0));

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
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 5.0));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        // Simulate an error when saving the updated needs
        doThrow(new RuntimeException("Save failed"))
                .when(needs).updateAllAtomically(anyList());

        assertThrows(RuntimeException.class,
                () -> checkout.checkout("alice"));

        // Basket should remain unchanged
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that checkout only gives the amount in the basket,
     * leaving the rest of the need open for other helpers.
     */
    @Test
    void checkout_partialAmount_needStillOpen() {
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 5, 15.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L));
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 4.0));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        checkout.checkout("alice");

        // 5 provided + 4 from the basket = 9 of 20
        verify(needs).updateAllAtomically(argThat(changes -> {
            PhysicalNeed updated = (PhysicalNeed) changes.get(0);
            return updated.getQuantityProvided() == 9 &&
                    !updated.isFulfilled();
        }));
        verify(baskets).clear("alice");
    }

    /**
     * Tests that checkout fails if someone else funded part of the need
     * and the basket amount no longer fits.
     */
    @Test
    void checkout_amountMoreThanLeftFails() {
        // Only 3 left, but the basket has 10
        PhysicalNeed need = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 17, 15.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L));
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 10.0));
        when(needs.findById(1L)).thenReturn(Optional.of(need));

        CheckoutService.UnfundableException e = assertThrows(
                CheckoutService.UnfundableException.class,
                () -> checkout.checkout("alice"));

        assertEquals("Only 3 more needed for Blankets, but your basket has 10."
                + " Update your basket and try again.", e.getMessage());
        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }

    /**
     * Tests that one bad need stops the whole checkout.
     */
    @Test
    void checkout_oneBadNeed_nothingFunded() {
        PhysicalNeed ok = new PhysicalNeed(
                1L, "Blankets", "Warm", 20, 0, 15.0);
        MonetaryNeed full = new MonetaryNeed(
                2L, "Heating", "Bills", 500.0, 500.0);

        when(baskets.getBasket("alice")).thenReturn(List.of(1L, 2L));
        when(baskets.getAmounts("alice")).thenReturn(Map.of(1L, 5.0, 2L, 50.0));
        when(needs.findById(1L)).thenReturn(Optional.of(ok));
        when(needs.findById(2L)).thenReturn(Optional.of(full));

        assertThrows(CheckoutService.UnfundableException.class,
                () -> checkout.checkout("alice"));

        verify(needs, never()).updateAllAtomically(anyList());
        verify(baskets, never()).clear(anyString());
    }
}
