package com.paypilot.repository;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Repository
 * File          : ScheduledPaymentRepository.java
 * Description   : Defines the repository interface for scheduled payments.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.ScheduledPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data JPA repository for managing {@link ScheduledPayment} entities.
 * <p>
 * Provides standard CRUD operations, bulk modifications, and custom JPQL queries
 * to fetch upcoming, past, and aggregated payment statistics.
 * </p>
 */
/**
 * Represents the ScheduledPaymentRepository Java component.
 *
 * @author Yashaswini
 */

public interface ScheduledPaymentRepository extends JpaRepository<ScheduledPayment, Long> {

    /**
     * Retrieves all scheduled payments created by a specific user.
     *
     * @param userId the ID of the target user
     * @return a list of all {@link ScheduledPayment} entities for the user
     */
    List<ScheduledPayment> findByUserId(Long userId);

    /**
     * Finds all payments scheduled for a specific date.
     *
     * @param scheduledDate the target execution date
     * @return a list of {@link ScheduledPayment} entities matching the date
     */
    List<ScheduledPayment> findByScheduledDate(LocalDate scheduledDate);

    /**
     * Deletes all scheduled payments associated with a specific bill.
     *
     * @param billId the ID of the bill whose payments should be removed
     */
    void deleteByBillId(Long billId);

    /**
     * Fetches unpaid payments scheduled for dates after today for a given user,
     * sorted by execution date.
     *
     * @param userId the ID of the user
     * @return a list of unpaid, future {@link ScheduledPayment} entities ordered chronologically
     */
    @Query("""
           SELECT sp
           FROM ScheduledPayment sp
           WHERE sp.userId = :userId
             AND sp.isPaid = false
             AND sp.scheduledDate > CURRENT_DATE
           ORDER BY sp.scheduledDate
           """)
    List<ScheduledPayment> getUpcomingPayments(@Param("userId") Long userId);

    /**
     * Fetches past payments for a given user.
     * A payment is considered "past" if its scheduled date has passed OR it has been paid.
     *
     * @param userId the ID of the user
     * @return a list of past/completed {@link ScheduledPayment} entities, sorted first by 
     *         payment status (unpaid before paid) and then by scheduled date
     */
    @Query("""
           SELECT sp
           FROM ScheduledPayment sp
           WHERE sp.userId = :userId
             AND (sp.scheduledDate < CURRENT_DATE OR sp.isPaid = true)
           ORDER BY sp.isPaid ASC, sp.scheduledDate ASC
           """)
    List<ScheduledPayment> getPastPayments(@Param("userId") Long userId);

    /**
     * Retrieves all payments for a specific user, organized by status and date.
     *
     * @param userId the ID of the user
     * @return a complete list of {@link ScheduledPayment} entities for the user,
     *         sorted with unpaid items first followed by date order
     */
    @Query("""
           SELECT sp
           FROM ScheduledPayment sp
           WHERE sp.userId = :userId
           ORDER BY sp.isPaid ASC, sp.scheduledDate ASC
           """)
    List<ScheduledPayment> getPaymentsByUserSorted(@Param("userId") Long userId);

    /**
     * Computes summary counts of overdue and upcoming unpaid payments for a user.
     * @param userId the ID of the user
     * @param reminderDate the upper boundary date for counting upcoming payments
     * @return an {@code Object[]} array containing two {@link Long} count values
     */
    @Query("""
           SELECT
             SUM(CASE WHEN sp.isPaid = false AND sp.scheduledDate < CURRENT_DATE THEN 1 ELSE 0 END),
             SUM(CASE WHEN sp.isPaid = false AND sp.scheduledDate BETWEEN CURRENT_DATE AND :reminderDate THEN 1 ELSE 0 END)
           FROM ScheduledPayment sp
           WHERE sp.userId = :userId
           """)
    Object[] getOverdueAndUpcomingCounts(@Param("userId") Long userId,
                                         @Param("reminderDate") LocalDate reminderDate);

    /**
     * Deletes a single scheduled payment matching an exact combination of bill ID, 
     * amount, payment method, and scheduled date.
     *
     * @param billId the ID of the associated bill
     * @param amount the exact transaction amount
     * @param paymentMethod the payment method string (e.g., "CREDIT_CARD", "ACH")
     * @param scheduledDate the execution date of the payment
     * @return the total number of records deleted (typically 1 or 0)
     */
    @Modifying
    @Transactional
    int deleteByBillIdAndAmountAndPaymentMethodAndScheduledDate(
            Long billId,
            Double amount,
            String paymentMethod,
            LocalDate scheduledDate
    );
}
