package com.paypilot.repository;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Repository
 * File          : PaymentRepository.java
 * Description   : Defines the repository interface for payment records.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/**
 * Spring Data JPA repository interface for managing {@link Payment} entities.
 */
/**
 * Represents the PaymentRepository Java component.
 *
 * @author Yashaswini
 */

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Retrieves all payment records associated with a specific user ID,
     * sorted in ascending order by their scheduled execution date.
     *
     * @param userId the ID of the user whose payments are to be fetched
     * @return a list of matching {@link Payment} entities ordered by scheduled date
     */
    List<Payment> findByUserIdOrderByScheduledDateAsc(Long userId);

    /**
     * Deletes all payment records associated with a specific bill ID.
     * <p>
     * Note: Executing derived delete methods in Spring Data JPA executes a bulk
     * deletion query. Ensure this is called within a active transaction boundary.
     * </p>
     *
     * @param billId the ID of the bill whose associated payments should be removed
     */
    void deleteByBillId(Long billId);

    /**
     * Retrieves all payment records associated with a specific bill ID.
     *
     * @param billId the ID of the bill whose payments are to be fetched
     * @return a list of matching {@link Payment} entities
     */
    List<Payment> findByBillId(Long billId);
}
