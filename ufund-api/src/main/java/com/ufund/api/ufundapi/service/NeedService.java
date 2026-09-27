package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Contains business logic of the server.
 *
 * @author Dylan Masters, Maksim Straus
 */
@Service
public class NeedService {

    private final static Logger logger = LoggerFactory.getLogger(NeedService.class);

    private final NeedRepository needRepository;

    /**
     * See {@link com.heroes.api.heroesapi.service.HeroService#lock} for why this
     * exists:
     * it prevents two simultaneous requests from corrupting the cupboard data.
     */
    private final Object lock = new Object();

    /**
     * Creates a service to handle business logic for needs
     *
     * @param needRepository {@link NeedRepository repository class} to interact
     *                       with the
     *                       storage of need data and execute CRUD operations on
     *                       it.<br/>
     *                       This dependency is found and injected by Spring
     *                       Framework
     */
    public NeedService(NeedRepository needRepository) {
        this.needRepository = needRepository;
    }

    /**
     * Creates and saves a {@linkplain Need need} if a need with such name doesn't
     * exist
     *
     * @param need {@linkplain Need need} to be created and saved
     * @return an Optional of a new {@link Need need} if a need with such name
     *         doesn't exist<br/>
     *         an empty Optional if a need with such name exists already
     */
    public Optional<Need> create(Need need) {
        synchronized (lock) {
            Optional<Need> existing = needRepository.findByName(need.getName());
            if (existing.isPresent()) {
                logger.warn("Need already exists: {}", existing.get());
                return Optional.empty();
            }
            Need created = needRepository.create(need);
            logger.info("Need created: {}", created);
            return Optional.of(created);
        }
    }

    /**
     * Find a {@linkplain Need Need} by a given id.
     *
     * @param id identifier of a {@linkplain Need Need}
     * @return an Optional of a {@linkplain Need Need} if a hero with such id
     *         exists<br/>
     *         an empty Optional if a Need with such id doesn't exist
     */
    public Optional<Need> get(long id) {
        synchronized (lock) {
            Optional<Need> need = needRepository.findById(id);
            if (need.isEmpty()) {
                logger.warn("Need not found: {}", id);
                return Optional.empty();
            }
            logger.info("Need found: {}", need.get());
            return need;
        }
    }
}
