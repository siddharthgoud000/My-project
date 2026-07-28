/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : User
 *
 * Description   :
 * This entity represents a user in the PayPilot application.
 * It stores user account information, banking details,
 * and security-related data in the database.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;

/**
 * Maps this class to the 'users' table in the database.
 */
/**
 * Represents the User Java component.
 *
 * @author Yashaswini
 */

@Entity
@Table(name = "users")
@AllArgsConstructor
public class User {

    /** Unique identifier for each user. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** User's unique email address. */
    @Column(nullable = false, unique = true)
    private String email;

    /** Encrypted user password. */
    @Column(nullable = false, length = 255)
    private String password;

    /** User's full name. */
    private String name;

    /** User's PAN number. */
    private String panNumber;

    /** User's bank account number. */
    @Column(length = 30)
    private String bankAccountNumber;

    /** IFSC code of the user's bank. */
    private String ifscCode;

    /** Name of the user's bank. */
    private String bankingPartner;

    /** Number of failed login attempts. */
    private Integer failedAttempts;

    /** Indicates whether the account is locked. */
    private Boolean accountLocked;

    /** Time when the account was locked. */
    private LocalDateTime lockTime;

    /** Opaque session token (not persisted). */
    @Transient
    private String token;

    /**
     * Default constructor required by JPA.
     */
    public User() {
    }

    /**
     * Creates a new user with default security settings.
     *
     * @param id User ID.
     * @param email User's email address.
     * @param password Encrypted password.
     * @param name User's full name.
     * @param panNumber User's PAN number.
     * @param bankAccountNumber User's bank account number.
     * @param ifscCode User's bank IFSC code.
     * @param bankingPartner User's bank name.
     */
    public User(Long id, String email, String password, String name,
                String panNumber, String bankAccountNumber,
                String ifscCode, String bankingPartner) {

        this.id = id;
        this.email = email;
        this.password = password;
        this.name = name;
        this.panNumber = panNumber;
        this.bankAccountNumber = bankAccountNumber;
        this.ifscCode = ifscCode;
        this.bankingPartner = bankingPartner;

        /** Initialize account security values. */
        this.failedAttempts = 0;
        this.accountLocked = false;
    }

    /** -------------------- Getters and Setters -------------------- */

    /**
     * Returns the user ID.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user ID.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the user's email.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the encrypted password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the encrypted password.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the user's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the user's name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the user's PAN number.
     */
    public String getPanNumber() {
        return panNumber;
    }

    /**
     * Sets the user's PAN number.
     */
    public void setPanNumber(String panNumber) {
        this.panNumber = panNumber;
    }

    /**
     * Returns the user's bank account number.
     */
    public String getBankAccountNumber() {
        return bankAccountNumber;
    }

    /**
     * Sets the user's bank account number.
     */
    public void setBankAccountNumber(String bankAccountNumber) {
        this.bankAccountNumber = bankAccountNumber;
    }

    /**
     * Returns the IFSC code.
     */
    public String getIfscCode() {
        return ifscCode;
    }

    /**
     * Sets the IFSC code.
     */
    public void setIfscCode(String ifscCode) {
        this.ifscCode = ifscCode;
    }

    /**
     * Returns the bank name.
     */
    public String getBankingPartner() {
        return bankingPartner;
    }

    /**
     * Sets the bank name.
     */
    public void setBankingPartner(String bankingPartner) {
        this.bankingPartner = bankingPartner;
    }

    /**
     * Returns the number of failed login attempts.
     */
    public Integer getFailedAttempts() {
        return failedAttempts;
    }

    /**
     * Updates the failed login attempts.
     */
    public void setFailedAttempts(Integer failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    /**
     * Returns whether the account is locked.
     */
    public Boolean getAccountLocked() {
        return accountLocked;
    }

    /**
     * Locks or unlocks the user account.
     */
    public void setAccountLocked(Boolean accountLocked) {
        this.accountLocked = accountLocked;
    }

    /**
     * Returns the account lock time.
     */
    public LocalDateTime getLockTime() {
        return lockTime;
    }

    /**
     * Sets the account lock time.
     */
    public void setLockTime(LocalDateTime lockTime) {
        this.lockTime = lockTime;
    }

    /**
     * Returns the opaque session token.
     */
    public String getToken() {
        return token;
    }

    /**
     * Sets the opaque session token.
     */
    public void setToken(String token) {
        this.token = token;
    }
}
