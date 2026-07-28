/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : UserController
 *
 * Description   :
 * This controller handles user related authentication requests.
 * It provides APIs for user registration and login after
 * successful CAPTCHA verification.
 *
 * Author        : Mahesh
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.controller;

import com.paypilot.entity.User;
import com.paypilot.service.UserService;
import com.paypilot.service.AuthTokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Handles user registration and login requests
 * and forwards them to the service layer.
 */
/**
 * Represents the UserController Java component.
 *
 * @author Mahesh
 */

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    /** Service used for user registration and login. */
    @Autowired
    private UserService userService;

    /** Service used to issue and validate opaque session tokens. */
    @Autowired
    private AuthTokenService authTokenService;

    /**
     * Registers a new user.
     *
     * @param user Contains the user's registration details.
     * @return Saved user information if registration is successful,
     *         otherwise an error message.
     */
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {

        try {

            /** Register the new user. */
            User savedUser = userService.signup(user);

            /** Return the saved user details. */
            return ResponseEntity.ok(savedUser);

        } catch (RuntimeException e) {

            /** Return error if registration fails. */
            return ResponseEntity.badRequest()
                    .body("Signup failed: " + e.getMessage());
        }
    }

    /**
     * Authenticates the user after verifying the CAPTCHA.
     *
     * @param loginData Contains email, password and CAPTCHA token.
     * @return User details if login is successful,
     *         otherwise an error message.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {

        try {

            /** Read login details from the request. */
            String email = loginData.get("email");
            String password = loginData.get("password");

            /** Validate the user credentials. */
            User user = userService.login(email, password);

            /** Issue an opaque session token for the authenticated user. */
            String token = authTokenService.generateToken(user.getId());
            user.setToken(token);

            /** Return authenticated user details. */
            return ResponseEntity.ok(user);

        } catch (RuntimeException e) {

            /** Return error if login fails. */
            return ResponseEntity.status(401)
                    .body("Login failed: " + e.getMessage());
        }
    }

    /**
     * Updates a user's profile information.
     *
     * @param id User ID.
     * @param userDetails Updated user details.
     * @return Updated user information.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {

        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Update failed: " + e.getMessage());
        }
    }
}
