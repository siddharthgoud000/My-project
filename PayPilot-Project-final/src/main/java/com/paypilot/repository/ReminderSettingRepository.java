package com.paypilot.repository;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Repository
 * File          : ReminderSettingRepository.java
 * Description   : Defines the Java component for ReminderSettingRepository.
 * Author        : Yashaswini
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.ReminderSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Represents the ReminderSettingRepository Java component.
 *
 * @author Yashaswini
 */

public interface ReminderSettingRepository extends JpaRepository<ReminderSetting, Long> {
    List<ReminderSetting> findByUserIdOrderByIdDesc(Long userId);

    @Modifying
    @Transactional
    void deleteByBillId(Long billId);
}
