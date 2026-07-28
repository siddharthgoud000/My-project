package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : PaymentValidationException.java
 * Description   : Defines the Java component for PaymentValidationException.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Thrown when a payment fails business validation (e.g. overpayment beyond the
 * bill's remaining balance). Mapped to HTTP 400.
 */
/**
 * Represents the PaymentValidationException Java component.
 *
 * @author Siddharth
 */

public class PaymentValidationException extends RuntimeException {

    public PaymentValidationException(String message) {
        super(message);
    }
}
