package com.paypilot.entity;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Entity
 * File          : Bill.java
 * Description   : Defines the Java component for Bill.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Maps this class to the bills table in the database.
 */
/**
 * Represents the Bill Java component.
 *
 * @author Yashaswini
 */

@Entity
@Table(name = "bills")
public class Bill {

    /** Unique identifier for each bill. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Title or name of the bill. */
    private String title;

    /** Category of the bill. */
    private String category = "Other";

    /** Bill amount. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    /** Due date of the bill. */
    @Column(name = "due_date")
    private LocalDate dueDate;

    /** ID of the user who owns the bill. */
    @Column(name = "user_id")
    private Long userId;

    /** Indicates whether the bill is recurring. */
    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    @Convert(converter = BooleanToYNConverter.class)
    private Boolean isRecurring = false;

    /** Frequency for recurring bills. */
    private String frequency = "One-time";

    /** Indicates whether the bill has been paid. */
    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    @Convert(converter = BooleanToYNConverter.class)
    private Boolean isPaid = false;

    /** Indicates whether reminders are snoozed. */
    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    @Convert(converter = BooleanToYNConverter.class)
    private Boolean snoozeReminders = false;

    /** Indicates whether auto payment is enabled. */
    @Column(nullable = false, columnDefinition = "CHAR(1) DEFAULT 'N'")
    @Convert(converter = BooleanToYNConverter.class)
    private Boolean autoPayEnabled = false;

    /** Next due date for recurring bills. */
    private LocalDate nextDueDate;

    /** Running total of amounts paid against this bill. */
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    /** Preferred payment method. */
    private String paymentMethod = String.valueOf(PaymentMethod.UPI);

    /**
     * Default constructor required by JPA.
     */
    public Bill() {
    }

    /**
     * Creates a new bill with the provided details.
     *
     * @param title Bill title.
     * @param category Bill category.
     * @param amount Bill amount.
     * @param dueDate Bill due date.
     * @param userId Owner of the bill.
     * @param isRecurring Indicates whether the bill repeats.
     * @param frequency Recurring frequency.
     * @param isPaid Payment status.
     * @param snoozeReminders Reminder status.
     * @param autoPayEnabled Auto payment status.
     * @param paymentMethod Preferred payment method.
     */
    public Bill(String title, String category, BigDecimal amount,
                LocalDate dueDate, Long userId,
                Boolean isRecurring, String frequency,
                Boolean isPaid, Boolean snoozeReminders,
                Boolean autoPayEnabled, String paymentMethod) {

        this.title = title;
        this.category = category;
        this.amount = amount;
        this.dueDate = dueDate;
        this.userId = userId;
        this.isRecurring = isRecurring;
        this.frequency = frequency;
        this.isPaid = isPaid;
        this.snoozeReminders = snoozeReminders;
        this.autoPayEnabled = autoPayEnabled;
        this.paymentMethod = paymentMethod;
    }

    /** -------------------- Getters and Setters -------------------- */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Boolean isRecurring() {
        return isRecurring;
    }

    public void setRecurring(Boolean recurring) {
        isRecurring = recurring;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public Boolean isPaid() {
        return isPaid;
    }

    public void setPaid(Boolean paid) {
        isPaid = paid;
    }

    public Boolean isSnoozeReminders() {
        return snoozeReminders;
    }

    public void setSnoozeReminders(Boolean snoozeReminders) {
        this.snoozeReminders = snoozeReminders;
    }

    public Boolean isAutoPayEnabled() {
        return autoPayEnabled;
    }

    public void setAutoPayEnabled(Boolean autoPayEnabled) {
        this.autoPayEnabled = autoPayEnabled;
    }

    public LocalDate getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(LocalDate nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
