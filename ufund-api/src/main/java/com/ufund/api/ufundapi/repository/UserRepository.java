package com.ufund.api.ufundapi.repository;

import java.util.Optional;
import com.ufund.api.ufundapi.entity.User;

/**
 * Defines the operations used to store U-Fund accounts.
 *
 * @author Team 1A
 */

public interface UserRepository {
    /**
     * Finds an account by username.
     *
     * @param username name of the user
     * @return the user, or empty if no account has that name
     */
    Optional<User>get (String username);

    /**
     * Saves a new account.
     *
     * @param user the account to save
     * @return true if it was saved, false if the username is already taken
     */
    boolean create(User user);

    /**
     * Replaces an existing account, e.g. after a password change.
     *
     * @param user the account with its new values
     * @return true if it was updated, false if no account has that username
     */
    boolean update(User user);
    
}
