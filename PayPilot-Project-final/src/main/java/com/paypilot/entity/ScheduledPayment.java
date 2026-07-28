/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity Management
 * Class         : ScheduledPayment
 *
 * Description   : Entity class mapping the 'scheduled_payments' database table.
 *                 Represents future scheduled payment transactions, tracking 
 *                 their execution date, payment method, and completion status.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */
package com.paypilot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA Entity representing a scheduled payment record in the PayPilot system.
 */
/**
 * Represents the ScheduledPayment Java component.
 *
 * @author Yashaswini
 */

@Entity
@Table(name = "scheduled_payments")
public class ScheduledPayment {

    /** Primary key identifier for the scheduled payment. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Unique identifier of the user who owns this scheduled payment. */
    private Long userId;

    /** Unique identifier of the associated bill entity. */
    private Long billId;

    /** The monetary amount scheduled to be paid. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    /** The scheduled date on which the payment will be executed. */
    @Column(name = "payment_date")
    private LocalDate scheduledDate;

    /** The mode of payment (e.g., UPI, CREDIT_CARD). Defaults to UPI. */
    private String paymentMethod = String.valueOf(PaymentMethod.UPI);

    /** Indicator whether the scheduled payment has been completed. Stored as 'Y'/'N' in DB. */
    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    @Convert(converter = BooleanToYNConverter.class)
    private Boolean isPaid = false;

    /**
     * Default no-argument constructor required by JPA.
     */
    public ScheduledPayment() {
    }

    /**
     * Parameterized constructor to instantiate a new scheduled payment.
     *
     * @param userId        the ID of the user owning this payment
     * @param billId        the ID of the associated bill
     * @param amount        the payment amount
     * @param scheduledDate the target payment execution date
     * @param paymentMethod the payment mode/method used
     */
    public ScheduledPayment(Long userId, Long billId, BigDecimal amount, LocalDate scheduledDate, String paymentMethod) {
        this.userId = userId;
        this.billId = billId;
        this.amount = amount;
        this.scheduledDate = scheduledDate;
        this.paymentMethod = paymentMethod;
        this.isPaid = false;
    }

    /**
     * Gets the payment completion status.
     *
     * @return {@code true} if the payment has been executed/paid; {@code false} otherwise
     */
    public Boolean getIsPaid() {
        return isPaid;
    }

    /**
     * Sets the payment completion status.
     *
     * @param status {@code true} to mark as paid, {@code false} otherwise
     */
    public void setIsPaid(Boolean status) {
        this.isPaid = status;
    }

    /**
     * Gets the unique entity ID.
     *
     * @return the scheduled payment primary key ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the unique entity ID.
     *
     * @param id the scheduled payment primary key ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets the associated user ID.
     *
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the associated user ID.
     *
     * @param userId the user ID to associate
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Gets the associated bill ID.
     *
     * @return the bill ID
     */
    public Long getBillId() {
        return billId;
    }

    /**
     * Sets the associated bill ID.
     *
     * @param billId the bill ID to associate
     */
    public void setBillId(Long billId) {
        this.billId = billId;
    }

    /**
     * Gets the payment amount.
     *
     * @return the monetary amount
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the payment amount.
     *
     * @param amount the monetary amount to set
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the scheduled payment date.
     *
     * @return the {@link LocalDate} of the scheduled payment
     */
    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    /**
     * Sets the scheduled payment date.
     *
     * @param scheduledDate the {@link LocalDate} to set
     */
    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    /**
     * Gets the payment method name.
     *
     * @return the payment method string
     */
    public String getPaymentMethod() {
        return paymentMethod;
    }

    /**
     * Sets the payment method name.
     *
     * @param paymentMethod the payment method string to set
     */
    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
