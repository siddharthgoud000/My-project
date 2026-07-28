package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : BillNotFoundException.java
 * Description   : Defines the Java component for BillNotFoundException.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

/**
 * Thrown when a bill cannot be located by its ID. Mapped to HTTP 404.
 */
/**
 * Represents the BillNotFoundException Java component.
 *
 * @author Siddharth
 */

public class BillNotFoundException extends RuntimeException {

    public BillNotFoundException(String message) {
        super(message);
    }
}
