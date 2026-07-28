package com.paypilot.service;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Service
 * File          : PaymentService.java
 * Description   : Defines the Java component for PaymentService.
 * Author        : Saketh Kumar
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.Bill;
import com.paypilot.entity.Payment;
import com.paypilot.entity.PaymentStatus;
import com.paypilot.entity.ScheduledPayment;
import com.paypilot.exception.PaymentValidationException;
import com.paypilot.repository.PaymentRepository;
import com.paypilot.repository.ScheduledPaymentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * Represents the PaymentService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class PaymentService {

    private final PaymentRepository repo;

    public PaymentService(PaymentRepository repo) {
        this.repo = repo;
    }

    @Autowired
    private ScheduledPaymentRepository scheduledPaymentRepository;

    @Autowired
    private BillService billService;

    public Payment addPayment(Payment payment) {
        Payment saved = repo.save(payment);

        /** Mark related scheduled payments as paid */
        List<ScheduledPayment> scheduledPayments = scheduledPaymentRepository
                .findByUserId(payment.getUserId()).stream()
                .filter(sp -> sp.getBillId().equals(payment.getBillId()))
                .toList(); // or use collect(Collectors.toList()) for Java 8

        for (ScheduledPayment sp : scheduledPayments) {
            sp.setIsPaid(true);
            scheduledPaymentRepository.save(sp);
        }

        /** Update the associated bill's paid/partial state based on the balance. */
        if (payment.getBillId() != null) {
            Bill bill = billService.getBillById(payment.getBillId());

            BigDecimal currentAmount = payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO;
            BigDecimal alreadyPaid = bill.getAmountPaid() != null ? bill.getAmountPaid() : BigDecimal.ZERO;
            BigDecimal billTotal = bill.getAmount() != null ? bill.getAmount() : BigDecimal.ZERO;

            BigDecimal remaining = billTotal.subtract(alreadyPaid);

            /** Guard against overpayment: reject payments that exceed the remaining balance. */
            if (currentAmount.compareTo(remaining) > 0) {
                throw new PaymentValidationException(
                        "Payment of " + currentAmount + " exceeds the remaining balance of "
                                + remaining + " for this bill.");
            }

            BigDecimal totalPaid = alreadyPaid.add(currentAmount);

            /** Derive the persisted payment status from the remaining balance. */
            PaymentStatus status;
            if (totalPaid.compareTo(BigDecimal.ZERO) <= 0) {
                status = PaymentStatus.PENDING;
            } else if (totalPaid.compareTo(billTotal) >= 0) {
                status = PaymentStatus.COMPLETED;
            } else {
                status = PaymentStatus.PARTIAL;
            }
            saved.setStatus(status);

            /** Update the bill's running total and paid flag. */
            bill.setAmountPaid(totalPaid);
            bill.setPaid(totalPaid.compareTo(billTotal) >= 0);
            billService.saveBill(bill);
        }

        return saved;
    }

    public List<Payment> getAllPayments() {
        return repo.findAll();
    }

    public Payment getPaymentById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }
    public List<Payment> getPaymentsByUserId(Long userId) {
        return repo.findByUserIdOrderByScheduledDateAsc(userId);
    }
    public Payment updatePayment(Long id, Payment payment) {
        Payment existing = repo.findById(id).orElseThrow(() -> new RuntimeException("Payment not found"));
        existing.setAmount(payment.getAmount());
        existing.setMethod(payment.getMethod());
        existing.setScheduledDate(payment.getScheduledDate());
        /** update other fields as needed */
        return repo.save(existing);
    }
    public void deletePayment(Long id) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("Payment not found with id: " + id);
        }
        repo.deleteById(id);
    }



}
