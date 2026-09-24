package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.repository.NeedRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * Contains business logic of the server.
 *
 * @author Dylan Masters
 */
@Service
public class NeedService {

    private final static Logger logger = LoggerFactory.getLogger(NeedService.class);

    private final NeedRepository needRepository;

    /**
     * See {@link com.heroes.api.heroesapi.service.HeroService#lock} for why this exists:
     * it prevents two simultaneous requests from corrupting the cupboard data.
     */
    private final Object lock = new Object();

    /**
     * Creates a service to handle business logic for needs
     *
     * @param needRepository {@link NeedRepository repository class} to interact with the
     *                       storage of need data and execute CRUD operations on it.<br/>
     *                       This dependency is found and injected by Spring Framework
     */
    public NeedService(NeedRepository needRepository) {
        this.needRepository = needRepository;
    }

    /**
     * Creates and saves a {@linkplain Need need} if a need with such name doesn't exist
     *
     * @param need {@linkplain Need need} to be created and saved
     * @return an Optional of a new {@link Need need} if a need with such name doesn't exist<br/>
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
     * Find a {@linkplain Need need} by a given id.
     *
     * @param id identifier of a {@linkplain Need need}
     * @return an Optional of a {@linkplain Need need} if a need with such id exists<br/>
     *         an empty Optional if a need with such id doesn't exist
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

    /**
     * Find all needs whose names contain a given text.
     *
     * @param text name filtering criteria for needs
     * @return a list of {@linkplain Need needs}. Can be empty if there are no matching needs.
     *         If the parameter is empty, returns the whole cupboard
     */
    public List<Need> list(String text) {
        List<Need> needs;
        synchronized (lock) {
            if (!StringUtils.hasText(text))
                needs = needRepository.findAll();
            else
                needs = needRepository.findByNameContaining(text);
        }
        logger.info("Needs found: {}", needs);
        return needs;
    }

    /**
     * Replace an existing {@linkplain Need need} with a new version.
     *
     * @param id   need's identifier
     * @param need need's new values
     * @return an Optional of a {@linkplain Need need} if the need with the given id exists
     *         and was updated successfully<br/>
     *         an empty Optional if a {@linkplain Need need} with such id didn't exist
     */
    public Optional<Need> update(Long id, Need need) {
        synchronized (lock) {
            Optional<Need> found = needRepository.findById(id);
            if (found.isEmpty()) {
                logger.warn("Need not found: {}", id);
                return Optional.empty();
            }
            Need updated = needRepository.update(id, need);
            logger.info("Need updated: {}", updated);
            return Optional.of(updated);
        }
    }

    /**
     * Delete a need with a given id.
     *
     * @param id need's id
     * @return true if a {@linkplain Need need} with such id existed and was deleted<br/>
     *         false if a {@linkplain Need need} with such id didn't exist
     */
    public boolean delete(Long id) {
        synchronized (lock) {
            Optional<Need> found = needRepository.findById(id);

            if (found.isEmpty()) {
                logger.warn("Need not found: {}", id);
                return false;
            }

            needRepository.delete(id);
            logger.info("Need deleted: {}", id);
            return true;
        }
    }

}