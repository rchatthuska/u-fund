package com.ufund.api.ufundapi.repository;

import java.util.Optional;

import com.ufund.api.ufundapi.entity.Need;

/**
 * Defines the interface for Need object persistence
 *
 * @author Dylan Masters, Maksim Straus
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
     * Retrieves a {@linkplain Need Need} with the given id
     *
     * @param id The id of the {@link Need Need} to get
     *
     * @return an {@link Optional} of a {@link Need Need} object with the matching
     *         id<br/>
     *         {@link Optional#empty} if no {@link Need Need} with a matching id is
     *         found
     */
    Optional<Need> findById(long id);
}
