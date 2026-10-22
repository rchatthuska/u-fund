package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.FundingBasketRepository;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.Optional;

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
     * @param needRepository          {@link NeedRepository} to retrieve full Need objects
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
    public List<Need> getBasket(String username){
        synchronized (lock){
            List<Need> results = new ArrayList<>();

            for (long id : fundingBasketRepository.getBasket(username)) {
                Optional<Need> need =  needRepository.findById(id);
                if(need.isPresent()){
                    results.add(need.get());
                }
            }
            logger.info("Basket for helper {}: {}", username, results);
            return results;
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

    public Optional<Need> addNeed(String username, long needId){
        synchronized (lock) {
            Optional<Need> foundNeed = needRepository.findById(needId);
            if (foundNeed.isEmpty()){
                logger.warn("Need not found: {}", needId);
                return Optional.empty();
            }

            if (fundingBasketRepository.contains(username, needId)){
                logger.warn("Need {} already in helper {}'s basket", 
                needId, username);
                throw new IllegalStateException("Need already in basket");
            }

            if (foundNeed.get().isFulfilled()){
                throw new IllegalArgumentException("Need is not available to fund");
            }

            fundingBasketRepository.add(username, needId);
            logger.info("Need {} added to helper {}'s basket", needId, 
            username);
            return foundNeed;

        }
    }
}
