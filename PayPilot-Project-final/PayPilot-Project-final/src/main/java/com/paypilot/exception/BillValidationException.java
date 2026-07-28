package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : BillValidationException.java
 * Description   : Defines the Java component for BillValidationException.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Thrown when bill data fails business validation (e.g. empty title,
 * non-positive amount, missing due date). Mapped to HTTP 400.
 */
/**
 * Represents the BillValidationException Java component.
 *
 * @author Siddharth
 */

public class BillValidationException extends RuntimeException {

    public BillValidationException(String message) {
        super(message);
    }
}
