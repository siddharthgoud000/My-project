/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Payment Management
 * Class         : PaymentController
 *
 * Description   : REST controller providing endpoints for managing immediate
 *                 payment records, fetching payments by user, and updating or
 *                 deleting existing transactions.
 *
 * Author        : Mahesh
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */
package com.paypilot.controller;

import com.paypilot.entity.Payment;
import com.paypilot.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing direct payment transactions in the PayPilot system.
 */
/**
 * Represents the PaymentController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;

    /**
     * Constructs a new {@link PaymentController} with the required payment service.
     *
     * @param service the {@link PaymentService} dependency for business logic execution
     */
    public PaymentController(PaymentService service) {
        this.service = service;
    }

    /**
     * Creates and records a new payment transaction.
     *
     * @param payment the {@link Payment} entity containing transaction details
     * @return the saved {@link Payment} entity
     */
    @PostMapping
    public Payment add(@RequestBody Payment payment) {
        return service.addPayment(payment);
    }

    /**
     * Retrieves all recorded payment transactions across the system.
     *
     * @return a {@link List} of all {@link Payment} records
     */
    @GetMapping
    public List<Payment> getAll() {
        return service.getAllPayments();
    }

    /**
     * Retrieves all payment transactions associated with a specific user.
     *
     * @param userId the unique identifier of the user
     * @return a {@link List} of {@link Payment} records for the given user ID
     */
    @GetMapping("/user/{userId}")
    public List<Payment> getByUser(@PathVariable Long userId) {
        return service.getPaymentsByUserId(userId);
    }

    /**
     * Retrieves a single payment transaction by its unique identifier.
     *
     * @param id the unique identifier of the payment
     * @return the {@link Payment} record for the given ID
     */
    @GetMapping("/{id}")
    public Payment getById(@PathVariable Long id) {
        return service.getPaymentById(id);
    }

    /**
     * Updates an existing payment record with new details.
     *
     * @param id the unique identifier of the payment to update
     * @param payment the updated {@link Payment} data
     * @return the updated {@link Payment} entity
     */
    @PutMapping("/{id}")
    public Payment update(@PathVariable Long id, @RequestBody Payment payment) {
        return service.updatePayment(id, payment);
    }

    /**
     * Deletes a payment record by its unique identifier.
     *
     * @param id the unique identifier of the payment to delete
     * @return a string message confirming successful deletion
     */
    @DeleteMapping("/{id}")
    public String deletePayment(@PathVariable Long id) {
        service.deletePayment(id);
        return "Payment deleted successfully";
    }
}
