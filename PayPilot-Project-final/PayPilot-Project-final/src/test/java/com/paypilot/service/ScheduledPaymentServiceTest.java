package com.paypilot.service;

import com.paypilot.entity.Bill;
import com.paypilot.entity.Payment;
import com.paypilot.entity.ScheduledPayment;
import com.paypilot.repository.BillRepository;
import com.paypilot.repository.PaymentRepository;
import com.paypilot.repository.ReminderLogRepository;
import com.paypilot.repository.ReminderSettingRepository;
import com.paypilot.repository.ScheduledPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class ScheduledPaymentServiceTest {

    @Mock
    private ScheduledPaymentRepository scheduledPaymentRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentService paymentService;

    @Mock
    private BillService billService;

    @Mock
    private ReminderLogRepository reminderLogRepository;

    @Mock
    private ReminderSettingRepository reminderSettingRepository;

    @InjectMocks
    private ScheduledPaymentService scheduledPaymentService;

    private ScheduledPayment scheduledPayment;
    private Bill bill;

    @BeforeEach
    void setUp() {
        scheduledPayment = new ScheduledPayment(1L, 1L, new BigDecimal("500.00"), LocalDate.now(), "UPI");
        scheduledPayment.setId(1L);

        bill = new Bill("Electricity", "Utilities", new BigDecimal("1500.00"),
                LocalDate.now().plusDays(7), 1L, false, "Monthly",
                false, false, false, "UPI");
        bill.setId(1L);
    }

    @Test
    void schedulePayment_success() {
        when(scheduledPaymentRepository.save(any(ScheduledPayment.class))).thenReturn(scheduledPayment);

        ScheduledPayment result = scheduledPaymentService.schedulePayment(scheduledPayment);

        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        verify(scheduledPaymentRepository).save(scheduledPayment);
    }

    @Test
    void createScheduledPaymentFromBill_autoPayEnabled() {
        bill.setAutoPayEnabled(true);
        when(scheduledPaymentRepository.save(any(ScheduledPayment.class))).thenReturn(scheduledPayment);

        scheduledPaymentService.createScheduledPaymentFromBill(bill);

        verify(scheduledPaymentRepository).save(any(ScheduledPayment.class));
    }

    @Test
    void createScheduledPaymentFromBill_autoPayDisabled() {
        bill.setAutoPayEnabled(false);

        scheduledPaymentService.createScheduledPaymentFromBill(bill);

        verify(scheduledPaymentRepository, times(0)).save(any(ScheduledPayment.class));
    }

    @Test
    void getPaymentFromScheduledPayment_success() {
        when(scheduledPaymentRepository.findById(1L)).thenReturn(Optional.of(scheduledPayment));

        Payment result = scheduledPaymentService.getPaymentFromScheduledPayment(1L);

        assertThat(result).isNotNull();
        assertThat(result.getBillId()).isEqualTo(1L);
        assertThat(result.getUserId()).isEqualTo(1L);
    }

    @Test
    void getPaymentFromScheduledPayment_notFound() {
        when(scheduledPaymentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> scheduledPaymentService.getPaymentFromScheduledPayment(1L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Scheduled payment not found with id 1");
    }

    @Test
    void deletePayment_success() {
        scheduledPaymentService.deletePayment(1L);

        verify(scheduledPaymentRepository).deleteById(1L);
    }
}
