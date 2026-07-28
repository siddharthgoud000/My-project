package com.paypilot.exception;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Exception Handling
 * File          : GlobalExceptionHandler.java
 * Description   : Defines the Java component for GlobalExceptionHandler.
 * Author        : Siddharth
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * Centralised exception handling for the PayPilot REST API.
 *
 * Every handled exception is converted into a consistent JSON
 * {@link ErrorResponse} body with the appropriate HTTP status code,
 * so callers always receive a structured error instead of an
 * unhandled stack trace.
 */
/**
 * Represents the GlobalExceptionHandler Java component.
 *
 * @author Siddharth
 */

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 400 Bad Request - business validation failures.
     */
    @ExceptionHandler(BillValidationException.class)
    public ResponseEntity<ErrorResponse> handleBillValidation(
            BillValidationException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * 400 Bad Request - payment business validation (e.g. overpayment).
     */
    @ExceptionHandler(PaymentValidationException.class)
    public ResponseEntity<ErrorResponse> handlePaymentValidation(
            PaymentValidationException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * 400 Bad Request - invalid argument (e.g. malformed ID).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /**
     * 404 Not Found - requested bill does not exist.
     */
    @ExceptionHandler(BillNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBillNotFound(
            BillNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    /**
     * 409 Conflict - duplicate bill.
     */
    @ExceptionHandler(DuplicateBillException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateBill(
            DuplicateBillException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    /**
     * 409 Conflict - database constraint violations (e.g. unique/foreign key).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String detail = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();

        return build(HttpStatus.CONFLICT,
                "Database constraint violation: " + detail, request);
    }

    /**
     * 500 Internal Server Error - any unexpected, unhandled exception.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(
            Exception ex, HttpServletRequest request) {
        String detail = ex.getMessage();
        if (detail == null && ex.getCause() != null) {
            detail = ex.getCause().getMessage();
        }
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred: " + (detail != null ? detail : "Unknown error"), request);
    }

    /**
     * Builds the standard error response body.
     */
    private ResponseEntity<ErrorResponse> build(
            HttpStatus status, String message, HttpServletRequest request) {

        ErrorResponse body = new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                LocalDateTime.now());

        return ResponseEntity.status(status).body(body);
    }
}
