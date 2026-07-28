/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Scheduled Payment Management
 * Class         : ScheduledPaymentController
 *
 * Description   : REST controller providing endpoints to manage scheduled 
 *                 payments, view upcoming/past history, mark status, and 
 *                 cascade-delete associated bills.
 *
 * Author        : Mahesh
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */
package com.paypilot.controller;

import com.paypilot.entity.ScheduledPayment;
import com.paypilot.service.ScheduledPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing scheduled payment operations in the PayPilot system.
 */
/**
 * Represents the ScheduledPaymentController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api/scheduled-payments")
@CrossOrigin(origins = "*")
public class ScheduledPaymentController {

    @Autowired
    private ScheduledPaymentService scheduledPaymentService;

    /**
     * Schedules a new payment in the system.
     *
     * @param payment the {@link ScheduledPayment} entity containing payment details
     * @return {@link ResponseEntity} containing the saved {@link ScheduledPayment} entity
     */
    @PostMapping
    public ResponseEntity<ScheduledPayment> schedulePayment(@RequestBody ScheduledPayment payment) {
        ScheduledPayment savedPayment = scheduledPaymentService.schedulePayment(payment);
        return ResponseEntity.ok(savedPayment);
    }

    /**
     * Retrieves all scheduled payments.
     *
     * @return {@link ResponseEntity} containing a list of all {@link ScheduledPayment} records
     */
    @GetMapping
    public ResponseEntity<List<ScheduledPayment>> getAll() {
        return ResponseEntity.ok(scheduledPaymentService.getAllScheduledPayments());
    }

    /**
     * Retrieves all scheduled payments for a specific user.
     *
     * @param userId the unique identifier of the user
     * @return {@link ResponseEntity} containing a list of {@link ScheduledPayment} records associated with the user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ScheduledPayment>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(scheduledPaymentService.getPaymentsByUserId(userId));
    }

    /**
     * Retrieves all upcoming scheduled payments for a specific user.
     *
     * @param userId the unique identifier of the user
     * @return {@link ResponseEntity} containing a list of upcoming {@link ScheduledPayment} records
     */
    @GetMapping("/upcoming/{userId}")
    public ResponseEntity<List<ScheduledPayment>> getUpcomingPayments(@PathVariable Long userId) {
        return ResponseEntity.ok(scheduledPaymentService.getUpcomingPayments(userId));
    }

    /**
     * Retrieves the past payment history for a specific user.
     *
     * @param userId the unique identifier of the user
     * @return {@link ResponseEntity} containing a list of historical {@link ScheduledPayment} records
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<ScheduledPayment>> getPastPayments(@PathVariable Long userId) {
        return ResponseEntity.ok(scheduledPaymentService.getPastPayments(userId));
    }

    /**
     * Marks a scheduled payment status as paid by its ID.
     *
     * @param id the unique identifier of the scheduled payment to be marked as paid
     * @return {@link ResponseEntity} with a success message (200 OK) or an error message (400 Bad Request)
     */
    @PutMapping("/markPaid/{id}")
    public ResponseEntity<?> markScheduledPaymentAsPaid(@PathVariable Long id) {
        /** Let PaymentValidationException / BillNotFoundException / etc. propagate to */
        /** GlobalExceptionHandler, which maps each to its correct status (400/404/...) */
        /** with a clear message, instead of collapsing every failure into a 400 here. */
        scheduledPaymentService.setScheduledPaymentStatusPaid(id);
        return ResponseEntity.ok("Scheduled Payment has been paid.");
    }

    /**
     * Deletes a scheduled payment and cascades the deletion to all associated 
     * payments, scheduled payments, and the underlying bill record.
     *
     * @param id the unique identifier of the scheduled payment to delete
     * @return {@link ResponseEntity} with status 204 (No Content) on success, 
     *         404 (Not Found) if the record doesn't exist, or 500 (Internal Server Error) on failure
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayment(@PathVariable Long id) {
        ScheduledPayment sp = scheduledPaymentService.getById(id);
        if (sp == null) {
            return ResponseEntity.status(404).body("Scheduled payment not found: id=" + id);
        }

        /** cascades: payments -> scheduled -> reminders -> bill */
        /** Let BillNotFoundException / DataIntegrityViolationException / etc. propagate */
        /** to GlobalExceptionHandler, which maps each to its correct status, instead of */
        /** collapsing every failure into a 500 here. */
        scheduledPaymentService.deletePaymentAndBill(id);
        return ResponseEntity.noContent().build();
    }
}
