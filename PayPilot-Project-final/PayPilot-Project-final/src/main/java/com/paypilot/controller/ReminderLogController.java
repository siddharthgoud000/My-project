package com.paypilot.controller;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Controller
 * File          : ReminderLogController.java
 * Description   : Defines the Java component for ReminderLogController.
 * Author        : Mahesh
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.entity.ReminderLog;
import com.paypilot.repository.ReminderLogRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Represents the ReminderLogController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api/reminder-logs")
@CrossOrigin(origins = "*")
public class ReminderLogController {

    private final ReminderLogRepository repository;

    public ReminderLogController(ReminderLogRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/debug")
    public String debug() {
        List<ReminderLog> all = repository.findAll();
        return "Found logs: " + all.size();
    }

    @GetMapping("/user/{userId}")
    public List<ReminderLog> getByUser(@PathVariable Long userId) {
        return repository.findByUserId(userId);
    }

    @GetMapping
    public List<ReminderLog> getAllLogs() {
        return repository.findAll();
    }
}
