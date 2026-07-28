package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : DuplicateBillException.java
 * Description   : Defines the Java component for DuplicateBillException.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Thrown when an operation would create a duplicate bill. Mapped to HTTP 409.
 */
/**
 * Represents the DuplicateBillException Java component.
 *
 * @author Siddharth
 */

public class DuplicateBillException extends RuntimeException {

    public DuplicateBillException(String message) {
        super(message);
    }
}
