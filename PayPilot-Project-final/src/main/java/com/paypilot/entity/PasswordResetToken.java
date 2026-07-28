/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : PasswordResetToken
 *
 * Description   :
 * This entity stores OTP details used for the
 * Forgot Password process. It keeps track of
 * the user, generated OTP, and its expiry time.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Maps this class to the password_reset_token table.
 */
/**
 * Represents the PasswordResetToken Java component.
 *
 * @author Yashaswini
 */

@Entity
@Table(name = "password_reset_token")
public class PasswordResetToken {

    /** Unique identifier for each OTP record. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ID of the user who requested password reset. */
    private Long userId;

    /** One-Time Password (OTP) sent to the user. */
    private String OTP;

    /** Time when the OTP expires. */
    private LocalDateTime expiryDate;

    /** -------------------- Getters and Setters -------------------- */

    /**
     * Returns the token ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the token ID.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the user ID.
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user ID.
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the OTP.
     */
    public String getOTP() {
        return OTP;
    }

    /**
     * Sets the OTP.
     */
    public void setOTP(String oTP) {
        OTP = oTP;
    }

    /**
     * Returns the OTP expiry time.
     */
    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    /**
     * Sets the OTP expiry time.
     */
    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    /**
     * Checks whether the OTP has expired.
     *
     * @return true if the OTP is expired,
     *         otherwise false.
     */
    public boolean isExpired() {

        /** Compare the expiry time with the current system time. */
        return LocalDateTime.now().isAfter(expiryDate);
    }
}
