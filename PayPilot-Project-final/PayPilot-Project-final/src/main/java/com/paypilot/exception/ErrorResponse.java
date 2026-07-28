package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : ErrorResponse.java
 * Description   : Defines the Java component for ErrorResponse.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import java.time.LocalDateTime;

/**
 * Consistent JSON body returned for every handled error response.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp
) {
}
