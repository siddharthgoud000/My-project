package com.paypilot.service;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Service
 * File          : ReminderSettingService.java
 * Description   : Defines the Java component for ReminderSettingService.
 * Author        : Saketh Kumar
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.ReminderSetting;
import com.paypilot.repository.ReminderSettingRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Represents the ReminderSettingService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class ReminderSettingService {

    private final ReminderSettingRepository repo;

    public ReminderSettingService(ReminderSettingRepository repo) {
        this.repo = repo;
    }

    public ReminderSetting add(ReminderSetting r) {
        return repo.save(r);
    }

    public List<ReminderSetting> getAll() {
        return repo.findAll();
    }

    /** Use the latest (most recent) settings first */
    public List<ReminderSetting> getByUserId(Long userId) {
        return repo.findByUserIdOrderByIdDesc(userId);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
