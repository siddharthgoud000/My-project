package com.paypilot.repository;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Repository
 * File          : ReminderLogRepository.java
 * Description   : Defines the Java component for ReminderLogRepository.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.paypilot.entity.ReminderLog;

/**
 * Represents the ReminderLogRepository Java component.
 *
 * @author Yashaswini
 */

public interface ReminderLogRepository extends JpaRepository<ReminderLog, Long> {
    List<ReminderLog> findByUserId(Long userId);

    @Modifying
    @Transactional
    void deleteByBillId(Long billId);
}
