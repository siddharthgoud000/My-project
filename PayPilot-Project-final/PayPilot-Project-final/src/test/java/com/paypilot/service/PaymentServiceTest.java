package com.paypilot.service;

import com.paypilot.entity.Bill;
import com.paypilot.entity.Payment;
import com.paypilot.entity.PaymentStatus;
import com.paypilot.entity.ScheduledPayment;
import com.paypilot.exception.PaymentValidationException;
import com.paypilot.repository.PaymentRepository;
import com.paypilot.repository.ScheduledPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ScheduledPaymentRepository scheduledPaymentRepository;

    @Mock
    private BillService billService;

    private PaymentService paymentService;

    private Payment payment;
    private Bill bill;

    @BeforeEach
    void setUp() {
        paymentService = new PaymentService(paymentRepository);
        ReflectionTestUtils.setField(paymentService, "scheduledPaymentRepository", scheduledPaymentRepository);
        ReflectionTestUtils.setField(paymentService, "billService", billService);

        payment = new Payment(1L, 1L, new BigDecimal("500.00"), "UPI", LocalDate.now());
        bill = new Bill("Electricity", "Utilities", new BigDecimal("1500.00"),
                LocalDate.now().plusDays(7), 1L, false, "One-time",
                false, false, false, "UPI");
    }

    @Test
    void addPayment_success() {
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(scheduledPaymentRepository.findByUserId(any())).thenReturn(List.of());
        when(billService.getBillById(1L)).thenReturn(bill);
        when(billService.saveBill(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.addPayment(payment);

        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo(PaymentStatus.PARTIAL);
    }

    @Test
    void addPayment_overpaymentThrowsException() {
        payment.setAmount(new BigDecimal("2000.00"));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(billService.getBillById(1L)).thenReturn(bill);

        assertThatThrownBy(() -> paymentService.addPayment(payment))
                .isInstanceOf(PaymentValidationException.class)
                .hasMessageContaining("exceeds the remaining balance");
    }

    @Test
    void addPayment_completePayment() {
        payment.setAmount(new BigDecimal("1500.00"));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(scheduledPaymentRepository.findByUserId(any())).thenReturn(List.of());
        when(billService.getBillById(1L)).thenReturn(bill);
        when(billService.saveBill(any(Bill.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Payment result = paymentService.addPayment(payment);

        assertThat(result.getStatus()).isEqualTo(PaymentStatus.COMPLETED);
    }

    @Test
    void getPaymentById_success() {
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));

        Payment result = paymentService.getPaymentById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getBillId()).isEqualTo(1L);
    }

    @Test
    void getPaymentsByUserId_success() {
        when(paymentRepository.findByUserIdOrderByScheduledDateAsc(1L))
                .thenReturn(Arrays.asList(payment));

        List<Payment> result = paymentService.getPaymentsByUserId(1L);

        assertThat(result).hasSize(1);
    }
}
