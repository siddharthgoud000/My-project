package com.paypilot.controller;

/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Controller
 * File          : ForgetPasswordController.java
 * Description   : Defines the Java component for ForgetPasswordController.
 * Author        : Mahesh
 * Created Date  : 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

import com.paypilot.service.ForgetPasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

/**
 * REST controller managing account recovery workflows.
 * Exposes endpoints for initiating password reset requests, dispatching verification codes,
 * and processing credential modifications.
 */
/**
 * Represents the ForgetPasswordController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:4200")
public class ForgetPasswordController {

    @Autowired
    private ForgetPasswordService forgetPasswordService;

    /**
     * Endpoint processing requests to generate and dispatch a one-time validation code.
     *
     * @param body request body map payload containing the target user registration email identifier
     * @return a successful status response string, or a 400 bad request message on failure
     */
    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@RequestBody Map<String, String> body) {
        try {
            forgetPasswordService.generateAndSendOTP(body.get("email"));
            return ResponseEntity.ok("OTP sent to email successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("User Not Found!");
        }
    }

    /**
     * Endpoint validating user-supplied token codes to securely replace forgotten profile credentials.
     *
     * @param body data wrapper containing verification fields: email, otp code, and newPassword string
     * @return confirmation of a successful credentials update, or a 400 bad request status message
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        try {
            forgetPasswordService.verifyOtpAndReset(
                    body.get("email"),
                    body.get("otp"),
                    body.get("newPassword")
            );
            return ResponseEntity.ok("Password reset successful");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Invalid Credentials");
        }
    }
}
