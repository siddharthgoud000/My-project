/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : ForgetPasswordService
 *
 * Description   :
 * This service manages the Forgot Password process.
 * It generates OTPs, sends them by email, verifies
 * the OTP, and updates the user's password.
 *
 * Author        : Saketh Kumar
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.paypilot.entity.PasswordResetToken;
import com.paypilot.entity.User;
import com.paypilot.repository.TokenRepository;
import com.paypilot.repository.UserRepository;

/**
 * Handles Forgot Password related business logic.
 */
/**
 * Represents the ForgetPasswordService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class ForgetPasswordService {

    /** Repository used to access user information. */
    @Autowired
    private UserRepository userRepo;

    /** Repository used to manage OTP records. */
    @Autowired
    private TokenRepository tokenRepo;

    /** Service used to send OTP emails. */
    @Autowired
    private EmailService emailService;

    /** Used to encrypt passwords before saving. */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Stores the current email during password reset. */
    /** Note: This works for simple projects but is not recommended */
    /** for multi-user applications because services are singleton. */
    private String currEmail;

    /**
     * Generates an OTP and sends it to the user's registered email.
     *
     * @param email User's registered email address.
     */
    public void generateAndSendOTP(String email) {

        /** Find the user using the email address. */
        Optional<User> user = userRepo.findByEmail(email);

        if (user.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User currUser = user.get();

        /** Store the current email. */
        currEmail = currUser.getEmail();

        /** Generate a random 6-digit OTP. */
        int otpInt = (int) (Math.random() * 900000) + 100000;
        String otp = String.valueOf(otpInt);

        /** Create a new OTP record. */
        PasswordResetToken record = new PasswordResetToken();
        record.setUserId(currUser.getId());
        record.setOTP(otp);
        record.setExpiryDate(LocalDateTime.now().plusMinutes(10));

        /** Save the OTP record. */
        tokenRepo.save(record);

        /** Prepare the email content. */
        String text =

                "<html>" +

                "<body style='font-family: Arial, sans-serif;'>" +

                "<p>Dear User,</p>" +

                "<p>We received a request to reset the password for your account.</p>" +

                "<p>To proceed with the password reset, please use the One-Time Password (OTP) below:</p>" +

                "<p style='font-size:24px;'>" +

                "OTP: <span style='font-weight:bold;color:#2196F3;'>" + otp + "</span>" +

                "</p>" +

                "<p>This OTP is valid for 10 minutes. For your security, please do not share this code with anyone.</p>" +

                "<p>If you did not request a password reset, you can safely ignore this email. Your account will remain secure, and no changes will be made unless the correct OTP is entered.</p>" +

                "<p>If you continue to experience issues or need assistance, please contact our support team.</p>" +

                "<p>Thank you for choosing PayPilot.</p>" +

                "<p>" +

                "Kind regards,<br>" +

                "<b>PayPilot Support Team</b>" +

                "</p>" +

                "</body>" +

                "</html>";
 
        emailService.send(email, "Password Reset OTP", text);

    }

 
    /**
     * Verifies the OTP and resets the user's password.
     *
     * @param email User's email.
     * @param otp OTP entered by the user.
     * @param newPassword New password.
     */
    public void verifyOtpAndReset(String email,
                                  String otp,
                                  String newPassword) {

        /** Find the user. */
        Optional<User> userOpt = userRepo.findByEmail(email);

        if (userOpt.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        User currUser = userOpt.get();

        /** Retrieve the latest OTP. */
        List<PasswordResetToken> record =
                tokenRepo.findByUserIdOrderByExpiryDateDesc(currUser.getId());

        if (record.isEmpty()) {
            throw new RuntimeException("No OTP found");
        }

        PasswordResetToken latest = record.get(0);

        /** Verify OTP, expiry time and email. */
        if (!latest.getOTP().equals(otp)
                || latest.isExpired()
                || !currUser.getEmail().equals(currEmail)) {

            throw new RuntimeException("Invalid or expired OTP");
        }

        /** Encrypt the new password. */
        currUser.setPassword(passwordEncoder.encode(newPassword));

        /** Save the updated password. */
        userRepo.save(currUser);
    }
}
