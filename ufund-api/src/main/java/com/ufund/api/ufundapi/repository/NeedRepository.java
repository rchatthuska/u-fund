package com.ufund.api.ufundapi.repository;

import java.util.List;
import java.util.Optional;

import com.ufund.api.ufundapi.entity.Need;

/**
 * Defines the interface for Need object persistence
 *
 * @author Team 1A
 */
public interface NeedRepository {

    /**
     * Creates and saves a {@linkplain Need need}
     *
     * @param need the {@link Need need} to create and save (id will be assigned)
     * @return the new {@link Need need}, with its assigned id
     */
    Need create(Need need);

    /**
     * Retrieves a {@linkplain Need need} with the given id
     *
     * @param id The id of the {@link Need need} to get
     * @return an {@link Optional} of a {@link Need need} object with the matching
     *         id<br/>
     *         {@link Optional#empty} if no {@link Need need} with a matching id is
     *         found
     */
    Optional<Need> findById(long id);

    /**
     * Retrieves all {@linkplain Need needs}
     *
     * @return A list of {@link Need need} objects, may be empty
     */
    List<Need> findAll();

    /**
     * Find a {@linkplain Need need} with the exact name
     *
     * @param name A name of the {@linkplain Need need} to look for
     * @return an {@link Optional} of a {@link Need need} object with the matching
     *         name<br/>
     *         {@link Optional#empty} if no {@link Need need} with a matching name
     *         is found
     */
    Optional<Need> findByName(String name);

    /**
     * Finds all {@linkplain Need needs} whose name contains the given text,
     * case-insensitive.
     *
     * @param text A text to match against
     * @return A list of {@link Need needs} whose names contain the given text, may
     *         be empty
     */
    List<Need> findByNameContaining(String text);

    /**
     * Updates and saves a {@linkplain Need need}
     *
     * @param id   identifier of the need to be updated
     * @param need the {@link Need need} containing the new values (its id will be
     *             set to id)
     * @return the updated {@link Need need}
     * @throws IllegalArgumentException if a need exists at id but types do not
     *                                  match
     */
    Need update(long id, Need need);

    /**
     * Deletes a {@linkplain Need need} with the given id
     *
     * @param id The id of the {@link Need need}
     */
    void delete(long id);

    /**
     * Updates multiple needs together.
     *
     * @param updatedNeeds List of needs to update
     */
    void updateAllAtomically(List<Need> updatedNeeds);

}
