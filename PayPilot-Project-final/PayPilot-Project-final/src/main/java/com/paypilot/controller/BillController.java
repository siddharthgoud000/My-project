/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Bill Management
 * Class         : BillController
 *
 * Description   :
 * This controller handles bill related API requests.
 * It provides APIs to create, retrieve, update,
 * and delete bill information.
 *
 * Author        : Mahesh
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.controller;

import com.paypilot.entity.Bill;
import com.paypilot.service.BillService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles bill management related API requests
 * and forwards them to the service layer.
 */
/**
 * Represents the BillController Java component.
 *
 * @author Mahesh
 */

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/bills")
public class BillController {

    /** Service used to manage bill operations. */
    @Autowired
    private BillService billService;

    /**
     * Creates a new bill.
     *
     * @param bill Bill details received from the frontend.
     * @return Success message after saving the bill.
     */
    @PostMapping
    public ResponseEntity<?> addBill(@RequestBody Bill bill, @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId != null) {
            bill.setUserId(userId);
        }
        billService.addBill(bill);
        return ResponseEntity.ok("Bill added successfully.");
    }

    /**
     * Retrieves all bills.
     *
     * @return List of all bills.
     */
    @GetMapping
    public ResponseEntity<List<Bill>> getAllBills() {

        return ResponseEntity.ok(billService.getAllBills());
    }

    /**
     * Retrieves all bills for a specific user.
     *
     * @param userId User ID.
     * @return List of user bills.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Bill>> getBillsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(billService.getAllBillsByUserId(userId));
    }

    /**
     * Retrieves all bills for a specific user (legacy path).
     *
     * @param userId User ID.
     * @return List of user bills.
     */
    @GetMapping("/{userId}")
    public ResponseEntity<List<Bill>> getBillById(@PathVariable Long userId) {

        return ResponseEntity.ok(
                billService.getAllBillsByUserId(userId)
        );
    }

    /**
     * Retrieves bills for a user based on category.
     *
     * @param userId User ID.
     * @param category Bill category.
     * @return List of matching bills.
     */
    @GetMapping("/{userId}/{category}")
    public ResponseEntity<List<Bill>> getBillsByCategory(
            @PathVariable Long userId,
            @PathVariable String category) {

        return ResponseEntity.ok(
                billService.getBillsByUserIdAndCategory(userId, category)
        );
    }

    /**
     * Retrieves all bills for the given category.
     *
     * @param category Bill category.
     * @return List of matching bills.
     */
    @GetMapping("/bycategory/{category}")
    public List<Bill> getBillsByCategory(@PathVariable String category) {

        /** Debug statement used during development. */
        System.out.println("Incoming category: " + category);

        return billService.getBillsByCategory(category);
    }

    /**
     * Deletes a bill by ID.
     *
     * @param billId Bill ID.
     * @return Success message.
     */
    @DeleteMapping("/{billId}")
    public ResponseEntity deleteBill(@PathVariable Long billId) {

        billService.deleteBillById(billId);

        return ResponseEntity.ok("Bill deleted successfully.");
    }

    /**
     * Updates an existing bill.
     *
     * @param bill Updated bill details.
     * @return Success or error message.
     */
    @PutMapping("/update")
    public ResponseEntity<?> updateBill(@RequestBody Bill bill, @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        if (userId != null) {
            bill.setUserId(userId);
        }
        billService.updateBill(bill);
        return ResponseEntity.ok("Bill Details Updated Successfully!");
    }
}
