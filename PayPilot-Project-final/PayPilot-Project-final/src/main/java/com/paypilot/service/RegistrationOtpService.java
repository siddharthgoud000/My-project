/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : RegistrationOtpService
 *
 * Description   :
 * This service manages OTP-based user registration and login.
 * It generates OTPs, sends them by email, and verifies
 * the OTP to authenticate users.
 *
 * Author        : Saketh Kumar
 * 27 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.paypilot.entity.User;
import com.paypilot.repository.UserRepository;

/**
 * Handles OTP-based registration and login.
 */
@Service
public class RegistrationOtpService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Stores temporary user data during registration flow */
    /** Key: email, Value: Map containing userData and otp */
    private final Map<String, Map<String, Object>> pendingRegistrations = new HashMap<>();

    /** Stores temporary login data */
    /** Key: email, Value: OTP */
    private final Map<String, String> pendingLogins = new HashMap<>();

    /** Stores current email for verification */
    private String currentEmail;

    /** OTP expiry time in minutes */
    private static final int OTP_EXPIRY_MINUTES = 10;

    /**
     * Initiates registration by generating and sending OTP to email.
     *
     * @param userData Map containing user registration details
     */
    public void initiateRegistration(Map<String, Object> userData) {
        String email = (String) userData.get("email");

        /** Check if user already exists */
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User already exists with this email");
        }

        /** Store user data temporarily */
        pendingRegistrations.put(email, userData);
        currentEmail = email;

        /** Generate and send OTP */
        String otp = generateOTP();
        sendOTPEmail(email, otp, "registration");

        /** Store OTP with expiry */
        if (!pendingRegistrations.containsKey(email)) {
            pendingRegistrations.put(email, new HashMap<>());
        }
        Map<String, Object> data = pendingRegistrations.get(email);
        data.put("otp", otp);
        data.put("otpExpiry", LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
    }

    /**
     * Completes registration after OTP verification.
     *
     * @param email User's email
     * @param otp OTP entered by user
     * @return Registered user
     */
    public User completeRegistration(String email, String otp) {
        Map<String, Object> userData = pendingRegistrations.get(email);

        if (userData == null) {
            throw new RuntimeException("No registration in progress for this email");
        }

        /** Verify OTP */
        verifyOTP(email, otp, userData);

        /** Create new user */
        User user = new User();
        user.setEmail(email);
        user.setName((String) userData.get("name"));
        user.setPassword(passwordEncoder.encode((String) userData.get("password")));
        user.setPanNumber((String) userData.get("panNumber"));
        user.setBankAccountNumber((String) userData.get("bankAccountNumber"));
        user.setIfscCode((String) userData.get("ifscCode"));
        user.setBankingPartner((String) userData.get("bankingPartner"));

        /** Initialize account security */
        user.setFailedAttempts(0);
        user.setAccountLocked(false);

        /** Save user */
        User savedUser = userRepository.save(user);

        /** Clear pending registration */
        pendingRegistrations.remove(email);

        return savedUser;
    }

    /**
     * Initiates login by generating and sending OTP to email.
     *
     * @param email User's email
     */
    public void initiateLogin(String email) {
        /** Check if user exists */
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        /** Check if account is locked */
        if (Boolean.TRUE.equals(user.getAccountLocked())) {
            if (user.getLockTime() != null &&
                    user.getLockTime().plusMinutes(10).isBefore(LocalDateTime.now())) {
                /** Unlock account */
                user.setAccountLocked(false);
                user.setFailedAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            } else {
                throw new RuntimeException(
                        "Account is locked. Please try again later");
            }
        }

        currentEmail = email;

        /** Generate and send OTP */
        String otp = generateOTP();
        sendOTPEmail(email, otp, "login");

        /** Store OTP */
        pendingLogins.put(email, otp);
    }

    /**
     * Verifies OTP and logs in the user.
     *
     * @param email User's email
     * @param otp OTP entered by user
     * @return Authenticated user
     */
    public User verifyLoginOTP(String email, String otp) {
        String storedOtp = pendingLogins.get(email);

        if (storedOtp == null) {
            throw new RuntimeException("No login OTP found. Please request a new OTP");
        }

        if (!storedOtp.equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        /** Get user */
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        /** Clear login OTP */
        pendingLogins.remove(email);

        /** Reset failed attempts on successful login */
        user.setFailedAttempts(0);
        userRepository.save(user);

        return user;
    }

    /**
     * Generates a 6-digit random OTP.
     *
     * @return Generated OTP
     */
    private String generateOTP() {
        return String.valueOf((int) (Math.random() * 900000) + 100000);
    }

    /**
     * Verifies OTP validity and expiry.
     *
     * @param email User's email
     * @param otp OTP to verify
     * @param data Map containing stored OTP and expiry
     */
    @SuppressWarnings("unchecked")
    private void verifyOTP(String email, String otp, Map<String, Object> data) {
        String storedOtp = (String) data.get("otp");
        LocalDateTime expiry = (LocalDateTime) data.get("otpExpiry");

        if (storedOtp == null || expiry == null) {
            throw new RuntimeException("OTP not found");
        }

        if (!storedOtp.equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (LocalDateTime.now().isAfter(expiry)) {
            throw new RuntimeException("OTP has expired. Please request a new one");
        }
    }

    /**
     * Sends OTP email to user.
     *
     * @param email Recipient email
     * @param otp Generated OTP
     * @param type Type of OTP (registration/login)
     */
    private void sendOTPEmail(String email, String otp, String type) {
        String subject = type.equals("registration") ? "Registration OTP" : "Login OTP";
        String heading = type.equals("registration") ?
                "Complete Your Registration" :
                "Login Verification";

        String text =
                "<html>" +
                        "<body style='font-family: Arial, sans-serif;'>" +
                        "<p>Dear User,</p>" ;

        if (type.equals("registration")) {
            text += "<p>Thank you for registering with PayPilot. To complete your registration, please use the One-Time Password (OTP) below:</p>";
        } else {
            text += "<p>You have requested to login to your PayPilot account. Please use the One-Time Password (OTP) below:</p>";
        }

        text +=
                "<p style='font-size:24px;'>" +
                        "OTP: <span style='font-weight:bold;color:#2196F3;'>" + otp + "</span>" +
                        "</p>" +
                        "<p>This OTP is valid for 10 minutes. For your security, please do not share this code with anyone.</p>" +
                        "<p>If you did not request this, please ignore this email.</p>" +
                        "<p>Thank you for choosing PayPilot.</p>" +
                        "<p>Kind regards,<br>" +
                        "<b>PayPilot Support Team</b>" +
                        "</p>" +
                        "</body>" +
                        "</html>";

        emailService.send(email, subject, text);
    }
}
