/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Bill Management
 * Class         : EnumController
 *
 * Description   :
 * This controller provides APIs to retrieve
 * application enum values such as bill categories,
 * payment frequencies, and payment methods.
 *
 * Author        : Mahesh
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.controller;

import com.paypilot.entity.Category;
import com.paypilot.entity.Frequency;
import com.paypilot.entity.PaymentMethod;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles requests for application enum values.
 */
/**
 * Represents the EnumController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping
public class EnumController {

    @GetMapping("/api/categories")
    public List<String> getCategories() {
        List<String> list = new ArrayList<>();
        for (Category c : Category.values()) {
            list.add(toDisplayName(c));
        }
        System.out.println("Categories fetched");
        return list;
    }

    @GetMapping("/api/frequencies")
    public List<String> getFrequencies() {
        List<String> list = new ArrayList<>();
        for (Frequency f : Frequency.values()) {
            list.add(toDisplayName(f));
        }
        System.out.println("Frequencies fetched");
        return list;
    }

    @GetMapping("/api/payment_methods")
    public List<String> getPaymentMethods() {
        List<String> list = new ArrayList<>();
        for (PaymentMethod m : PaymentMethod.values()) {
            list.add(toDisplayName(m));
        }
        System.out.println("Payment methods fetched");
        return list;
    }

    private String toDisplayName(Category c) {
        return switch (c) {
            case UTILITIES -> "Utilities";
            case RENT -> "Rent";
            case GROCERIES -> "Groceries";
            case ENTERTAINMENT -> "Entertainment";
            case SUBSCRIPTION -> "Subscriptions";
            case TRANSPORT -> "Transportation";
            case INSURANCE -> "Insurance";
            case OTHER -> "Other";
        };
    }

    private String toDisplayName(Frequency f) {
        return switch (f) {
            case ONCE -> "One-time";
            case WEEKLY -> "Weekly";
            case MONTHLY -> "Monthly";
            case YEARLY -> "Yearly";
        };
    }

    private String toDisplayName(PaymentMethod m) {
        return switch (m) {
            case UPI -> "UPI";
            case CASH -> "Cash";
            case CARD -> "Credit/Debit Card";
            case CHEQUE -> "Cheque";
        };
    }
}
