/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : UserRepository
 *
 * Description   :
 * This repository provides database operations for
 * User. It is used to save, retrieve, and manage
 * user account information.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.repository;

import com.paypilot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Performs database operations for User.
 */
/**
 * Represents the UserRepository Java component.
 *
 * @author Yashaswini
 */

public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user using the email address.
     *
     * @param email User's registered email.
     * @return User details if found,
     *         otherwise an empty Optional.
     */
    Optional<User> findByEmail(String email);
}
