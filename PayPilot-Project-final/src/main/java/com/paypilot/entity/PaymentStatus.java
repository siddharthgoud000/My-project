package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : PaymentStatus.java
 * Description   : Defines the Java component for PaymentStatus.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Represents the persisted lifecycle status of a {@link Payment} record.
 */
/**
 * Represents the PaymentStatus Java component.
 *
 * @author Yashaswini
 */

public enum PaymentStatus {

    /** Payment recorded but no amount applied yet (e.g. scheduled/zero). */
    PENDING,

    /** Partial amount applied; bill still has a remaining balance. */
    PARTIAL,

    /** Full amount applied; bill balance cleared. */
    COMPLETED,

    /** Payment failed or was rejected. */
    FAILED
}
