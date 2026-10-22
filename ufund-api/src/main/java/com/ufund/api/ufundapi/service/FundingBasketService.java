package com.ufund.api.ufundapi.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;

/**
 * Contains business logic for the Funding Basket.
 *
 * Provides searching and removal of {@linkplain Need needs}
 * from a helper's funding basket.
 *
 * @author Team 1A
 */
@Service
public class FundingBasketService {

    private final static Logger logger = LoggerFactory.getLogger(FundingBasketService.class);

    private final FundingBasketRepository fundingBasketRepository;
    private final NeedRepository needRepository;

    /**
     * Guards against two simultaneous requests corrupting basket data.
     */
    private final Object lock = new Object();

    /**
     * Creates a Funding Basket Service used to access basket data.
     *
     * @param fundingBasketRepository {@link FundingBasketRepository} to interact
     *                                with basket storage
     * @param needRepository          {@link NeedRepository} to retrieve full Need
     *                                objects
     */
    public FundingBasketService(FundingBasketRepository fundingBasketRepository,
            NeedRepository needRepository) {
        this.fundingBasketRepository = fundingBasketRepository;
        this.needRepository = needRepository;
    }

    /**
     * Gets every {@linkplain Need need} in the helper's funding basket.
     * Needs that were deleted from the cupboard are skipped.
     *
     * @param username The helper whose basket is being read
     * @return The needs in the basket. Can be empty.
     */
    public List<Need> getBasket(String username) {
        synchronized (lock) {
            List<Need> results = new ArrayList<>();

            for (long id : fundingBasketRepository.getBasket(username)) {
                Optional<Need> need = needRepository.findById(id);
                if (need.isPresent()) {
                    results.add(need.get());
                }
            }
            logger.info("Basket for helper {}: {}", username, results);
            return results;
        }
    }

    /**
     * Gets how much the helper wants to give to each need in their basket.
     *
     * @param username The helper whose basket is being read
     * @return Map of need ID to amount (items, dollars or hours). Can be empty.
     */
    public Map<Long, Double> getAmounts(String username) {
        synchronized (lock) {
            return fundingBasketRepository.getAmounts(username);
        }
    }

    /**
     * Searches the helper's funding basket for {@linkplain Need needs}
     * whose names contain the given text (case-insensitive).
     *
     * @param username The helper whose basket is being searched
     * @param text     The text to match against need names
     * @return A list of matching {@linkplain Need needs}. Can be empty.
     */
    public List<Need> searchBasket(String username, String text) {
        synchronized (lock) {
            var basketIds = fundingBasketRepository.getBasket(username);

            var results = basketIds.stream()
                    .map(id -> needRepository.findById(id).orElse(null))
                    .filter(Objects::nonNull)
                    .filter(n -> n.getName().toLowerCase().contains(text.toLowerCase()))
                    .collect(Collectors.toList());

            logger.info("Basket search for helper {} containing '{}': {}", username, text, results);

            return results;
        }
    }

    /**
     * Removes a {@linkplain Need need} from the helper's basket.
     *
     * @param username The helper whose basket is being modified
     * @param needId   The id of the need to remove
     * @return true if the need existed and was removed<br/>
     *         false if the need did not exist in the basket
     */
    public boolean removeNeed(String username, long needId) {
        synchronized (lock) {
            boolean removed = fundingBasketRepository.remove(username, needId);

            if (removed) {
                logger.info("Need {} removed from helper {}'s basket", needId, username);
            } else {
                logger.warn("Need {} not found in helper {}'s basket", needId, username);
            }

            return removed;
        }
    }

    /**
     * Adds a {@linkplain Need need} to the helper's basket, or adds more to it
     * if it is already there. The total in the basket can never be more than
     * what the need still requires.
     *
     * @param username The helper whose basket is being changed
     * @param needId   The need being added
     * @param amount   Items, dollars or hours to give. If null, whatever is
     *                 still needed is added.
     * @return The need, or empty if it does not exist
     * @throws IllegalArgumentException if the amount is not allowed, the need is
     *                                  fully funded, or the amount is more than
     *                                  needed
     * @throws IllegalStateException    if no amount was given and the basket
     *                                  already
     *                                  covers everything still needed
     */
    public Optional<Need> addNeed(String username, long needId, Double amount) {
        synchronized (lock) {
            Optional<Need> foundNeed = needRepository.findById(needId);
            if (foundNeed.isEmpty()) {
                logger.warn("Need not found: {}", needId);
                return Optional.empty();
            }

            Need need = foundNeed.get();
            if (need.isFulfilled()) {
                throw new IllegalArgumentException(need.getName() + " is already fully funded");
            }

            double inBasket = fundingBasketRepository.getAmounts(username).getOrDefault(needId, 0.0);
            double left = NeedFunding.remaining(need) - inBasket;

            // No amount means "everything that is still needed"
            if (amount == null) {
                if (left <= NeedFunding.EPSILON) {
                    logger.warn("Need {} already fully covered by helper {}'s basket",
                            needId, username);
                    throw new IllegalStateException("Your basket already covers everything still needed for "
                            + need.getName());
                }
                amount = left;
            }

            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be more than 0");
            }
            if (!NeedFunding.isValidAmount(need, amount)) {
                throw new IllegalArgumentException("Amount for " + need.getName() + " must be a whole number");
            }
            if (amount > left + NeedFunding.EPSILON) {
                throw new IllegalArgumentException("Only " + NeedFunding.describe(need, Math.max(0, left))
                        + " more can be added for " + need.getName());
            }

            fundingBasketRepository.add(username, needId, inBasket + amount);
            logger.info("Added {} of need {} to helper {}'s basket", amount, needId,
                    username);
            return foundNeed;

        }
    }
}
