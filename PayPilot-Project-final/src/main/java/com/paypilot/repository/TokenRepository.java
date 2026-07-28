/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : TokenRepository
 *
 * Description   :
 * This repository provides database operations for
 * PasswordResetToken. It is used to store and retrieve
 * OTP records during the Forgot Password process.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.repository;

import com.paypilot.entity.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Performs database operations for PasswordResetToken.
 */
/**
 * Represents the TokenRepository Java component.
 *
 * @author Yashaswini
 */

public interface TokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * Retrieves all OTP records for the given user.
     * The latest token is returned first.
     *
     * @param id User ID.
     * @return List of password reset tokens.
     */
    List<PasswordResetToken> findByUserIdOrderByExpiryDateDesc(long id);
}
