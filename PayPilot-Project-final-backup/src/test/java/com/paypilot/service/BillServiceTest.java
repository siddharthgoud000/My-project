package com.paypilot.service;

import com.paypilot.entity.Bill;
import com.paypilot.exception.BillNotFoundException;
import com.paypilot.exception.BillValidationException;
import com.paypilot.exception.DuplicateBillException;
import com.paypilot.repository.BillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class BillServiceTest {

    @Mock
    private BillRepository billRepository;

    @InjectMocks
    private BillService billService;

    private Bill bill;

    @BeforeEach
    void setUp() {
        bill = new Bill("Electricity", "Utilities", new BigDecimal("1500.00"),
                LocalDate.now().plusDays(7), 1L, false, "One-time",
                false, false, false, "UPI");
        bill.setId(1L);
    }

    @Test
    void addBill_success() {
        when(billRepository.existsByUserIdAndTitleIgnoreCaseAndDueDate(1L, "Electricity", bill.getDueDate()))
                .thenReturn(false);
        when(billRepository.save(any(Bill.class))).thenReturn(bill);

        Bill result = billService.addBill(bill);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Electricity");
        verify(billRepository).save(bill);
    }

    @Test
    void addBill_validationFails_nullBill() {
        assertThatThrownBy(() -> billService.addBill(null))
                .isInstanceOf(BillValidationException.class)
                .hasMessage("Bill data must not be null.");
    }

    @Test
    void addBill_validationFails_emptyTitle() {
        bill.setTitle("");

        assertThatThrownBy(() -> billService.addBill(bill))
                .isInstanceOf(BillValidationException.class)
                .hasMessage("Bill title must not be null or empty.");
    }

    @Test
    void addBill_validationFails_zeroAmount() {
        bill.setAmount(BigDecimal.ZERO);

        assertThatThrownBy(() -> billService.addBill(bill))
                .isInstanceOf(BillValidationException.class)
                .hasMessage("Bill amount must be greater than zero.");
    }

    @Test
    void addBill_duplicateBill() {
        when(billRepository.existsByUserIdAndTitleIgnoreCaseAndDueDate(1L, "Electricity", bill.getDueDate()))
                .thenReturn(true);

        assertThatThrownBy(() -> billService.addBill(bill))
                .isInstanceOf(DuplicateBillException.class)
                .hasMessage("Bill already exists. A bill with the same title, due date and user already exists.");
    }

    @Test
    void getBillById_success() {
        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));

        Bill result = billService.getBillById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getBillById_notFound() {
        when(billRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> billService.getBillById(1L))
                .isInstanceOf(BillNotFoundException.class)
                .hasMessage("Bill not found with id: 1");
    }

    @Test
    void getAllBills_success() {
        when(billRepository.findAll()).thenReturn(Arrays.asList(bill));

        List<Bill> result = billService.getAllBills();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Electricity");
    }

    @Test
    void updateBill_success() {
        Bill updated = new Bill("Electricity", "Utilities", new BigDecimal("2000.00"),
                LocalDate.now().plusDays(7), 1L, false, "One-time",
                false, false, false, "UPI");
        updated.setId(1L);

        when(billRepository.findById(1L)).thenReturn(Optional.of(bill));
        when(billRepository.existsByUserIdAndTitleIgnoreCaseAndDueDateAndIdNot(
                1L, "Electricity", bill.getDueDate(), 1L)).thenReturn(false);
        when(billRepository.save(any(Bill.class))).thenReturn(bill);

        Bill result = billService.updateBill(updated);

        assertThat(result).isNotNull();
    }

    @Test
    void deleteBillById_success() {
        when(billRepository.existsById(1L)).thenReturn(true);

        billService.deleteBillById(1L);

        verify(billRepository).deleteById(1L);
    }

    @Test
    void deleteBillById_notFound() {
        when(billRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> billService.deleteBillById(1L))
                .isInstanceOf(BillNotFoundException.class)
                .hasMessage("Bill not found with id: 1");
    }
}
