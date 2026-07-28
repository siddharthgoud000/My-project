/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Bill Management
 * Class         : BillService
 *
 * Description   :
 * This service contains the business logic for the
 * Manage Bills module. It performs bill-related
 * operations by communicating with the repository layer.
 *
 * It is also responsible for server-side business validation
 * and duplicate-bill prevention before persisting data.
 *
 * Author        : Saketh Kumar
24 July 2026
 * Version       : 1.1
 * ============================================================================
 */

package com.paypilot.service;

import com.paypilot.entity.Bill;
import com.paypilot.exception.BillNotFoundException;
import com.paypilot.exception.BillValidationException;
import com.paypilot.exception.DuplicateBillException;
import com.paypilot.repository.BillRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Provides business logic for managing bills.
 * This service communicates with the repository
 * layer to perform CRUD operations.
 */
/**
 * Represents the BillService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class BillService {

    /** Repository used to manage bill records. */
    @Autowired
    private BillRepository billRepository;

    /**
     * Saves a new bill to the database.
     *
     * The bill is validated and checked for duplicates before saving.
     *
     * @param bill Bill information to be saved.
     * @return The saved bill.
     */
    public Bill addBill(Bill bill) {

        /** 1. Validate the incoming data (business rules). */
        validateBill(bill);

        /** 2. Prevent duplicate bills for the same user + title + due date. */
        if (billRepository.existsByUserIdAndTitleIgnoreCaseAndDueDate(
                bill.getUserId(), bill.getTitle(), bill.getDueDate())) {

            throw new DuplicateBillException(
                    "Bill already exists. A bill with the same title, due date and user already exists.");
        }

        return billRepository.save(bill);
    }

    /**
     * Retrieves all bills from the database.
     *
     * @return A list of all bills.
     */
    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    /**
     * Retrieves a bill using its ID.
     *
     * @param billId Bill ID to look up.
     * @return The matching bill.
     * @throws BillNotFoundException if no bill exists with the given ID.
     */
    public Bill getBillById(Long billId) {

        if (billId == null) {
            throw new BillValidationException("Bill ID must not be null.");
        }

        return billRepository.findById(billId)
                .orElseThrow(() -> new BillNotFoundException(
                        "Bill not found with id: " + billId));
    }

    /**
     * Retrieves all bills created by a specific user.
     *
     * @param userId User ID of the owner.
     * @return A list of bills belonging to the user.
     */
    public List<Bill> getAllBillsByUserId(Long userId) {
        return billRepository.findByUserId(userId);
    }

    /**
     * Returns all bills for a specific user.
     * This method acts as an alias for readability.
     *
     * @param userId User ID of the owner.
     * @return A list of bills belonging to the user.
     */
    public List<Bill> getBillsByUserId(Long userId) {
        return getAllBillsByUserId(userId);
    }

    /**
     * Retrieves bills for a user based on category.
     *
     * @param userId User ID of the owner.
     * @param category Bill category to filter by.
     * @return A list of matching bills.
     */
    public List<Bill> getBillsByUserIdAndCategory(Long userId, String category) {
        return billRepository.findByUserIdAndCategory(userId, category);
    }

    /**
     * Retrieves all bills that belong to the given category.
     *
     * @param category Bill category to search by.
     * @return A list of matching bills.
     */
    public List<Bill> getBillsByCategory(String category) {
        return billRepository.findByCategoryIgnoreCase(category);
    }

    /**
     * Persists the given bill without re-running create-time validation or
     * duplicate checks. Intended for internal status updates (e.g. marking a
     * bill paid after a payment).
     *
     * @param bill the bill to persist
     * @return the saved bill
     */
    public Bill saveBill(Bill bill) {
        return billRepository.save(bill);
    }

    /**
     * Updates an existing bill.
     *
     * The bill is validated and checked for duplicates (excluding itself)
     * before saving.
     *
     * @param bill Updated bill details.
     * @return The updated bill.
     */
    public Bill updateBill(Bill bill) {

        /** Ensure the bill carries an ID so we know what to update. */
        if (bill == null || bill.getId() == null) {
            throw new BillValidationException(
                    "Bill ID must not be null for an update.");
        }

        /** Validate the incoming data (business rules). */
        validateBill(bill);

        /** Prevent duplicates, but ignore the bill being updated itself. */
        if (billRepository.existsByUserIdAndTitleIgnoreCaseAndDueDateAndIdNot(
                bill.getUserId(), bill.getTitle(),
                bill.getDueDate(), bill.getId())) {

            throw new DuplicateBillException(
                    "Bill already exists. Another bill with the same title, due date and user already exists.");
        }

        /** Retrieve the existing bill (throws BillNotFoundException if absent). */
        Bill original = getBillById(bill.getId());

        /** Copy the updated values to the existing bill. */
        original.setTitle(bill.getTitle());
        original.setAmount(bill.getAmount());
        original.setCategory(bill.getCategory());
        original.setDueDate(bill.getDueDate());
        original.setRecurring(bill.isRecurring());
        original.setFrequency(bill.getFrequency());
        original.setPaid(bill.isPaid());
        original.setSnoozeReminders(bill.isSnoozeReminders());
        original.setAutoPayEnabled(bill.isAutoPayEnabled());
        original.setPaymentMethod(bill.getPaymentMethod());
        original.setUserId(bill.getUserId());

        /** Update the next due date if provided. */
        if (bill.getNextDueDate() != null) {
            original.setNextDueDate(bill.getNextDueDate());
        }

        return billRepository.save(original);
    }

    /**
     * Checks whether a bill with the given ID currently exists.
     *
     * @param billId Bill ID.
     * @return {@code true} if a bill with this ID exists, {@code false} otherwise.
     */
    public boolean existsById(Long billId) {
        return billId != null && billRepository.existsById(billId);
    }

    /**
     * Deletes a bill by its ID.
     *
     * @param billId Bill ID.
     * @throws BillValidationException if the ID is null.
     * @throws BillNotFoundException if no bill exists with the given ID.
     */
    public void deleteBillById(Long billId) {

        if (billId == null) {
            throw new BillValidationException("Bill ID must not be null.");
        }

        if (!billRepository.existsById(billId)) {
            throw new BillNotFoundException("Bill not found with id: " + billId);
        }

        /** Persistence failures (e.g. constraint violations) are handled */
        /** centrally by the global exception handler. */
        billRepository.deleteById(billId);
    }

    /**
     * Deletes the given bill.
     *
     * @param bill Bill to be deleted.
     */
    public void deleteBill(Bill bill) {

        if (bill == null || bill.getId() == null) {
            throw new BillValidationException(
                    "Bill is null or has no ID.");
        }

        /** Persistence failures are handled centrally by the global */
        /** exception handler. */
        billRepository.delete(bill);
    }

    /**
     * Validates the required business fields of a bill.
     *
     * Centralising validation in the service keeps the rules consistent
     * across create and update, and independent of the controller.
     *
     * @param bill Bill to validate.
     * @throws BillValidationException if any required rule is violated.
     */
    private void validateBill(Bill bill) {

        if (bill == null) {
            throw new BillValidationException("Bill data must not be null.");
        }

        if (bill.getTitle() == null || bill.getTitle().trim().isEmpty()) {
            throw new BillValidationException(
                    "Bill title must not be null or empty.");
        }

        if (bill.getAmount() == null || bill.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BillValidationException(
                    "Bill amount must be greater than zero.");
        }

        if (bill.getDueDate() == null) {
            throw new BillValidationException(
                    "Due date must not be null.");
        }

        if (bill.getCategory() == null) {
            throw new BillValidationException(
                    "Category must not be null.");
        }

        if (bill.getFrequency() == null) {
            throw new BillValidationException(
                    "Frequency must not be null.");
        }

        if (bill.getPaymentMethod() == null || bill.getPaymentMethod().trim().isEmpty()) {
            throw new BillValidationException(
                    "Payment method must not be null.");
        }

        if (bill.getUserId() == null) {
            throw new BillValidationException(
                    "User ID must not be null.");
        }
    }
}
