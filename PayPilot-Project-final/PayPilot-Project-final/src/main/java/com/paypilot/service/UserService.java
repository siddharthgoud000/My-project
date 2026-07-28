/**
 * ============================================================================
 * Project       : PayPilot - Bill Management System
 * Module        : Authentication
 * Class         : UserService
 *
 * Description   :
 * This service handles user authentication and account
 * management. It provides business logic for user
 * registration, login, and account security.
 *
 * Author        : Saketh Kumar
24 July 2026
 * Version       : 1.0
 * ============================================================================
 */

package com.paypilot.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.paypilot.entity.User;
import com.paypilot.repository.UserRepository;

/**
 * Handles user related business logic.
 */
/**
 * Represents the UserService Java component.
 *
 * @author Saketh Kumar
 */

@Service
public class UserService {

    /** Repository used to manage user data. */
    @Autowired
    private UserRepository userRepository;

    /** Used to encrypt and verify passwords. */
    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Registers a new user.
     *
     * @param user User registration details.
     * @return Saved user information.
     */
    public User signup(User user) {

        /** Check whether the email is already registered. */
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        /** Encrypt the password before saving. */
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        /** Initialize account security values. */
        user.setFailedAttempts(0);
        user.setAccountLocked(false);

        /** Save the new user. */
        return userRepository.save(user);
    }

    /**
     * Authenticates the user and manages account security.
     *
     * @param email User's email address.
     * @param rawPassword Password entered by the user.
     * @return Authenticated user details.
     */
    public User login(String email, String rawPassword) {

        /** Find the user using the email. */
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        /** Check whether the account is locked. */
        if (Boolean.TRUE.equals(user.getAccountLocked())) {

            /** Unlock the account after 10 minutes. */
            if (user.getLockTime() != null &&
                    user.getLockTime().plusMinutes(10)
                            .isBefore(LocalDateTime.now())) {

                user.setAccountLocked(false);
                user.setFailedAttempts(0);
                user.setLockTime(null);

                userRepository.save(user);

            } else {

                throw new RuntimeException(
                        "Account is locked. Please try again later");
            }
        }

        /** Verify the entered password. */
        if (passwordEncoder.matches(rawPassword, user.getPassword())) {

            /** Reset failed login attempts after successful login. */
            user.setFailedAttempts(0);

            userRepository.save(user);

            return user;

        } else {

            /** Increase failed login attempts. */
            user.setFailedAttempts(
                    user.getFailedAttempts() != null
                            ? user.getFailedAttempts() + 1
                            : 1
            );

            /** Lock the account after three failed attempts. */
            if (user.getFailedAttempts() >= 3) {

                user.setAccountLocked(true);
                user.setLockTime(LocalDateTime.now());

                userRepository.save(user);

                throw new RuntimeException(
                        "Too many failed attempts. Account locked for 10 minutes");
            }

            userRepository.save(user);

            throw new RuntimeException("Invalid email or password");
        }
    }

    /**
     * Retrieves a user using the user ID.
     *
     * @param id User ID.
     * @return User information.
     */
    public User getUserById(Long id) {

        return userRepository.getReferenceById(id);
    }

    /**
     * Updates a user's profile information.
     *
     * @param id User ID.
     * @param userDetails Updated user details.
     * @return Updated user information.
     */
    public User updateUser(Long id, User userDetails) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (userDetails.getName() != null) {
            user.setName(userDetails.getName());
        }
        if (userDetails.getEmail() != null) {
            user.setEmail(userDetails.getEmail());
        }
        if (userDetails.getPanNumber() != null) {
            user.setPanNumber(userDetails.getPanNumber());
        }
        if (userDetails.getBankAccountNumber() != null) {
            user.setBankAccountNumber(userDetails.getBankAccountNumber());
        }
        if (userDetails.getIfscCode() != null) {
            user.setIfscCode(userDetails.getIfscCode());
        }
        if (userDetails.getBankingPartner() != null) {
            user.setBankingPartner(userDetails.getBankingPartner());
        }

        return userRepository.save(user);
    }
}
