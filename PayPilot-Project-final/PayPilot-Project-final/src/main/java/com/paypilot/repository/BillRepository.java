/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Bill Management
 * Class         : BillRepository
 *
 * Description   :
 * This repository provides database operations for
 * Bill. It is used to save, retrieve, filter,
 * and delete bill records.
 *
 * Author        : Yashaswini
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.repository;

import com.paypilot.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Performs database operations for Bill.
 */
/**
 * Represents the BillRepository Java component.
 *
 * @author Yashaswini
 */

public interface BillRepository extends JpaRepository<Bill, Long> {

    /**
     * Retrieves all bills that match the given category.
     * The comparison is case-insensitive.
     *
     * @param category Bill category.
     * @return List of matching bills.
     */
    @Query("SELECT b FROM Bill b WHERE TRIM(UPPER(b.category)) = TRIM(UPPER(:category))")
    List<Bill> findByCategoryIgnoreCase(@Param("category") String category);

    /**
     * Retrieves all bills created by a specific user.
     *
     * @param userId User ID.
     * @return List of user bills.
     */
    @Query("SELECT b FROM Bill b WHERE b.userId = :userId")
    List<Bill> findByUserId(@Param("userId") Long userId);

    /**
     * Retrieves bills for a user based on the selected category.
     *
     * @param userId User ID.
     * @param category Bill category.
     * @return List of matching bills.
     */
    @Query("SELECT b FROM Bill b WHERE b.userId = :userId AND TRIM(UPPER(b.category)) = TRIM(UPPER(:category))")
    List<Bill> findByUserIdAndCategory(@Param("userId") Long userId,
                                       @Param("category") String category);

    /**
     * Deletes a bill using multiple fields for verification.
     *
     * @param id Bill ID.
     * @param userId User ID.
     * @param paymentMethod Payment method.
     * @param amount Bill amount.
     * @return Number of deleted records.
     */
    @Modifying
    @Transactional
    int deleteByIdAndUserIdAndPaymentMethodAndAmount(Long id,
                                                     Long userId,
                                                     String paymentMethod,
                                                     Double amount);

    /**
     * Checks whether a bill already exists for the given combination of
     * user, title (case-insensitive) and due date. Used to block duplicate
     * bill creation.
     *
     * @param userId Bill owner ID.
     * @param title  Bill title.
     * @param dueDate Bill due date.
     * @return true if a matching bill already exists.
     */
    boolean existsByUserIdAndTitleIgnoreCaseAndDueDate(
            @Param("userId") Long userId,
            @Param("title") String title,
            @Param("dueDate") LocalDate dueDate);

    /**
     * Same as {@link #existsByUserIdAndTitleIgnoreCaseAndDueDate} but excludes
     * a specific bill ID. Used during update so a bill does not clash with
     * itself.
     *
     * @param userId Bill owner ID.
     * @param title  Bill title.
     * @param dueDate Bill due date.
     * @param id     Bill ID to exclude from the check.
     * @return true if another matching bill already exists.
     */
    boolean existsByUserIdAndTitleIgnoreCaseAndDueDateAndIdNot(
            @Param("userId") Long userId,
            @Param("title") String title,
            @Param("dueDate") LocalDate dueDate,
            @Param("id") Long id);
}
