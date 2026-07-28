/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : AuthController
 *
 * Description   :
 * This controller handles user authentication APIs such as
 * user registration and login with OTP verification. It receives
 * requests from the frontend and forwards them to the service layer
 * for processing.
 *
 * Author        : Mahesh
 * 24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.controller;

import com.paypilot.entity.User;
import com.paypilot.service.UserService;
import com.paypilot.service.AuthTokenService;
import com.paypilot.service.RegistrationOtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles authentication related API requests.
 */
/**
 * Represents the AuthController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    /** Service used for user registration and login. */
    @Autowired
    private UserService userService;

    /** Service used to issue and validate opaque session tokens. */
    @Autowired
    private AuthTokenService authTokenService;

    /** Service used for OTP-based registration and login. */
    @Autowired
    private RegistrationOtpService registrationOtpService;

    /**
     * Initiates user registration by sending OTP to email.
     *
     * @param userData User registration details.
     * @return Success message.
     */
    @PostMapping("/signup/send-otp")
    public ResponseEntity<?> initiateRegistration(@RequestBody Map<String, Object> userData) {
        try {
            registrationOtpService.initiateRegistration(userData);
            return ResponseEntity.ok("OTP sent to email successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Completes user registration after OTP verification.
     *
     * @param verificationData Contains email and OTP.
     * @return Registered user information.
     */
    @PostMapping("/signup/verify-otp")
    public ResponseEntity<?> completeRegistration(@RequestBody Map<String, String> verificationData) {
        try {
            String email = verificationData.get("email");
            String otp = verificationData.get("otp");

            User saved = registrationOtpService.completeRegistration(email, otp);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Initiates login by sending OTP to email.
     *
     * @param credentials Contains email.
     * @return Success message.
     */
    @PostMapping("/login/send-otp")
    public ResponseEntity<?> initiateLogin(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            registrationOtpService.initiateLogin(email);
            return ResponseEntity.ok("OTP sent to email successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Verifies login OTP and authenticates user.
     *
     * @param verificationData Contains email and OTP.
     * @return Authenticated user with token.
     */
    @PostMapping("/login/verify-otp")
    public ResponseEntity<?> verifyLoginOTP(@RequestBody Map<String, String> verificationData) {
        try {
            String email = verificationData.get("email");
            String otp = verificationData.get("otp");

            User user = registrationOtpService.verifyLoginOTP(email, otp);

            /** Issue an opaque session token for the authenticated user. */
            String token = authTokenService.generateToken(user.getId());
            user.setToken(token);

            /** Return authenticated user details. */
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(401)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Registers a new user (legacy endpoint - kept for backward compatibility).
     *
     * @param user User details received from the frontend.
     * @return Saved user information.
     */
    @PostMapping("/signup")
    public ResponseEntity<User> signup(@RequestBody User user) {
        /** Save the new user using the service layer. */
        User saved = userService.signup(user);

        /** Return the saved user with HTTP 200 status. */
        return ResponseEntity.ok(saved);
    }

    /**
     * Authenticates a user after validating credentials (legacy endpoint - kept for backward compatibility).
     *
     * @param credentials Contains email, password and CAPTCHA token.
     * @return User details if login is successful,
     *         otherwise an error response.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        /** Read login details from the request body. */
        String email = credentials.get("email");
        String password = credentials.get("password");

        try {
            /** Validate user credentials. */
            User user = userService.login(email, password);

            /** Issue an opaque session token for the authenticated user. */
            String token = authTokenService.generateToken(user.getId());
            user.setToken(token);

            /** Return authenticated user details. */
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {
            /** Return error response if login fails. */
            return ResponseEntity
                    .status(401)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
